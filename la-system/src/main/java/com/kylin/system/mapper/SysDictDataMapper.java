package com.kylin.system.mapper;

import com.kylin.common.core.mapper.DataMapper;
import com.kylin.system.entity.SysDictData;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 字典表 数据层
 * 
 * @author wuhao
 */
@Mapper
public interface SysDictDataMapper extends DataMapper<SysDictData>
{

    /**
     * 根据字典类型查询字典数据
     * 
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    public List<SysDictData> selectDictDataByType(String dictType);

}
