package org.demo.utils.http;

import com.alibaba.fastjson2.JSONObject;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ClientResponseHandler implements HttpClientResponseHandler<JSONObject> {

    private final String encoding;

    public ClientResponseHandler(String encoding) {
        this.encoding = encoding == null ? StandardCharsets.UTF_8.displayName() : encoding;
    }

    @Override
    public JSONObject handleResponse(ClassicHttpResponse response) throws HttpException, IOException {
        String entity = EntityUtils.toString(response.getEntity(), encoding);
        JSONObject ret = new JSONObject();
        ret.put(ClientResponseCons.ENTITY, entity);
        ret.put(ClientResponseCons.CODE, response.getCode());
        Header[] returnHeaders = response.getHeaders();
        JSONObject headerJson = new JSONObject();
        for (Header header : returnHeaders) {
            headerJson.put(header.getName(), header.getValue());
        }
        ret.put(ClientResponseCons.HEADER, headerJson);
        return ret;
    }
}
