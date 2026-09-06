package com.kylin.system.common.security.login;

import cn.dev33.satoken.stp.SaTokenInfo;
import com.alibaba.fastjson2.JSONObject;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 登录处理
 * @author wuhao
 * @version 1.0 - 2022/10/10
 */
public interface LoginHandler {

    /**
     * 登录处理
     * @param request request请求
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/10
     */
    SaTokenInfo handle(JSONObject params, HttpServletRequest request);

    /**
     * 是否支持该授权模式处理
     * @param grantType 授权模式
     * @return
     * @author wuhao
     * @since 2.6.0 - 2022/10/10
     */
     boolean supports(String grantType);
     
     /**
      * 获取授权模式
      * @return
      * @author wuhao
      * @since 2.6.0 - 2023/1/31
      */
     String getGrantType();

     /**
      * 获取过期时间
      * @return
      * @author wuhao
      * @since 2.6.0 - 2023/1/31
      */
     @Deprecated
     default long getExpireTimes() {
         return 0;
     }

     default void resetRoleAndPermission() {
     }
}
