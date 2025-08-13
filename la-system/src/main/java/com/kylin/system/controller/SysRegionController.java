package com.kylin.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.common.core.entity.DataEntity;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.core.validator.Assert;
import com.kylin.common.log.annotation.Log;
import com.kylin.common.log.enums.BusinessType;
import com.kylin.system.entity.SysRegion;
import com.kylin.system.service.SysRegionService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * 省市区编码表控制器
 *
 * @author wuhao
 * @date 2025-01-12
 */
@RestController
@RequestMapping("/region")
public class SysRegionController {

    @Resource
    private SysRegionService sysRegionService;

    /**
     * 查询区域编码列表
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:region:list')")
    public ResultBean<Page<SysRegion>> list(SysRegion sysRegion) {
        // 构建查询条件
        sysRegion.getQueryWrapper()
                .like(StringUtils.isNotBlank(sysRegion.getAreaName()), "area_name", sysRegion.getAreaName())
                .eq(StringUtils.isNotBlank(sysRegion.getAreaCode()), "area_code", sysRegion.getAreaCode())
                .eq(StringUtils.isNotBlank(sysRegion.getAreaLevel()), "area_level", sysRegion.getAreaLevel())
                .eq(sysRegion.getParentId() != null, "parent_id", sysRegion.getParentId())
                .eq(StringUtils.isNotBlank(sysRegion.getStatus()), "status", sysRegion.getStatus())
                .orderByAsc("tree_sorts", "tree_sort");

        List<SysRegion> sysRegions = sysRegionService.list(sysRegion);

        Long parentId = sysRegion.getParentId();
        if(sysRegion.getParentId() == null) {
            parentId = 0L;
        }

        List<SysRegion> sysRegionTreeList = sysRegionService.convertChildList(sysRegions, parentId);


        Page<SysRegion> page = new Page<>();
        page.setRecords(sysRegionTreeList);
        page.setTotal(sysRegionTreeList.size());

        return ResultBean.onSuccess(page);
    }

    /**
     * 查询区域编码树形列表
     */
    @GetMapping("/tree")
    @PreAuthorize("@ss.hasPermi('system:region:list')")
    public ResultBean<List<SysRegion>> treeList(SysRegion sysRegion) {
        List<SysRegion> list = sysRegionService.list(sysRegion);
        list = sysRegionService.convertChildList(list, SysRegion.ROOT_CODE);
        return ResultBean.onSuccess(list);
    }

    /**
     * 根据父节点ID查询子节点
     */
    @GetMapping("/children/{parentId}")
    @PreAuthorize("@ss.hasPermi('system:region:list')")
    public ResultBean<List<SysRegion>> getChildren(@PathVariable Long parentId) {
        List<SysRegion> children = sysRegionService.selectChildrenByParentId(parentId);
        return ResultBean.onSuccess(children);
    }

    /**
     * 根据区域编码ID获取详细信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('system:region:query')")
    public ResultBean<SysRegion> getById(@PathVariable Serializable id) {
        Assert.isBlank("查询编号不能为空", id);
        return ResultBean.onSuccess(sysRegionService.getById(id));
    }

    /**
     * 新增区域编码
     */
    @PostMapping
    @PreAuthorize("@ss.hasPermi('system:region:add')")
    @Log(title = "区域编码管理", businessType = BusinessType.INSERT)
    public ResultBean<Object> add(@RequestBody @Valid SysRegion sysRegion) {
        Assert.isBlank("区域名称不能为空", sysRegion.getAreaName());
        Assert.isBlank("区域编码不能为空", sysRegion.getAreaCode());

        sysRegionService.save(sysRegion);
        return ResultBean.onSuccess();
    }

    /**
     * 修改区域编码
     */
    @PutMapping
    @PreAuthorize("@ss.hasPermi('system:region:edit')")
    @Log(title = "区域编码管理", businessType = BusinessType.UPDATE)
    public ResultBean<Object> update(@RequestBody @Valid SysRegion sysRegion) {
        Assert.isBlank("区域编码ID不能为空", sysRegion.getId());
        Assert.isBlank("区域名称不能为空", sysRegion.getAreaName());
        Assert.isBlank("区域编码不能为空", sysRegion.getAreaCode());

        if (StringUtils.equals(DataEntity.STATUS_DISABLE, sysRegion.getStatus())
                && !sysRegionService.selectNormalChildrenById(sysRegion.getId()).isEmpty()) {
            throw new ServiceException("该区域编码包含未停用的子代理商！");

        }
        sysRegionService.save(sysRegion);
        return ResultBean.onSuccess();
    }

    /**
     * 删除区域编码
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('system:region:remove')")
    @Log(title = "区域编码管理", businessType = BusinessType.DELETE)
    public ResultBean<Object> delete(@PathVariable Long id) {
        Assert.isBlank("区域编码ID不能为空", id);

        if(!sysRegionService.listChildren(id).isEmpty()) {
            throw new ServiceException("存在子节点，不允许删除");
        }

        sysRegionService.delete(id);
        return ResultBean.onSuccess();
    }

    /**
     * 校验区域编码是否唯一
     */
    @GetMapping("/checkAreaCodeUnique")
    @PreAuthorize("@ss.hasPermi('system:region:list')")
    public ResultBean<Boolean> checkAreaCodeUnique(@RequestParam String areaCode, 
                                                   @RequestParam(required = false) Long id) {
        boolean isUnique = !sysRegionService.checkAreaCodeUnique(areaCode, id);
        return ResultBean.onSuccess(isUnique);
    }

    /**
     * 获取区域编码选择器数据（下拉选择用）
     */
    @GetMapping("/selector")
    @PreAuthorize("@ss.hasPermi('system:region:list')")
    public ResultBean<List<SysRegion>> selector(@RequestParam(required = false) Long parentId,
                                                  @RequestParam(required = false) String areaLevel) {
        SysRegion query = new SysRegion();
        query.setParentId(parentId);
        query.setAreaLevel(areaLevel);
        query.setStatus("0"); // 只查询正常状态的

        List<SysRegion> list = sysRegionService.list(query);
        return ResultBean.onSuccess(list);
    }
}
