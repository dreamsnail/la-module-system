package com.kylin.system.service.impl;

import com.kylin.common.log.domain.OperLog;
import com.kylin.common.log.service.AsyncLogService;
import com.kylin.system.entity.SysOperLog;
import com.kylin.system.service.SysOperLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * la-common-log 默认给的 AsyncLogServiceImpl 是个空实现（只打印一行提示），
 * 落库这一步必须由宿主模块自己提供真实 bean 覆盖——这就是那个真实实现，把操作日志
 * 转成 SysOperLog 存进 sys_oper_log 表。
 * 4.0 之前这个类一直不存在，@Log 记录的操作日志实际上从来没有真正落过库。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@Service
public class AsyncLogServiceImpl implements AsyncLogService {

    @Autowired
    private SysOperLogService sysOperLogService;

    @Async
    @Override
    public void saveSysLog(OperLog operLog) {
        SysOperLog sysOperLog = new SysOperLog();
        BeanUtils.copyProperties(operLog, sysOperLog);
        sysOperLog.setOperTime(new Date());
        sysOperLogService.insert(sysOperLog);
    }
}
