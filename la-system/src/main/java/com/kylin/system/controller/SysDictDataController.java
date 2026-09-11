package com.kylin.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import com.kylin.common.core.annotation.JSONSerialized;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.entity.Page;
import com.kylin.common.core.validator.Assert;
import com.kylin.common.core.validator.BeanValidator;
import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;
import com.kylin.system.entity.SysDictData;
import com.kylin.system.service.SysDictDataService;
import com.kylin.system.service.SysDictTypeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import com.kylin.system.model.DictDataDTO;

/**
 * 数据字典信息
 *
 * @author wuhao
 */
@RestController
@RequestMapping("/dict/data")
public class SysDictDataController
{
    @Autowired
    private SysDictDataService dictDataService;

    @Autowired
    private SysDictTypeService dictTypeService;

    @GetMapping("/list")
    public ResultBean<Page<SysDictData>> list(SysDictData dictData)
    {
        // 构造搜索
        dictData.getQueryWrapper()
                .eq(StringUtils.isNotBlank(dictData.getDictType()),"dict_type", dictData.getDictType())
                .like(StringUtils.isNotBlank(dictData.getDictLabel()),"dict_label", dictData.getDictLabel())
                .eq(dictData.getStatus() != null,"status", dictData.getStatus())
                .orderByAsc("dict_sort");

        Page<SysDictData> page = new Page<>();
        page = dictDataService.listPage(page, dictData);
        return ResultBean.onSuccess(page);
    }

    /**
     * 查询字典数据详细
     */
    @SaCheckPermission("system:dict:data:query")
    @GetMapping(value = "/{dictCode}")
    public ResultBean<SysDictData> getInfo(@PathVariable Long dictCode)
    {
        // 非空校验
        Assert.isBlank("查询编号不能为空", dictCode);
        return ResultBean.onSuccess(dictDataService.getById(dictCode));
    }

    /**
     * 新增字典类型
     */
    @SaCheckPermission("system:dict:data:add")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PostMapping
    public ResultBean<Object> add(@RequestBody SysDictData dict)
    {
        // 参数校验
        BeanValidator.validate(dict);
        // 重复性校验
        dictDataService.insertDictData(dict);

        return ResultBean.onSuccess();
    }

    /**
     * 修改保存字典类型
     */
    @SaCheckPermission("system:dict:data:edit")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResultBean<Object> edit(@RequestBody SysDictData dict)
    {
        // 参数校验
        BeanValidator.validate(dict);
        dictDataService.updateDictData(dict);
        return ResultBean.onSuccess();
    }

    /**
     * 删除字典类型
     */
    @SaCheckPermission("system:dict:data:remove")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    public ResultBean<Object> remove(@PathVariable Long[] dictCodes)
    {
        Assert.isBlank("请选择需要更新的数据", dictCodes);
        int count = dictDataService.deleteDictDataByIds(dictCodes);
        return ResultBean.onSuccess().put("count", count);
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    public ResultBean<List<SysDictData>> dictType(@PathVariable String dictType)
    {
        return ResultBean.onSuccess(dictTypeService.selectDictDataByType(dictType));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @SaIgnore
    @GetMapping(value = "/types")
    @JSONSerialized(clazz = SysDictData.class, includes = {"dictLabel", "dictValue", "cssClass", "listClass","dictSort"})
    public ResultBean<Map<String,List<SysDictData>>> dictTypes(String dictTypes)
    {
        if (StringUtils.isBlank(dictTypes)) {
            return ResultBean.onSuccess(new HashMap<>());
        }
        Map<String, List<SysDictData>> dictTypeMap = Arrays.stream(dictTypes.split(","))
                .collect(Collectors.toMap(
                        item -> item,
                        item -> dictTypeService.selectDictDataByType(item)
                ));
        return ResultBean.onSuccess(dictTypeMap);
    }

    /**
     * 获取所有字典数据(前端使用)
     * 返回格式: {dict_type: [{dict_label: "标签", dict_value: "值", css_class: "", list_class: ""}]}
     */
    @SaIgnore
    @GetMapping(value = "/all")
    public ResultBean<Map<String, List<DictDataDTO>>> getAllDictData()
    {
        Map<String, List<DictDataDTO>> result = dictDataService.getAllDictData();
        return ResultBean.onSuccess(result);
    }

}
