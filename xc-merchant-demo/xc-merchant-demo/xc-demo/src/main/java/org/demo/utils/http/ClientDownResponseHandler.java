package org.demo.utils.http;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.io.FileUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class ClientDownResponseHandler implements HttpClientResponseHandler<JSONObject> {

    private final String path;

    public ClientDownResponseHandler(String path) {
        this.path = path;
    }

    @Override
    public JSONObject handleResponse(ClassicHttpResponse response) throws HttpException, IOException {
        JSONObject ret = new JSONObject();
        Header[] returnHeaders = response.getHeaders();
        JSONObject headerJson = new JSONObject();
        for (Header header : returnHeaders) {
            headerJson.put(header.getName(), header.getValue());
        }
        int code = response.getCode();
        ret.put(ClientResponseCons.CODE, code);
        if (code != 200) {
            return ret;
        }
        //判断头部类型
        String contentType = headerJson.getString("Content-Type");
        if (contentType.contains("text/plain")) {
            String entity = EntityUtils.toString(response.getEntity(), "UTF-8");
            ret.put(ClientResponseCons.CODE, code);
            ret.put(ClientResponseCons.ENTITY, JSON.parseObject(entity));
            return ret;
        }
        //获取文件名称
        String fileName = headerJson.getString("Content-Disposition").split(";")[1].split("=")[1];
        String path = this.path + File.separator + fileName;
        InputStream stream = response.getEntity().getContent();
        FileUtils.copyInputStreamToFile(stream, new File(path));
        ret.put(ClientResponseCons.ENTITY, path);
        return ret;
    }
}
