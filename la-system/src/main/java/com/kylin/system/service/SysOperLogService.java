package com.kylin.system.service;

import com.kylin.common.core.service.impl.DataServiceImpl;
import com.kylin.system.entity.SysOperLog;
import com.kylin.system.mapper.SysOperLogMapper;
import org.springframework.stereotype.Service;

/**
 * 操作日志 服务层处理
 *
 * @author wuhao
 * @version 1.0 - 2021-03-28
 */
@Service
public class SysOperLogService extends DataServiceImpl<SysOperLogMapper, SysOperLog> {

    /**
     * 清空操作日志
     */
    public void cleanOperLog()
    {
        this.mapper.cleanOperLog();
    }
}
