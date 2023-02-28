package com.kylin.system.service;

import com.kylin.common.core.service.impl.DataServiceImpl;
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
}
