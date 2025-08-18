package com.kylin.system.common.security.login;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.beans.GlobalResultCode;
import com.kylin.common.core.exception.LoginException;
import com.kylin.common.core.validator.Assert;
import com.kylin.system.common.domain.LoginUser;
import com.kylin.system.common.utils.Constants;
import com.kylin.system.common.utils.SecurityUtils;
import com.kylin.system.entity.SysRole;
import com.kylin.system.entity.SysUser;
import com.kylin.system.service.SysRoleService;
import com.kylin.system.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    // 认证模式
    private static final String GRANT_TYPE = "password";
    // 参数名称
    private static final String PARAM_USERNAME = "username";
    private static final String PARAM_PASSWORD = "password";

    @Override
    public SaTokenInfo handle(JSONObject params, HttpServletRequest request) {
        String username = params.getString(PARAM_USERNAME);
        String password = params.getString(PARAM_PASSWORD);
        Assert.isBlank("用户名和密码不能为空", username, password);

        // 认证处理..... 成功返回用户,其他抛出异常
        SysUser user = userService.selectUserByUserName(username);
        if(user == null) {
            throw new LoginException(GlobalResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        // 密码校验
        boolean checkPassword = SecurityUtils.matchesPassword(password, user.getPassword());
        if(!checkPassword) {
            throw new LoginException(GlobalResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        StpUtil.login(user.getId());

        // 查询角色
        List<SysRole> roleList = roleService.getUserRoleListByUserId(user.getId());
        Set<String> roles = roleList.stream().map(SysRole::getRoleKey).collect(Collectors.toSet());

        // 放入数据缓存
        LoginUser loingUser = LoginUser.builder()
                .userId(user.getId())
                .username(user.getUserName())
                .nickName(user.getNickName())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .openid(user.getOpenid())
                .deptId(user.getDeptId())
                .roles(roles)
                .build();
        StpUtil.getSession().set(Constants.SESSION_LOGIN_USER_NAME, loingUser);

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
