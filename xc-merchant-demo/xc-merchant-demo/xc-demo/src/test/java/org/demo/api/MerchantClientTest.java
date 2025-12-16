package org.demo.api;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.demo.api.dto.*;
import org.demo.utils.MD5Util;
import org.demo.utils.RSAUtil;
import org.demo.utils.http.ClientResponseCons;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

/**
 * MerchantClient 单元测试，完全离线运行，保证在 CI 环境下也能校验签名逻辑。
 */
public class MerchantClientTest {

    private String privateKey;
    private String publicKey;
    private MerchantClient client;
    private MemoryHttpClient httpClient;

    @BeforeEach
    void setUp() throws Exception {
        // 动态生成一对密钥，避免依赖外部证书文件
        Map<String, String> keys = RSAUtil.generateKeyPair();
        privateKey = keys.get(RSAUtil.PRIVATE_KEY);
        publicKey = keys.get(RSAUtil.PUBLIC_KEY);
        httpClient = new MemoryHttpClient();
        client = new MerchantClient("app-001", "4.0", "https://mock", privateKey, publicKey, httpClient);
    }

    @Test
    void buildSignedRequestShouldContainValidSignature() throws Exception {
        JSONObject params = new JSONObject();
        params.put("demo", "value");
        JSONObject signed = client.buildSignedRequest("demo.service", params);

        String signStr = signed.getString("app_id")
                + signed.getString("timestamp")
                + signed.getString("version")
                + signed.getString("service")
                + params.toJSONString();
        boolean verify = RSAUtil.verify(privateKey, signStr, signed.getString("sign"));
        Assertions.assertTrue(verify, "签名应该能被私钥对应的公钥验签");
    }

    @Test
    void executeShouldVerifyResponseSignature() throws Exception {
        // 构造业务返回数据
        JSONObject biz = new JSONObject();
        biz.put("status", "ok");
        String bizBody = biz.toJSONString();
        String sign = RSAUtil.sign(privateKey, bizBody);
        JSONObject entity = new JSONObject();
        entity.put("status", "SUCCESS");
        entity.put("result", bizBody);
        entity.put("sign", sign);
        JSONObject gateway = new JSONObject();
        gateway.put(ClientResponseCons.ENTITY, entity);
        httpClient.setFixedResponse(gateway);

        JSONObject params = new JSONObject();
        params.put("any", "value");
        JSONObject result = client.execute("demo.service", params);
        Assertions.assertEquals("ok", result.getString("status"));
    }

    @Test
    void openAccountAndUploadShouldPrepareCorrectFields() throws Exception {
        // 设置一个空的响应，避免网络调用
        JSONObject biz = new JSONObject();
        biz.put("mock", true);
        String bizBody = biz.toJSONString();
        String sign = RSAUtil.sign(privateKey, bizBody);
        JSONObject entity = new JSONObject();
        entity.put("status", "SUCCESS");
        entity.put("result", bizBody);
        entity.put("sign", sign);
        JSONObject gateway = new JSONObject();
        gateway.put(ClientResponseCons.ENTITY, entity);
        httpClient.setFixedResponse(gateway);

        OpenPayAccountRequest openReq = OpenPayAccountRequest.builder()
                .outRequestNo(UUID.randomUUID().toString().replaceAll("-", ""))
                .registerName("测试企业")
                .enterpriseType("1")
                .legalMobile("13800000000")
                .businessLicense("license")
                .backUrl("https://callback.test")
                .build();
        JSONObject openResult = client.openPayAccountPageUrl(openReq);
        Assertions.assertTrue(openResult.getBoolean("mock"));

        byte[] fileBytes = "hello".getBytes(StandardCharsets.UTF_8);
        FileUploadRequest uploadRequest = FileUploadRequest.builder()
                .fileName("demo")
                .fileType("txt")
                .fileBytes(fileBytes)
                .build();
        client.uploadCommonFile(uploadRequest);

        JSONObject lastRequest = httpClient.getLastRequest();
        JSONObject params = lastRequest.getJSONObject("params");
        Assertions.assertEquals(MD5Util.sign(fileBytes), params.getString("file_hash"));
        Assertions.assertNotNull(params.getString("file_content"));
    }

    @Test
    void bankAccountRequestShouldEncryptSensitiveFields() throws Exception {
        JSONObject biz = new JSONObject();
        biz.put("mock", true);
        String bizBody = biz.toJSONString();
        String sign = RSAUtil.sign(privateKey, bizBody);
        JSONObject entity = new JSONObject();
        entity.put("status", "SUCCESS");
        entity.put("result", bizBody);
        entity.put("sign", sign);
        JSONObject gateway = new JSONObject();
        gateway.put(ClientResponseCons.ENTITY, entity);
        httpClient.setFixedResponse(gateway);

        OpenBankAccountRequest request = OpenBankAccountRequest.builder()
                .outRequestNo("REQ001")
                .registerName("注册名")
                .legalMobile("13800138000")
                .enterpriseType("09")
                .businessLicense("91310100xxxx")
                .legalId("320101198001011234")
                .bankCardNo("622202*********001")
                .backUrl("https://notify")
                .build();
        client.openBankAccountPageUrl(request);

        JSONObject last = httpClient.getLastRequest();
        JSONObject params = last.getJSONObject("params");
        String legalIdEnc = params.getString("legal_id");
        String decoded = RSAUtil.decrypt(privateKey, legalIdEnc);
        Assertions.assertEquals("320101198001011234", decoded);
    }

    @Test
    void splitFundShouldAssembleRuleArray() throws Exception {
        JSONObject biz = new JSONObject();
        biz.put("mock", true);
        String bizBody = biz.toJSONString();
        String sign = RSAUtil.sign(privateKey, bizBody);
        JSONObject entity = new JSONObject();
        entity.put("status", "SUCCESS");
        entity.put("result", bizBody);
        entity.put("sign", sign);
        JSONObject gateway = new JSONObject();
        gateway.put(ClientResponseCons.ENTITY, entity);
        httpClient.setFixedResponse(gateway);

        FundSplitRequest request = FundSplitRequest.builder()
                .outRequestNo("REQ002")
                .accountNo("ACC001")
                .splitType("01")
                .splitAmount("100")
                .backUrl("https://notify")
                .splitList(Arrays.asList(
                        FundSplitRequest.SplitRule.builder().accountNo("A1").amount("50").remark("first").build(),
                        FundSplitRequest.SplitRule.builder().accountNo("A2").amount("50").build()
                ))
                .build();
        client.splitFund(request);
        JSONObject params = httpClient.getLastRequest().getJSONObject("params");
        JSONArray list = params.getJSONArray("split_list");
        Assertions.assertEquals(2, list.size());
        Assertions.assertEquals("first", list.getJSONObject(0).getString("remark"));
    }

    /**
     * 内存中的 HTTP 客户端实现，用于拦截发送的请求报文并返回预设响应。
     */
    private static class MemoryHttpClient implements GatewayHttpClient {
        private JSONObject lastRequest;
        private JSONObject fixedResponse;

        @Override
        public JSONObject postJson(String url, String body) {
            this.lastRequest = JSONObject.parseObject(body);
            return fixedResponse;
        }

        public JSONObject getLastRequest() {
            return lastRequest;
        }

        public void setFixedResponse(JSONObject fixedResponse) {
            this.fixedResponse = fixedResponse;
        }
    }
}
