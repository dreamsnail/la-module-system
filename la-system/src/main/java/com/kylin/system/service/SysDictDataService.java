package com.kylin.system.service;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.kylin.common.core.exception.CheckException;
import com.kylin.common.core.service.impl.DataServiceImpl;
import com.kylin.common.redis.service.RedisService;
import com.kylin.system.common.enums.SystemRedisKeys;
import com.kylin.system.common.utils.DictUtils;
import com.kylin.system.entity.SysDictData;
import com.kylin.system.mapper.SysDictDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.kylin.system.model.DictDataDTO;

/**
 * 字典 业务层处理
 * 
 * @author wuhao
 */
@Service
public class SysDictDataService extends DataServiceImpl<SysDictDataMapper, SysDictData>
{

    @Autowired
    private RedisService redisService;

    /** 字典类型字段值 */
    private static final String DICT_TYPE_FIELD = "dict_type";

    /**
     * 根据字典类型和字典键值查询字典数据信息
     * 
     * @param dictType 字典类型
     * @param dictValue 字典键值
     * @return 字典标签
     */
    public String selectDictLabel(String dictType, String dictValue)
    {
        SysDictData where = new SysDictData();
        where.getQueryWrapper().eq(DICT_TYPE_FIELD, dictType)
                .eq("dict_value", dictValue);
        SysDictData item = mapper.selectOne(where.getQueryWrapper());
        if(item != null) {
            return item.getDictLabel();
        }
        return null;
    }

    /**
     * 批量删除字典数据信息
     * 
     * @param dictCodes 需要删除的字典数据ID
     * @return 结果
     */
    public int deleteDictDataByIds(Long[] dictCodes)
    {
        int row = mapper.deleteBatchIds(Arrays.asList(dictCodes));
        if (row > 0)
        {
            DictUtils.clearDictCache();
        }
        return row;
    }

    /**
     * 新增保存字典数据信息
     * 
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int insertDictData(SysDictData dictData)
    {
        // 校验重复性
        checkDictLabelUnique(dictData);
        checkDictValueUnique(dictData);

        dictData.perInsert();
        int row = mapper.insert(dictData);
        if (row > 0)
        {
            DictUtils.clearDictCache();
        }
        return row;
    }

    /**
     * 修改保存字典数据信息
     * 
     * @param dictData 字典数据信息
     * @return 结果
     */
    public int updateDictData(SysDictData dictData)
    {
        // 校验重复性
        checkDictLabelUnique(dictData);
        checkDictValueUnique(dictData);

        dictData.perUpdate();
        int row = mapper.updateById(dictData);
        if (row > 0)
        {
            DictUtils.clearDictCache();
        }
        return row;
    }


    /**
     * 校验字典标签是否唯一
     *
     * @param dictData 字典信息
     * @return
     */
    public void checkDictLabelUnique(SysDictData dictData)
    {
        Long dictDataId = ObjectUtils.isEmpty(dictData.getId()) ? -1L : dictData.getId();
        SysDictData where = new SysDictData();
        where.getQueryWrapper().eq("dict_label", dictData.getDictLabel())
                .eq(DICT_TYPE_FIELD, dictData.getDictType());
        SysDictData info = mapper.selectOne(where.getQueryWrapper());
        if (ObjectUtils.isNotEmpty(info) && !info.getId().equals(dictDataId))
        {
            throw new CheckException("数据标签已存在");
        }
    }

    /**
     * 校验字典标签值是否唯一
     *
     * @param dictData 字典信息
     * @return 结果
     */
    public void checkDictValueUnique(SysDictData dictData)
    {
        Long dictDataId = ObjectUtils.isEmpty(dictData.getId()) ? -1L : dictData.getId();
        SysDictData where = new SysDictData();
        where.getQueryWrapper().eq("dict_value", dictData.getDictValue())
                .eq(DICT_TYPE_FIELD, dictData.getDictType());
        SysDictData info = mapper.selectOne(where.getQueryWrapper());
        if (ObjectUtils.isNotEmpty(info) && !info.getId().equals(dictDataId))
        {
            throw new CheckException("标签键值已存在");
        }
    }

    /**
     * 获取所有的数据字典值(前端使用）
     * 返回格式: {dict_type: [{dict_label: "标签", dict_value: "值", css_class: "", list_class: ""}]}
     */
    public Map<String, List<DictDataDTO>> getAllDictData() {
        List<SysDictData> list = redisService.getCacheList(SystemRedisKeys.SYS_DICT_DATA_KEY.key());
        if(CollectionUtils.isEmpty(list)) {
            SysDictData where = new SysDictData();
            // 只查询状态正常的字典数据
            where.getQueryWrapper().eq("status", "0").orderByAsc("dict_sort");
            list = mapper.selectList(where.getQueryWrapper());
            if(!CollectionUtils.isEmpty(list)) {
                redisService.setCacheList(SystemRedisKeys.SYS_DICT_DATA_KEY.key(), list);
            }
        }

        // 根据dict_type聚合并转换为DTO格式
        Map<String, List<DictDataDTO>> result = list.stream()
                .filter(item -> "0".equals(item.getStatus())) // 过滤状态正常的数据
                .collect(Collectors.groupingBy(
                        SysDictData::getDictType,
                        Collectors.mapping(
                                item -> new DictDataDTO(
                                        item.getDictLabel(),
                                        item.getDictValue(),
                                        item.getCssClass(),
                                        item.getListClass()
                                ),
                                Collectors.toList()
                        )
                ));
        
        return result;
    }

    /**
     * 清理缓存
     */
    protected void clearCache() {
        redisService.deleteObject(SystemRedisKeys.SYS_DICT_DATA_KEY.key());
    }

}
