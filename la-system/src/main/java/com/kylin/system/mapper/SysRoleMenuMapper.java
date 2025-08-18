package com.kylin.system.mapper;

import com.kylin.system.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色与菜单关联表 数据层
 *
 * @author wuhao
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 查询菜单使用数量
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int checkMenuExistRole(Long menuId);

    /**
     * 通过角色ID删除角色和菜单关联
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int deleteRoleMenuByRoleId(Long roleId);

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuList 角色菜单列表
     * @return 结果
     */
    int batchRoleMenu(List<SysRoleMenu> roleMenuList);

    /**
     * 根据角色key查询权限列表
     *
     * @param roleKey 角色key
     * @return 结果
     */
    List<String> selectPermissionListByRoleKey(String roleKey);
}
