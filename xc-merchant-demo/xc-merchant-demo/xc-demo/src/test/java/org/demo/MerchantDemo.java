package org.demo;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.demo.utils.HttpUtil;
import org.demo.utils.MD5Util;
import org.demo.utils.RSAUtil;
import org.demo.utils.http.ClientResponseCons;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Demo 示例
 */
public class MerchantDemo {
    private static final Logger log = LoggerFactory.getLogger(MerchantDemo.class);
    //商户RSA私钥
    private static String privateKey = null;
    //Cloud RSA公钥
    private static String cloudPublicKey = null;

    static {
        try {
            String path = MerchantDemo.class.getClassLoader().getResource("cert").getPath();
            privateKey = new String(Files.readAllBytes(Paths.get(path + "/private_key.pem")));
            cloudPublicKey = new String(Files.readAllBytes(Paths.get(path + "/cloud_public_key.pem")));
        } catch (Exception e) {
            log.error("初始化密钥失败: {}", e.getMessage(), e);
        }
    }

    private static final String appId = "7348882579718766592";
    private static final String serviceUrl = "https://qztuat.xc-fintech.com/gateway/soa";
    private static final String version = "4.0";

    @Test
    public void openPayAccount() throws Exception {
        try {
            String outRequestNo = UUID.randomUUID().toString().replaceAll("-", "");
            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
            String service = "open.pay.account.page.url";
            JSONObject request = new JSONObject();
            request.put("app_id", appId);
            request.put("timestamp", timestamp);
            request.put("version", version);
            request.put("service", service);
            JSONObject params = new JSONObject();
            params.put("out_request_no", outRequestNo);
            params.put("register_name", "测试企业");
            params.put("enterprise_type", "1");
            params.put("legal_mobile", "13805848274");
            params.put("business_license", RSAUtil.encrypt(cloudPublicKey, "123456789012345678"));
            params.put("back_url", "https://www.baidu.com");
            request.put("params", params);
            //签名 app_id + timestamp + version + service + params
            String signStr = appId + timestamp + version + service + params.toJSONString();
            String sign = RSAUtil.sign(privateKey, signStr);
            request.put("sign", sign);
            JSONObject result = doRequest(request, true);
            log.info("result: {}", result);
        } catch (Exception e) {
            log.error("调用接口失败: {}", e.getMessage(), e);
        }
    }

    @Test
    public void fileUpload() throws Exception {
        try {
            String path = this.getClass().getClassLoader().getResource("img").getPath();
            byte[] imgBytes = FileUtils.readFileToByteArray(new File(path + "/test.jpg"));

            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
            String service = "file.upload.commn";
            JSONObject request = new JSONObject();
            request.put("app_id", appId);
            request.put("timestamp", timestamp);
            request.put("version", version);
            request.put("service", service);
            JSONObject params = new JSONObject();
            params.put("file_name", "test");
            params.put("file_type", "jpg");
            params.put("file_hash", MD5Util.sign(imgBytes));
            request.put("params", params);
            //签名 app_id + timestamp + version + service + params
            String signStr = appId + timestamp + version + service + params.toJSONString();
            String sign = RSAUtil.sign(privateKey, signStr);
            request.put("sign", sign);
            params.put("file_content", Base64.encodeBase64String(imgBytes));
            JSONObject result = doRequest(request, false);
            log.info("result: {}", result);
        } catch (Exception e) {
            log.error("调用接口失败: {}", e.getMessage(), e);
        }
    }


    private static JSONObject doRequest(JSONObject request, boolean printRequest) throws Exception {
        if(printRequest) {
            log.info("request: {}", request);
        }
        //调用接口
        JSONObject response = HttpUtil.postJSON(serviceUrl, request.toJSONString());
        if (response == null) {
            throw new Exception("调用接口失败");
        }
        JSONObject body = response.getJSONObject(ClientResponseCons.ENTITY);
        if (body == null) {
            throw new Exception("调用接口失败");
        }
        log.info("response: {}", body);
        //返回报文验证签名
        String status = body.getString("status");
        if (!"SUCCESS".equals(status)) {
            throw new Exception(body.getString("error_code") + ":" + body.getString("message"));
        }
        String responseSign = body.getString("sign");
        String responseBody = body.getString("result");
        boolean verify = RSAUtil.verify(cloudPublicKey, responseBody, responseSign);
        if (!verify) {
            throw new Exception("验签失败");
        }
        return JSONObject.parseObject(responseBody);
    }
}
