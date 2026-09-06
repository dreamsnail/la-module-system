package com.kylin.system.service;

import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.validator.Assert;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志检索业务层。
 * 4.0：Phase 4（R3）"搜索模式"—— 关键词全文检索 / 按 traceId 查全链路，
 * 全部代理给 SkyWalking OAP 的 GraphQL 接口（{@link SkyWalkingOapClient}），
 * 不自己对接 ES 重新实现一遍查询逻辑。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@Service
public class LogSearchService {

    /** SkyWalking GraphQL Duration 参数在 SECOND 粒度下要求的时间格式 */
    private static final DateTimeFormatter DURATION_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HHmmss");

    /** 默认查询最近多久的日志（毫秒），前端没传时间范围时兜底用 */
    private static final long DEFAULT_QUERY_RANGE_MILLIS = 60 * 60 * 1000L;

    @Autowired
    private SkyWalkingOapClient oapClient;

    /**
     * 关键词全文检索。
     *
     * @param keyword 检索关键词
     * @param startTime 起始时间（毫秒时间戳），为空默认往前推一小时
     * @param endTime 结束时间（毫秒时间戳），为空默认当前时间
     * @param pageNum 页码，默认 1
     * @param pageSize 每页条数，默认 20
     */
    public JSONObject searchByKeyword(String keyword, Long startTime, Long endTime, Integer pageNum, Integer pageSize) {
        Assert.isBlank("检索关键词不能为空", keyword);

        String query = "query($keyword: String!, $start: String!, $end: String!, $pageNum: Int!, $pageSize: Int!) {"
                + " queryLogs(condition: {"
                + "   keywordsOfContent: [$keyword],"
                + "   queryDuration: { start: $start, end: $end, step: SECOND },"
                + "   paging: { pageNum: $pageNum, pageSize: $pageSize },"
                + "   queryOrder: DES"
                + " }) { logs { serviceName timestamp content traceId endpointName } } }";

        Map<String, Object> variables = new HashMap<>();
        variables.put("keyword", keyword);
        variables.put("start", formatDuration(defaultIfNull(startTime, System.currentTimeMillis() - DEFAULT_QUERY_RANGE_MILLIS)));
        variables.put("end", formatDuration(defaultIfNull(endTime, System.currentTimeMillis())));
        variables.put("pageNum", pageNum == null ? 1 : pageNum);
        variables.put("pageSize", pageSize == null ? 20 : pageSize);

        return oapClient.query(query, variables);
    }

    /**
     * 按 traceId 查这条链路对应的所有日志行（不是调用树，是原始日志内容）。
     *
     * @param traceId SkyWalking 生成的 traceId（日志行里 %tid 打印出来的那个值）
     * @param startTime 起始时间（毫秒时间戳），为空默认往前推一小时
     * @param endTime 结束时间（毫秒时间戳），为空默认当前时间
     */
    public JSONObject searchLogsByTraceId(String traceId, Long startTime, Long endTime) {
        Assert.isBlank("traceId 不能为空", traceId);

        String query = "query($traceId: String!, $start: String!, $end: String!) {"
                + " queryLogs(condition: {"
                + "   relatedTrace: { traceId: $traceId },"
                + "   queryDuration: { start: $start, end: $end, step: SECOND },"
                + "   paging: { pageNum: 1, pageSize: 200 },"
                + "   queryOrder: ASC"
                + " }) { logs { serviceName timestamp content traceId endpointName } } }";

        Map<String, Object> variables = new HashMap<>();
        variables.put("traceId", traceId);
        variables.put("start", formatDuration(defaultIfNull(startTime, System.currentTimeMillis() - DEFAULT_QUERY_RANGE_MILLIS)));
        variables.put("end", formatDuration(defaultIfNull(endTime, System.currentTimeMillis())));

        return oapClient.query(query, variables);
    }

    /**
     * 按 traceId 查完整调用树（跨服务的每一个 span）。
     *
     * @param traceId SkyWalking 生成的 traceId
     */
    public JSONObject queryTraceTree(String traceId) {
        Assert.isBlank("traceId 不能为空", traceId);

        String query = "query($traceId: ID!) {"
                + " queryTrace(traceId: $traceId) { spans {"
                + "   traceId segmentId spanId parentSpanId serviceCode serviceInstanceName"
                + "   startTime endTime endpointName type peer component isError layer"
                + " } } }";

        Map<String, Object> variables = new HashMap<>();
        variables.put("traceId", traceId);

        return oapClient.query(query, variables);
    }

    private long defaultIfNull(Long value, long fallback) {
        return value == null ? fallback : value;
    }

    private String formatDuration(long epochMillis) {
        // 4.0：SkyWalking OAP 的 Duration 查询窗口按 UTC 解释这个字符串，不是宿主应用的
        // 本地时区——之前用 ZoneId.systemDefault()，在 CST（UTC+8）环境下查询窗口整体
        // 偏移了 8 小时，导致关键词/按 traceId 查日志两个接口都永远搜不到任何结果
        // （runtime 验证时先测的关键词检索，用直接 curl OAP 的手工请求对比出这个偏差）。
        return DURATION_FORMAT.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC));
    }
}
