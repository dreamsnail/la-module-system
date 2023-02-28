package com.kylin.system.mapper;

import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysPost;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 岗位信息 数据层
 * 
 * @author wuhao
 * @since 1.0 - 2019-02-11
 */
@Mapper
public interface SysPostMapper extends DataMapper<SysPost>
{

    /**
     * 根据用户ID获取岗位选择框列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    public List<Long> selectPostListByUserId(Long userId);

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public List<SysPost> selectPostsByUserName(String userName);

}
