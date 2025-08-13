package com.kylin.system.mapper;

import com.kylin.common.core.mapper.TreeMapper;
import com.kylin.system.entity.SysRegion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 省市区编码表Mapper接口
 *
 * @author wuhao
 * @date 2025-01-12
 */
@Mapper
public interface SysRegionMapper extends TreeMapper<SysRegion> {

    /**
     * 根据父节点ID查询子节点
     *
     * @param parentId 父节点ID
     * @return 子节点列表
     */
    List<SysRegion> selectChildrenByParentId(@Param("parentId") Long parentId);

    /**
     * 检查区域编码是否唯一
     *
     * @param areaCode 区域编码
     * @param id 当前记录ID（排除自己）
     * @return 数量
     */
    int checkAreaCodeUnique(@Param("areaCode") String areaCode, @Param("id") Long id);

    /**
     * 查询最大排序值
     *
     * @param parentId 父节点ID
     * @return 最大排序值
     */
    Integer selectMaxTreeSort(@Param("parentId") Long parentId);
}
