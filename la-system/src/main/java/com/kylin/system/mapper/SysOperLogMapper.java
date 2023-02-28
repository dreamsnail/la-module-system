package com.kylin.system.mapper;

import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 数据层
 * 
 * @author wuhao
 * @since 1.0 - 2019-02-11
 */
@Mapper
public interface SysOperLogMapper extends DataMapper<SysOperLog>
{
    /**
     * 清空操作日志
     */
    public void cleanOperLog();
}
