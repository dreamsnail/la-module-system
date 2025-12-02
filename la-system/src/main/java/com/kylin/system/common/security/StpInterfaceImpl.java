package com.kylin.system.common.security;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpInterface;
import com.kylin.common.core.util.CoreUtils;
import com.kylin.system.entity.SysMenu;
import com.kylin.system.entity.SysRole;
import com.kylin.system.entity.SysUser;
import com.kylin.system.service.SysMenuService;
import com.kylin.system.service.SysRoleService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义权限验证接口扩展
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    private SysRoleService sysRoleService;
    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 返回一个账号所拥有的权限码集合
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<String> getPermissionList(Object loginId, String loginType) {

        Long userId = CoreUtils.convertToLong(loginId);
        // 1. 声明权限码集合
        List<String> list = new ArrayList<>();
        // 管理员拥有所有权限
        if (SysUser.isAdmin(userId))
        {
            List<SysMenu> menuList = sysMenuService.list(new SysMenu());
            list = menuList.stream().map(SysMenu::getPerms).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        }else {
            // 2. 遍历角色列表，查询拥有的权限码
            for (String roleId : getRoleList(loginId, loginType)) {
                List<String> permissionList = (List<String>) SaManager.getSaTokenDao().getObject("token:role-find-permission:" + roleId);
                if (CollectionUtils.isEmpty(permissionList)) {
                    // 从数据库查询这个角色 id 所拥有的权限列表
                    permissionList = sysRoleService.getPermissionListByRoleKey(roleId);
                    // 查好后，set 到缓存中
                    SaManager.getSaTokenDao().setObject("token:role-find-permission:" + roleId, permissionList, 60 * 60 * 24 * 30);
                }
                list.addAll(permissionList);
            }
        }

        // 3. 返回权限码集合
        return list;
    }

    /**
     * 返回一个账号所拥有的角色标识集合
     * @author wuhao
     * @version 1.0 - 2025/8/14
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = CoreUtils.convertToLong(loginId);
        List<String> roleList = new ArrayList<>();
        // 管理员拥有所有权限
        if (SysUser.isAdmin(userId))
        {
            roleList.add("admin");
        } else {
            roleList = (List<String>) SaManager.getSaTokenDao().getObject("token:loginId-find-role:" + loginId);
            if (CollectionUtils.isEmpty(roleList)) {
                // 从数据库查询这个账号id拥有的角色列表，
                List<SysRole> userRoleList = sysRoleService.getUserRoleListByUserId(userId);
                roleList = userRoleList.stream().map(SysRole::getRoleKey).collect(Collectors.toList());
                // 查好后，set 到缓存中
                if(CollectionUtils.isNotEmpty(roleList)) {
                    SaManager.getSaTokenDao().setObject("token:loginId-find-role:" + loginId, roleList, 60 * 60 * 24 * 30);
                }
            }
        }
        return roleList;
    }


    /**
     * 登录后需要重置
     */
    public void reset(Object loginId) {
        SaManager.getSaTokenDao().deleteObject("token:loginId-find-role:" + loginId);
        SaManager.getSaTokenDao().deleteObject("token:role-find-permission:" + loginId);
    }
}
