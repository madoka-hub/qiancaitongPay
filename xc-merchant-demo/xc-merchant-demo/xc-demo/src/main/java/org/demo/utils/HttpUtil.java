package org.demo.utils;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.demo.utils.http.ClientDownResponseHandler;
import org.demo.utils.http.ClientResponseHandler;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class HttpUtil {

    /**
     * post请求
     *
     * @param url    请求地址
     * @param params 请求参数
     * @return
     */
    public static JSONObject postJSON(String url, Map<String, String> headers, String params) {
        try {
            if (StringUtils.isBlank(url) || StringUtils.isBlank(params)) {
                return null;
            }
            String encoding = StandardCharsets.UTF_8.displayName();
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json;charset=" + encoding);
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(httpPost::setHeader);
            }
            httpPost.setEntity(new StringEntity(params, ContentType.APPLICATION_JSON));
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                return client.execute(httpPost, new ClientResponseHandler(encoding));
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * post请求
     *
     * @param url    请求地址
     * @param params 请求参数
     * @return
     */
    public static JSONObject postJSON(String url, String params) {
        try {
            if (StringUtils.isBlank(url) || StringUtils.isBlank(params)) {
                return null;
            }
            String encoding = StandardCharsets.UTF_8.displayName();
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json;charset=" + encoding);
            httpPost.setEntity(new StringEntity(params, ContentType.APPLICATION_JSON));
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                return client.execute(httpPost, new ClientResponseHandler(encoding));
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * post下载请求
     *
     * @param url    请求地址
     * @param params 请求参数
     */
    public static JSONObject postDownJSON(String url, String params, String path) {
        try {
            if (StringUtils.isBlank(url) || StringUtils.isBlank(params)) {
                return null;
            }
            String encoding = StandardCharsets.UTF_8.displayName();
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json;charset=" + encoding);
            httpPost.setEntity(new StringEntity(params, ContentType.APPLICATION_JSON));
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                return client.execute(httpPost, new ClientDownResponseHandler(path));
            }
        } catch (Exception e) {
            return null;
        }
    }
}
