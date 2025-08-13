package com.kylin.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kylin.common.core.service.impl.TreeServiceImpl;
import com.kylin.system.entity.SysRegion;
import com.kylin.system.mapper.SysRegionMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 中金支付省市区编码表服务实现类
 *
 * @author wuhao
 * @date 2025-01-12
 */
@Service
public class SysRegionService extends TreeServiceImpl<SysRegionMapper, SysRegion> {


    /**
     * 根据父节点ID查询子节点
     *
     * @param parentId 父节点ID
     * @return 子节点列表
     */
    public List<SysRegion> selectChildrenByParentId(Long parentId) {
        return this.mapper.selectChildrenByParentId(parentId);
    }

    /**
     * 新增区域编码
     *
     * @param sysRegion 区域编码
     * @return 结果
     */
//    @Transactional(rollbackFor = Exception.class)
//    public int insertSysRegion(SysRegion sysRegion) {
//        // 校验区域编码唯一性
//        if (this.checkAreaCodeUnique(sysRegion.getAreaCode(), null)) {
//            throw new ServiceException("区域编码已存在");
//        }
//
//        // 设置父节点信息
//        this.setParentInfo(sysRegion);
//
//        // 设置排序信息
//        this.setTreeSortInfo(sysRegion);
//
//        // 自动填充创建信息
//        sysRegion.perInsert();
//
//        return this.save(sysRegion);
//    }

    /**
     * 修改区域编码
     *
     * @param sysRegion 区域编码
     * @return 结果
     */
//    @Transactional(rollbackFor = Exception.class)
//    public int updateSysRegion(SysRegion sysRegion) {
//        // 校验区域编码唯一性
//        if (this.checkAreaCodeUnique(sysRegion.getAreaCode(), sysRegion.getId())) {
//            throw new ServiceException("区域编码已存在");
//        }
//
//        // 更新父节点信息
//        this.setParentInfo(sysRegion);
//
//        return this.update(sysRegion);
//    }

    /**
     * 删除区域编码
     *
     * @param id 区域编码ID
     * @return 结果
     */
//    @Transactional(rollbackFor = Exception.class)
//    public int deleteSysRegionById(Long id) {
//        // 检查是否有子节点
//        List<SysRegion> children = this.selectChildrenByParentId(id);
//        if (!children.isEmpty()) {
//            throw new ServiceException("存在子节点，不允许删除");
//        }
//
//        return this.deleteById(id);
//    }

    /**
     * 批量删除区域编码
     *
     * @param idList ID列表
     * @return 结果
     */
//    @Transactional(rollbackFor = Exception.class)
//    public int deleteSysRegionByIds(List<Long> idList) {
//        for (Long id : idList) {
//            this.deleteSysRegionById(id);
//        }
//        return idList.size();
//    }

    /**
     * 检查区域编码是否唯一
     *
     * @param areaCode 区域编码
     * @param id 当前记录ID
     * @return true-不唯一，false-唯一
     */
    public boolean checkAreaCodeUnique(String areaCode, Long id) {
        int count = this.mapper.checkAreaCodeUnique(areaCode, id);
        return count > 0;
    }

    /**
     * 设置父节点信息
     *
     * @param sysRegion 区域编码
     */
//    private void setParentInfo(SysRegion sysRegion) {
//        if (sysRegion.getParentId() == null) {
//            sysRegion.setParentId(0L);
//        }
//
//        if (sysRegion.getParentId() == 0L) {
//            // 根节点
//            sysRegion.setParentIds("0");
//            sysRegion.setTreeLabels(sysRegion.getAreaName());
//            sysRegion.setTreeLevel(BigDecimal.valueOf(1));
//        } else {
//            // 子节点
//            SysRegion parent = this.getById(sysRegion.getParentId());
//            if (parent != null) {
//                sysRegion.setParentIds(parent.getParentIds() + "," + parent.getId());
//                sysRegion.setTreeLabels(parent.getTreeLabels() + "/" + sysRegion.getAreaName());
//                sysRegion.setTreeLevel(parent.getTreeLevel().add(BigDecimal.ONE));
//            }
//        }
//    }

    /**
     * 设置排序信息
     *
     * @param sysRegion 区域编码
     */
//    private void setTreeSortInfo(SysRegion sysRegion) {
//        if (sysRegion.getTreeSort() == null) {
//            // 获取同级最大排序值
//            Integer maxSort = this.baseMapper.selectMaxTreeSort(sysRegion.getParentId());
//            sysRegion.setTreeSort(maxSort + 10);
//        }
//
//        // 构建tree_sorts
//        if (sysRegion.getParentId() == 0L) {
//            sysRegion.setTreeSorts(String.format("%010d", sysRegion.getTreeSort()));
//        } else {
//            SysRegion parent = this.getById(sysRegion.getParentId());
//            if (parent != null) {
//                sysRegion.setTreeSorts(parent.getTreeSorts() + "," + String.format("%010d", sysRegion.getTreeSort()));
//            }
//        }
//    }
}
