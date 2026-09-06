package com.kylin.system.service;

import com.google.code.kaptcha.Producer;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.log.service.FeishuBotService;
import com.kylin.common.redis.service.RedisService;
import com.kylin.system.common.config.CaptchaProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;
import org.springframework.util.FastByteArrayOutputStream;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码实现处理
 * 4.0：Phase 3（R2）—— checkCaptcha 的测试旁路从写死的字面量 "kylin" 改成受控配置，
 * 见 CaptchaProperties 头部注释。
 *
 * @author wuhao
 */
@Service
@Slf4j
@EnableConfigurationProperties(CaptchaProperties.class)
public class CaptchaService
{
    @Autowired
    private Producer producer;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CaptchaProperties captchaProperties;

    @Autowired
    private Environment environment;

    @Autowired
    private FeishuBotService feishuBotService;

    @Value("${spring.application.name:unknown}")
    private String applicationName;

    /**
     * 验证码 redis key
     */
    private static final String CAPTCHA_CODE_KEY = "captcha_codes:";
    /**
     * 验证码有效期（分钟）
     */
    public static final Integer CAPTCHA_EXPIRATION = 2;

    /**
     * 生成验证码
     */
    public ResultBean<Object> createCaptcha()
    {
        try {
            // 生成验证码
            String capText = producer.createText();
            String capStr = capText.substring(0, capText.lastIndexOf("@"));
            String verifyCode = capText.substring(capText.lastIndexOf("@") + 1);
            BufferedImage image = producer.createImage(capStr);
            // 保存验证码信息
            String uuid = UUID.randomUUID().toString();
            String verifyKey = CAPTCHA_CODE_KEY + uuid;

            redisService.setCacheObject(verifyKey, verifyCode, CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
            // 转换流信息写出
            FastByteArrayOutputStream os = new FastByteArrayOutputStream();
            try
            {
                ImageIO.write(image, "jpg", os);
            }
            catch (IOException e)
            {
                throw  new ServiceException("验证码生成失败");
            }

            return ResultBean.onSuccess()
                    .put("uuid", uuid)
                    .put("img", Base64.getEncoder().encodeToString(os.toByteArray()));

        }catch (Exception e) {
            log.warn(e.getMessage());
            throw  new ServiceException("验证码生成失败");
        }
    }

    /**
     * 校验验证码
     */
    public void checkCaptcha(String code, String uuid)
    {
        checkCaptcha(code, uuid, null, null);
    }

    /**
     * 校验验证码，带上登录上下文信息（用户名/IP），用于旁路触发时的审计记录。
     *
     * @param code 用户提交的验证码
     * @param uuid 验证码对应的 redis key
     * @param username 正在尝试登录的用户名，未知可传 null
     * @param ip 客户端 IP，未知可传 null
     */
    public void checkCaptcha(String code, String uuid, String username, String ip)
    {
        if (isTestBypassAllowed(code)) {
            auditBypassUsage(username, ip);
            return;
        }

        if (StringUtils.isEmpty(code)) {
            throw new ServiceException("验证码不能为空");
        }
        if (StringUtils.isEmpty(uuid)) {
            throw new ServiceException("验证码校验失败");
        }
        String verifyKey = CAPTCHA_CODE_KEY + uuid;
        String captcha = redisService.getCacheObject(verifyKey);
        redisService.deleteObject(verifyKey);

        if (!code.equalsIgnoreCase(captcha)) {
            throw new ServiceException("验证码校验失败");
        }
    }

    /**
     * 判断这次校验是否允许走测试旁路：
     * 1. 生产环境（profile=prod）无条件不允许，不管配置里写了什么——环境隔离是第一道防线；
     * 2. 总开关 la.captcha.test-bypass-enabled 必须显式打开；
     * 3. la.captcha.test-bypass-code 必须配置了非空值，且和本次提交的 code 一致；
     * 4. 如果配置了 test-bypass-expire-at，且已经过期，视为不允许（即使开关还开着）。
     */
    private boolean isTestBypassAllowed(String code) {
        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            return false;
        }
        if (!captchaProperties.isTestBypassEnabled()) {
            return false;
        }
        String configuredCode = captchaProperties.getTestBypassCode();
        if (StringUtils.isBlank(configuredCode) || !configuredCode.equals(code)) {
            return false;
        }
        LocalDateTime expireAt = captchaProperties.getTestBypassExpireAt();
        if (expireAt != null && LocalDateTime.now().isAfter(expireAt)) {
            log.warn("验证码测试旁路已过期（la.captcha.test-bypass-expire-at={}），本次校验按正常流程处理", expireAt);
            return false;
        }
        return true;
    }

    /**
     * 旁路一旦被真正触发，不管是不是合法使用，都强制留痕：
     * 本地日志 + 飞书告警（FeishuBotService 内部会检查是否配置了 webhook，未配置时安全跳过）。
     */
    private void auditBypassUsage(String username, String ip) {
        String message = String.format(
                "[验证码测试旁路触发] 应用=%s 环境=%s 用户名=%s IP=%s 时间=%s",
                applicationName,
                String.join(",", environment.getActiveProfiles()),
                username == null ? "未知" : username,
                ip == null ? "未知" : ip,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        log.warn(message);
        feishuBotService.sendTextMessage(message);
    }
}
