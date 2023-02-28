package com.kylin.system.model;

import lombok.Data;

/**
 * 路由显示信息
 * 
 * @author wuhao
 */
@Data
public class Meta
{
    /**
     * 设置该路由在侧边栏和面包屑中展示的名字
     */
    private String title;

    /**
     * 设置该路由的图标，对应路径src/icons/svg
     */
    private String icon;

    public Meta()
    {
    }

    public Meta(String title, String icon)
    {
        this.title = title;
        this.icon = icon;
    }

}
