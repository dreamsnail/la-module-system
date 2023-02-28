package com.kylin.system.mapper;

import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysLogininfor;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统访问日志情况信息 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysLogininforMapper extends DataMapper<SysLogininfor>
{
    /**
     * 清空系统登录日志
     * 
     * @return 结果
     */
    public int cleanLogininfor();
}
