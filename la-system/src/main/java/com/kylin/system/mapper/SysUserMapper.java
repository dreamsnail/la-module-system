package com.kylin.system.mapper;


import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysUserMapper  extends DataMapper<SysUser>
{
}
