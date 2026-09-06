package com.kylin.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.beans.ResultBean;
import com.kylin.system.service.LogSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 日志检索。
 * 4.0：Phase 4（R3）—— 后端部分。前端检索页面留给 Phase 5 一起做，这里先把
 * 关键词检索 / 按 traceId 查日志 / 按 traceId 查调用树 三个接口准备好。
 * 依赖 la.log-search.oap-graphql-url 指向一个真实可达的 SkyWalking OAP。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@RestController
@RequestMapping("/system/logsearch")
public class LogSearchController {

    @Autowired
    private LogSearchService logSearchService;

    /**
     * 关键词全文检索（对应"搜索模式"）
     *
     * @param keyword 检索关键词
     * @param startTime 起始时间（毫秒时间戳），不传默认最近一小时
     * @param endTime 结束时间（毫秒时间戳），不传默认当前时间
     * @param pageNum 页码，默认 1
     * @param pageSize 每页条数，默认 20
     */
    @SaCheckPermission("system:logsearch:list")
    @GetMapping("/keyword")
    public ResultBean<JSONObject> searchByKeyword(
            @RequestParam String keyword,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        return ResultBean.onSuccess(logSearchService.searchByKeyword(keyword, startTime, endTime, pageNum, pageSize));
    }

    /**
     * 按 traceId 查这条链路命中的所有日志行
     *
     * @param traceId SkyWalking traceId
     * @param startTime 起始时间（毫秒时间戳），不传默认最近一小时
     * @param endTime 结束时间（毫秒时间戳），不传默认当前时间
     */
    @SaCheckPermission("system:logsearch:list")
    @GetMapping("/trace/{traceId}/logs")
    public ResultBean<JSONObject> searchLogsByTraceId(
            @PathVariable String traceId,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime) {
        return ResultBean.onSuccess(logSearchService.searchLogsByTraceId(traceId, startTime, endTime));
    }

    /**
     * 按 traceId 查完整调用树（对应"全链路检索"）
     *
     * @param traceId SkyWalking traceId
     */
    @SaCheckPermission("system:logsearch:list")
    @GetMapping("/trace/{traceId}")
    public ResultBean<JSONObject> queryTraceTree(@PathVariable String traceId) {
        return ResultBean.onSuccess(logSearchService.queryTraceTree(traceId));
    }
}
