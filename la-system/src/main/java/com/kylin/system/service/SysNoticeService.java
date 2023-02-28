package com.kylin.system.service;

import com.kylin.common.core.service.impl.DataServiceImpl;
import com.kylin.system.entity.SysNotice;
import com.kylin.system.mapper.SysNoticeMapper;
import org.springframework.stereotype.Service;

/**
 * 系统公告 服务层处理
 *
 * @author wuhao
 * @since  1.0 - 2021-03-28
 */
@Service
public class SysNoticeService extends DataServiceImpl<SysNoticeMapper, SysNotice> {
}
