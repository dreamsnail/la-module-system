package com.kylin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kylin.common.core.entity.TreeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 省市区编码表实体类
 *
 * @author wuhao
 * @date 2025-01-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_region")
public class SysRegion extends TreeEntity<SysRegion> {

    /** 区域名称 */
    @TableField("area_name")
    private String areaName;

    /** 区域编码 */
    @TableField("area_code")
    private String areaCode;

    /** 区域级别 */
    @TableField("area_level")
    private String areaLevel;

    @Override
    public String getLabel() {
        return areaName;
    }
}
