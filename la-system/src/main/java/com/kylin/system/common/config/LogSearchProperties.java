package com.kylin.system.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 日志检索配置。
 * 4.0：Phase 4（R3）—— "搜索模式"（关键词/traceId 检索）和"全链路检索"都不自己
 * 重新实现一套查询引擎，直接代理 SkyWalking OAP 的 GraphQL 接口：
 * queryLogs 本身就支持 keywordsOfContent 全文检索和按 traceId 关联查询，
 * queryTrace 直接给出完整调用树，没有必要自己再对接 ES 写一遍等价逻辑。
 * 对应配置项：la.log-search.oap-graphql-url。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@Data
@ConfigurationProperties(prefix = "la.log-search")
public class LogSearchProperties {

    /**
     * SkyWalking OAP 的 GraphQL 查询地址，比如 http://127.0.0.1:12800/graphql。
     * 不配置时日志检索接口会直接报错提示未配置，而不是静默返回空结果。
     */
    private String oapGraphqlUrl;
}
