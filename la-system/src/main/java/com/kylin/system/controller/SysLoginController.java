package com.kylin.system.controller;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.security.domain.LoginUser;
import com.kylin.common.core.util.ServletUtils;
import com.kylin.common.core.validator.Assert;
import com.kylin.common.redis.service.RedisService;
import com.kylin.system.common.security.StpInterfaceImpl;
import com.kylin.system.common.security.login.LoginHandler;
import com.kylin.system.common.security.login.LoginHandlerFactory;
import com.kylin.system.common.utils.Constants;
import com.kylin.system.entity.SysDept;
import com.kylin.system.entity.SysUser;
import com.kylin.system.service.CaptchaService;
import com.kylin.system.service.SysDeptService;
import com.kylin.system.service.SysLogininforService;
import com.kylin.system.service.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * 登录相关接口
 * @author wuhao
 * @version 1.0 - 2023/1/13
 */
@RestController
@RequestMapping("")
public class SysLoginController {

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private RedisService redisService;
    @Autowired
    private SysUserService userService;

    @Autowired
    private SysDeptService deptService;

    @Autowired
    private StpInterfaceImpl stpInterface;

    @Autowired
    private SysLogininforService logininforService;

    /**
     * 获取验证码
     */
    @RequestMapping("/code")
    public ResultBean<Object> getCode() {
        return captchaService.createCaptcha();
    }

    /**
     * 用户登录
     */
    @PostMapping("/auth/login")
    public ResultBean<Object> login(@RequestBody  JSONObject params) {
        String grantType = params.getString("grant_type");
        // 是否带上user信息
        String showUser = params.getString("user");
        Assert.isBlank("授权模式不能为空",grantType);
        LoginHandlerFactory loginHandlerFactory = new LoginHandlerFactory();
        LoginHandler loginHandler = loginHandlerFactory.getLoginHandler(grantType);
        if(loginHandler == null) {
            throw new ServiceException("不支持该授权模式");
        }
        SaTokenInfo tokenInfo = loginHandler.handle(params,request);

        Map<String,Object> resMap = new HashMap<>();
        resMap.put("access_token",tokenInfo.getTokenValue());
        resMap.put("expires_time",tokenInfo.getTokenTimeout()+"");
        if(StringUtils.isNotBlank(showUser) && showUser.equals("true")) {
            resMap.put("user",StpUtil.getSession().get(Constants.SESSION_LOGIN_USER_NAME));
        }

        // 重置角色和权限
        stpInterface.reset(StpUtil.getLoginIdAsLong());

        return ResultBean.onSuccess(resMap);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user/info")
    public ResultBean<Object> getInfo()
    {
        Long userId = SecurityUtils.getUserId();
        // 角色集合
        Set<String> roles = new HashSet<>(stpInterface.getRoleList(StpUtil.getLoginId(),""));
        // 权限集合
        List<String> permissions = stpInterface.getPermissionList(StpUtil.getLoginId(),"");

        SysUser user = userService.getById(userId);
        if(user == null) {
            throw new ServiceException("用户不存在");
        }

        SimplePropertyPreFilter filter = new SimplePropertyPreFilter();
        filter.getIncludes().addAll(Arrays.asList("id", "nickName", "avatar", "phone", "email", "sex", "userType", "deptId","expand","userName","caNo"));
        JSONObject result = JSON.parseObject(JSON.toJSONString(user,filter));
        result.put("roles", roles);
        result.put("permissions", permissions);

        // 获取用户部门
        SysDept dept = deptService.getById(user.getDeptId());
        if(!Objects.isNull(dept)) {
            result.put("deptName", dept.getDeptName());
        }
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

        return ResultBean.onSuccess(result);
    }

    /**
     * 修改个人信息
     */
    @PutMapping("/user/modify")
    public ResultBean<Object> modifyInfo(@RequestBody SysUser user) {
        userService.getBaseMapper().update(null , new UpdateWrapper<SysUser>()
                .set("nick_name", user.getNickName())
                .set("sex", user.getSex())
                .set(StringUtils.isNotEmpty(user.getPhone()),"phone", user.getPhone())
                .set(StringUtils.isNotEmpty(user.getEmail()),"email", user.getEmail())
                .eq("id", StpUtil.getLoginId()));
        return ResultBean.onSuccess();
    }

    /**
     * 修改密码
     */
    @PostMapping("/user/modify/password")
    public ResultBean<Object> modifyPassword(@RequestBody JSONObject params) {
        String oldPassword = params.getString("oldPassword");
        String newPassword = params.getString("password");
        Assert.isBlank("密码不能为空", oldPassword, newPassword);
        // 1.验证旧密码是否正确
        SysUser user = userService.getById(SecurityUtils.getUserId());
        if(!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            throw new ServiceException("旧密码不正确");
        }
        userService.resetUserPwd(user.getId(), SecurityUtils.encryptPassword(newPassword));
        return ResultBean.onSuccess();
    }


    /**
     * 退出登录
     */
    @PostMapping("/auth/logout")
    public ResultBean<Object> logout() {
        // 4.0：F11 —— 退出登录自动写审计日志。用户名要在 StpUtil.logout() 清掉
        // session 之前取，否则 SecurityUtils.getLoginUser() 就拿不到了
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String ip = ServletUtils.getIpAddr(request);
        StpUtil.logout();
        if (loginUser != null) {
            logininforService.recordLogin(loginUser.getUsername(), Constants.LOGOUT, ip, "退出成功");
        }
        return ResultBean.onSuccess();
    }

}
