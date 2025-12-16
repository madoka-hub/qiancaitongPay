package org.demo.api;

import com.alibaba.fastjson2.JSONObject;
import org.demo.utils.HttpUtil;

/**
 * 默认的 HTTP 客户端实现，直接委托给现有的 {@link HttpUtil}。
 */
public class HttpClientAdapter implements GatewayHttpClient {
    @Override
    public JSONObject postJson(String url, String body) {
        return HttpUtil.postJSON(url, body);
    }
}

