package com.kylin.system.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.kylin.common.core.entity.TreeEntity;
import lombok.Data;
import org.apache.ibatis.type.BooleanTypeHandler;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;


/**
 * 菜单权限表 sys_menu
 * 
 * @author wuhao
 */
@Data
@TableName(value = "sys_menu",autoResultMap = true)
public class SysMenu extends TreeEntity<SysMenu>
{
    @TableId(type= IdType.AUTO)
    private Long id;

    /** 菜单名称 */
    @NotBlank(message = "菜单名称不能为空")
    @Size(min = 0, max = 50, message = "菜单名称长度不能超过50个字符")
    private String menuName;

    /** 父菜单名称 */
    @TableField(exist = false)
    private String parentName;

    /** 路由地址 */
    @Size(min = 0, max = 200, message = "路由地址不能超过200个字符")
    private String routePath;
    
    /** 路由名称 */
    private String routeName;

    /** 组件路径 */
    @Size(min = 0, max = 200, message = "组件路径不能超过255个字符")
    private String component;

    /** 是否为外链（0是 1否） */
    private String isFrame;

    /** 类型（M目录 C菜单 F按钮） */
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    /** 显示状态（0显示 1隐藏） */
    private Boolean hideInMenu;
    
    /** 权限字符串 */
    private String perms;

    /** 菜单图标 */
    private String icon;
    
    /** 图标类型 */
    private String iconType;
    
    /** 国际化 */
    private String i18nKey;

    /** 激活菜单 */
    private String activeMenu;

    /** 页面按钮组 */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private List<Button> buttons;

    @JSONField(name = "order")
    private Integer treeSort;

    @Override
    public String getLabel() {
        return this.menuName;
    }

    @Data
    class Button {
        private String code;
        private String desc;
    }

}
