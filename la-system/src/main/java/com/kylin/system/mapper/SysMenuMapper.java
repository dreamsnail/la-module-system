package com.kylin.system.mapper;

import com.kylin.common.core.mapper.TreeMapper;
import com.kylin.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单表 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysMenuMapper extends TreeMapper<SysMenu>
{
    /**
     * 根据用户所有权限
     * 
     * @return 权限列表
     */
    public List<String> selectMenuPerms();

    /**
     * 根据用户查询系统菜单列表
     *
     * @param menuType  菜单类型
     * @param menuName 菜单名称
     * @param hideInMenu 是否可见
     * @param status  菜单状态
     * @param userId 用户ID
     * @return 菜单列表
     */
    public List<SysMenu> selectMenuListByUserId(@Param("menuType") String menuType,@Param("menuName") String menuName, @Param("hideInMenu") Boolean hideInMenu, @Param("status") Integer status, @Param("userId") Long userId);

    /**
     * 根据用户ID查询权限
     * 
     * @param userId 用户ID
     * @return 权限列表
     */
    public List<String> selectMenuPermsByUserId(Long userId);

    /**
     * 根据用户ID查询菜单
     * 
     * @return 菜单列表
     */
    public List<SysMenu> selectMenuTreeAll();

    /**
     * 根据用户ID查询菜单
     * 
     * @param userId 用户ID
     * @return 菜单列表
     */
    public List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * 根据角色ID查询菜单树信息
     * 
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    public List<Long> selectMenuListByRoleId(Long roleId);

}
