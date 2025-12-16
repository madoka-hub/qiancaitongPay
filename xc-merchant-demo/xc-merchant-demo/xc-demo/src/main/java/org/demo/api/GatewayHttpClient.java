package org.demo.api;

import com.alibaba.fastjson2.JSONObject;

/**
 * 网关 HTTP 客户端抽象。
 * <p>
 * 便于在单元测试中替换真实的网络请求，防止调用外部环境。
 */
public interface GatewayHttpClient {

    /**
     * 发送 JSON 请求。
     *
     * @param url  网关地址
     * @param body 请求报文（JSON 字符串）
     * @return 解析后的 JSON 结果；若请求失败则返回 null
     */
    JSONObject postJson(String url, String body);
}

