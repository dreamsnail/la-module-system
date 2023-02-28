package com.kylin.system.controller;

import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.redis.service.RedisService;
import com.kylin.common.security.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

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

    /**
     * 获取验证码
     * @return
     * @author wuhao
     */
    @RequestMapping("/code")
    public ResultBean<Object> getCode() {
        return captchaService.createCaptcha();
    }

    /**
     * 退出登录
     * @return
     * @author wuhao
     */
//    @GetMapping("logout")
//    public ResultBean<Object> logout() {
//        // 1.获取Token字符串，token 置于 header 里
//        String token = request.getHeader("token");
//        if (!StringUtils.hasText(token)) {
//            token = request.getParameter("token");
//        }
//        Claims claims = JwtUtils.parseJwt(token);
//        ClaimsInfo claimsInfo = JSON.parseObject(claims.getSubject(), ClaimsInfo.class);
//        redisService.deleteObject(claimsInfo.getTokenKey());
//        return ResultBean.onSuccess();
//    }

}
