package com.kylin.system.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.LocalDateTime;

/**
 * 验证码测试旁路配置。
 * 4.0：Phase 3（R2）—— 这个能力本身对团队有价值（自动化测试跳过验证码摩擦），
 * 问题是原来写死在源码里的字面量 "kylin"，没有环境隔离、没有独立开关、不会过期。
 * 现在改成走配置，且必须显式打开才生效，具体的环境隔离/审计逻辑见 CaptchaService。
 * 对应配置项：la.captcha.test-bypass-enabled / test-bypass-code / test-bypass-expire-at。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@Data
@ConfigurationProperties(prefix = "la.captcha")
public class CaptchaProperties {

    /**
     * 验证码测试旁路总开关，默认关闭。
     * 故意不做成"填了 test-bypass-code 就生效"，避免配置忘删导致一直悄悄开着——
     * 必须显式打开这个开关，是一个独立的、需要主动决定的操作。
     */
    private boolean testBypassEnabled = false;

    /**
     * 旁路验证码值。不再提供默认值——必须由宿主应用显式配置。
     */
    private String testBypassCode;

    /**
     * 旁路自动失效时间（比如 2026-12-31T23:59:59）。
     * 超过这个时间即使 testBypassEnabled 还是 true，也不再放行，避免运维/测试人员
     * 处理完事情忘记关闭开关。留空表示不自动失效。
     */
    private LocalDateTime testBypassExpireAt;
}
