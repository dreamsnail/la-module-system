package com.kylin.system.mapper;


import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 角色表 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysRoleMapper extends DataMapper<SysRole>
{

    /**
     * 根据用户ID查询角色
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectRolePermissionByUserId(Long userId);

    /**
     * 根据用户ID获取角色选择框列表
     * 
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    List<Long> selectRoleIdListByUserId(Long userId);

    /**
     * 根据用户ID查询角色
     * 
     * @param userName 用户名
     * @return 角色列表
     */
    List<SysRole> selectRolesByUserName(String userName);


    /**
     * 根据用户ID查询角色列表
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    List<SysRole> selectRoleListByUserId(Long userId);
}
