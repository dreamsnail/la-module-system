package com.kylin.system.common.security.login;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.exception.LoginException;
import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.security.domain.LoginUser;
import com.kylin.common.core.util.ServletUtils;
import com.kylin.common.core.validator.Assert;
import com.kylin.common.redis.service.RedisService;
import com.kylin.system.common.utils.Constants;
import com.kylin.system.entity.SysUser;
import com.kylin.system.service.CaptchaService;
import com.kylin.system.service.SysLogininforService;
import com.kylin.system.service.SysRoleService;
import com.kylin.system.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 用户名密码登录
 * @author wuhao
 * @version 1.0 - 2022/10/10
 */
@Component
@Slf4j
public class PasswordLoginHandler implements LoginHandler {

    @Autowired
    private SysUserService userService;
    @Autowired
    private SysRoleService roleService;
    @Autowired
    private CaptchaService captchaService;
    @Autowired
    private SysLogininforService logininforService;

    // 认证模式
    private static final String GRANT_TYPE = "password";
    // 参数名称
    private static final String PARAM_USERNAME = "username";
    private static final String PARAM_PASSWORD = "password";
    private static final String UUID = "uuid";
    private static final String CODE = "code";

    @Override
    public SaTokenInfo handle(JSONObject params, HttpServletRequest request) {
        String username = params.getString(PARAM_USERNAME);
        String password = params.getString(PARAM_PASSWORD);
        Assert.isBlank("用户名和密码不能为空", username, password);

        String uuid = params.getString(UUID);
        String code = params.getString(CODE);
        Assert.isBlank("验证码错误", uuid, code);
        // 4.0：F11 —— 登录成功/失败自动写审计日志，取代之前"只有个从没人调用的手动端点"的状态
        String ip = ServletUtils.getIpAddr(request);
        // 4.0：Phase 3（R2）—— 验证码测试旁路一旦被触发就要审计，带上用户名/IP
        captchaService.checkCaptcha(code, uuid, username, ip);

        // 认证处理..... 成功返回用户,其他抛出异常
        SysUser user = userService.selectUserByUserName(username);
        if(user == null) {
            logininforService.recordLogin(username, Constants.LOGIN_FAIL, ip, "账号或密码错误");
            throw new LoginException(GlobalResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }
        // 账号还未启用
        if(user.getStatus().equals(SysUser.STATUS_DISABLE)) {
            logininforService.recordLogin(username, Constants.LOGIN_FAIL, ip, "账号还未启用或已禁用");
            throw new LoginException(GlobalResultCode.UNAUTHORIZED.getCode(), "账号还未启用或已禁用");
        }

        // 密码校验
        boolean checkPassword = SecurityUtils.matchesPassword(password, user.getPassword());
        if(!checkPassword) {
            logininforService.recordLogin(username, Constants.LOGIN_FAIL, ip, "账号或密码错误");
            throw new LoginException(GlobalResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        // 4.0：渐进式密码迁移——存量用户还是旧的不加盐 MD5 格式，登录校验通过后
        // 立即用新的加盐算法重新加密存库，不需要强制存量用户改密码。
        if (SecurityUtils.isLegacyHash(user.getPassword())) {
            userService.resetUserPwd(user.getId(), SecurityUtils.encryptPassword(password));
        }

        StpUtil.login(user.getId());

        // 4.0：之前登录成功后从来没有把 LoginUser 写进 Sa-Token session，
        // 导致 SecurityUtils.getLoginUser() 在别处（比如 LogAspect 记操作日志的 operName、
        // DataScopeUtils 判断当前用户角色）永远拿不到当前登录用户，取到的都是 null。这里补上。
        // roles 直接复用 StpUtil.getRoleList()（内部就是走 StpInterfaceImpl，
        // 已经正确处理了超级管理员短路和缓存），不用自己重新查一遍角色表。
        List<String> roleKeys = StpUtil.getRoleList();
        Set<String> roles = roleKeys == null ? new HashSet<>() : new HashSet<>(roleKeys);
        SecurityUtils.setLoginUser(LoginUser.builder()
                .userId(user.getId())
                .username(user.getUserName())
                .nickName(user.getNickName())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .openid(user.getOpenid())
                .deptId(user.getDeptId())
                .roles(roles)
                .enable(true)
                .build());

        logininforService.recordLogin(username, Constants.LOGIN_SUCCESS, ip, "登录成功");
        return StpUtil.getTokenInfo();
    }

    /**
     * 是否支持该授权模式处理
     * @param grantType 授权模式
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/10
     */
    @Override
    public boolean supports(String grantType) {
        return GRANT_TYPE.equalsIgnoreCase(grantType);
    }

    @Override
    public String getGrantType() {
        return GRANT_TYPE;
    }
}
