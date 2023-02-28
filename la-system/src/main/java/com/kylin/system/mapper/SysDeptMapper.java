package com.kylin.system.mapper;

import com.kylin.common.core.mapper.TreeMapper;
import com.kylin.system.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 部门管理 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysDeptMapper extends TreeMapper<SysDept>
{
    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    public List<Integer> selectDeptListByRoleId(Long roleId);

    /**
     * 查询部门是否存在用户
     *
     * @param deptId 部门ID
     * @return 结果
     */
    public int checkDeptExistUser(Long deptId);

}
