package com.kylin.system.service;

import com.kylin.common.core.service.impl.DataServiceImpl;
import com.kylin.system.common.utils.Constants;
import com.kylin.system.entity.SysLogininfor;
import com.kylin.system.mapper.SysLogininforMapper;
import org.springframework.stereotype.Service;

/**
 * 系统访问日志情况信息 服务层处理
 *
 * @author wuhao
 */
@Service
public class SysLogininforService extends DataServiceImpl<SysLogininforMapper, SysLogininfor>
{

    /**
     * 清空系统登录日志
     */
    public void cleanLogininfor()
    {
        mapper.cleanLogininfor();
    }

    /**
     * 记录一条登录/登出日志
     * 4.0：F11 —— 之前只有一个从未被前端调用的手动 POST 端点，登录/登出流程本身
     * 并不会自动写入这张表。供 PasswordLoginHandler（登录成功/失败）、
     * SysLoginController.logout()（登出）调用。
     *
     * @param userName 用户账号
     * @param statusCode {@link Constants#LOGIN_SUCCESS}/{@link Constants#LOGIN_FAIL}/{@link Constants#LOGOUT}
     * @param ipaddr 客户端 IP
     * @param message 描述信息
     */
    public void recordLogin(String userName, String statusCode, String ipaddr, String message)
    {
        SysLogininfor logininfor = new SysLogininfor();
        logininfor.setUserName(userName);
        logininfor.setIpaddr(ipaddr);
        logininfor.setMsg(message);
        if (Constants.LOGIN_SUCCESS.equals(statusCode) || Constants.LOGOUT.equals(statusCode))
        {
            logininfor.setStatus("0");
        }
        else if (Constants.LOGIN_FAIL.equals(statusCode))
        {
            logininfor.setStatus("1");
        }
        logininfor.perInsert();
        insert(logininfor);
    }
}
