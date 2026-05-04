package com.kylin.system.model;

import lombok.Data;

/**
 * 字典数据传输对象
 * 用于前端展示的字典数据格式
 * 
 * @author wuhao
 * @version 1.0 - 2023-10-30
 */
@Data
public class DictDataDTO {
    
    /** 字典标签 */
    private String dictLabel;
    
    /** 字典键值 */
    private Integer dictValue;
    
    /** 样式属性（其他样式扩展） */
    private String cssClass;
    
    /** 表格字典样式 */
    private String listClass;
    
    /**
     * 构造函数
     */
    public DictDataDTO() {
    }
    
    /**
     * 构造函数
     * @param dictLabel 字典标签
     * @param dictValue 字典键值
     * @param cssClass 样式属性
     * @param listClass 表格字典样式
     */
    public DictDataDTO(String dictLabel, Integer dictValue, String cssClass, String listClass) {
        this.dictLabel = dictLabel;
        this.dictValue = dictValue;
        this.cssClass = cssClass != null ? cssClass : "";
        this.listClass = listClass != null ? listClass : "";
    }
}
