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

}
