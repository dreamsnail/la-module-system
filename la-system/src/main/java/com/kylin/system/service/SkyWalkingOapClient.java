package com.kylin.system.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.system.common.config.LogSearchProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * SkyWalking OAP GraphQL 查询客户端。
 * 4.0：Phase 4（R3）—— 日志检索/全链路检索都不重新实现查询引擎，直接转发给
 * OAP 已经提供好的 queryLogs/queryTrace。
 *
 * @author wuhao
 * @version 1.0 - 4.0
 */
@Component
@Slf4j
@EnableConfigurationProperties(LogSearchProperties.class)
public class SkyWalkingOapClient {

    @Autowired
    private LogSearchProperties logSearchProperties;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 执行一次 GraphQL 查询，返回 data 节点内容。
     *
     * @param graphqlQuery GraphQL 查询语句
     * @param variables 查询变量
     * @return data 节点（GraphQL 查询若返回 errors，这里直接抛 ServiceException）
     */
    public JSONObject query(String graphqlQuery, Map<String, Object> variables) {
        String url = logSearchProperties.getOapGraphqlUrl();
        if (StringUtils.isBlank(url)) {
            throw new ServiceException("日志检索功能未配置，请设置 la.log-search.oap-graphql-url 指向 SkyWalking OAP 的 GraphQL 地址");
        }

        JSONObject requestBody = new JSONObject();
        requestBody.put("query", graphqlQuery);
        requestBody.put("variables", variables);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody.toJSONString(), headers);

        JSONObject result;
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            result = JSON.parseObject(response.getBody());
        } catch (Exception e) {
            log.error("调用 SkyWalking OAP GraphQL 接口失败，url={}", url, e);
            throw new ServiceException("日志检索服务暂不可用，请检查 SkyWalking OAP 是否正常运行");
        }

        JSONArray errors = result == null ? null : result.getJSONArray("errors");
        if (errors != null && !errors.isEmpty()) {
            log.warn("SkyWalking OAP GraphQL 查询返回错误：{}", errors.toJSONString());
            throw new ServiceException("日志检索查询失败：" + errors.getJSONObject(0).getString("message"));
        }
        return result.getJSONObject("data");
    }
}
