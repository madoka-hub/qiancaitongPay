package org.demo.api;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.demo.api.dto.*;
import org.demo.utils.MD5Util;
import org.demo.utils.RSAUtil;
import org.demo.utils.http.ClientResponseCons;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 钱财通网关客户端，封装签名、验签、报文组装等通用流程。
 */
@Slf4j
public class MerchantClient {

    /** 应用编号 */
    private final String appId;
    /** 接口版本号 */
    private final String version;
    /** 网关地址 */
    private final String serviceUrl;
    /** 商户私钥（PEM 字符串） */
    private final String merchantPrivateKey;
    /** 平台公钥（PEM 字符串） */
    private final String cloudPublicKey;
    /** HTTP 客户端，默认走线上实现，测试可注入替身 */
    private final GatewayHttpClient httpClient;

    public MerchantClient(String appId, String version, String serviceUrl, String merchantPrivateKey, String cloudPublicKey) {
        this(appId, version, serviceUrl, merchantPrivateKey, cloudPublicKey, new HttpClientAdapter());
    }

    public MerchantClient(String appId, String version, String serviceUrl, String merchantPrivateKey, String cloudPublicKey, GatewayHttpClient httpClient) {
        this.appId = appId;
        this.version = version;
        this.serviceUrl = serviceUrl;
        this.merchantPrivateKey = merchantPrivateKey;
        this.cloudPublicKey = cloudPublicKey;
        this.httpClient = httpClient;
    }

    /**
     * 构建带签名的请求报文。
     *
     * @param service 业务编码
     * @param params  业务参数
     * @return 完整请求 JSON
     * @throws Exception RSA 签名异常
     */
    public JSONObject buildSignedRequest(String service, JSONObject params) throws Exception {
        JSONObject request = new JSONObject(true);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        request.put("app_id", appId);
        request.put("timestamp", timestamp);
        request.put("version", version);
        request.put("service", service);
        request.put("params", params);
        // 按照文档要求组装签名明文
        String signStr = appId + timestamp + version + service + params.toJSONString();
        String sign = RSAUtil.sign(merchantPrivateKey, signStr);
        request.put("sign", sign);
        return request;
    }

    /**
     * 通用请求处理，自动签名并校验返回签名。
     *
     * @param service 业务编码
     * @param params  业务参数
     * @return 返回的业务数据 JSON
     * @throws Exception 网络异常或验签失败
     */
    public JSONObject execute(String service, JSONObject params) throws Exception {
        JSONObject request = buildSignedRequest(service, params);
        JSONObject response = httpClient.postJson(serviceUrl, request.toJSONString());
        if (response == null) {
            throw new Exception("请求网关失败，未收到返回结果");
        }
        return parseAndVerifyResponse(response);
    }

    /**
     * 解析响应并验证平台签名。
     *
     * @param response 网关返回的完整 JSON
     * @return 业务结果 JSON
     * @throws Exception 验签或状态失败
     */
    public JSONObject parseAndVerifyResponse(JSONObject response) throws Exception {
        JSONObject body = response.getJSONObject(ClientResponseCons.ENTITY);
        if (body == null) {
            throw new Exception("返回体缺失 entity 字段");
        }
        if (!Objects.equals("SUCCESS", body.getString("status"))) {
            throw new Exception(body.getString("error_code") + ":" + body.getString("message"));
        }
        String responseSign = body.getString("sign");
        String responseBody = body.getString("result");
        boolean verify = RSAUtil.verify(cloudPublicKey, responseBody, responseSign);
        if (!verify) {
            throw new Exception("平台返回验签失败");
        }
        return JSONObject.parseObject(responseBody);
    }

    /**
     * 通用文件上传。
     */
    public JSONObject uploadCommonFile(FileUploadRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("file_name", request.getFileName());
        params.put("file_type", request.getFileType());
        String fileHash = MD5Util.sign(request.getFileBytes());
        params.put("file_hash", fileHash);
        params.put("file_content", Base64.encodeBase64String(request.getFileBytes()));
        return execute("file.upload.commn", params);
    }

    /**
     * 文件下载。
     */
    public JSONObject downloadCommonFile(FileDownloadRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("file_no", request.getFileNo());
        return execute("file.download.commn", params);
    }

    /**
     * 获取银行开户页面 URL。
     */
    public JSONObject openBankAccountPageUrl(OpenBankAccountRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("register_name", request.getRegisterName());
        params.put("legal_mobile", request.getLegalMobile());
        params.put("enterprise_type", request.getEnterpriseType());
        putIfNotBlank(params, "business_scope", request.getBusinessScope());
        putIfNotBlank(params, "industry_type", request.getIndustryType());
        putIfNotBlank(params, "registered_capital", request.getRegisteredCapital());
        putIfNotBlank(params, "legal_name", request.getLegalName());
        putEncrypted(params, "legal_id", request.getLegalId());
        putIfNotBlank(params, "legal_id_type", request.getLegalIdType());
        putIfNotBlank(params, "legal_id_start_date", request.getLegalIdStartDate());
        putIfNotBlank(params, "legal_id_end_date", request.getLegalIdEndDate());
        putIfNotBlank(params, "legal_id_front", request.getLegalIdFront());
        putIfNotBlank(params, "legal_id_back", request.getLegalIdBack());
        putIfNotBlank(params, "special_qualification", request.getSpecialQualification());
        putIfNotBlank(params, "business_license_name", request.getBusinessLicenseName());
        putEncrypted(params, "business_license", request.getBusinessLicense());
        putIfNotBlank(params, "business_license_start_date", request.getBusinessLicenseStartDate());
        putIfNotBlank(params, "business_license_end_date", request.getBusinessLicenseEndDate());
        putIfNotBlank(params, "business_license_photo", request.getBusinessLicensePhoto());
        putIfNotBlank(params, "address", request.getAddress());
        putIfNotBlank(params, "biz_license_scope", request.getBizLicenseScope());
        putIfNotBlank(params, "business_province", request.getBusinessProvince());
        putIfNotBlank(params, "business_city", request.getBusinessCity());
        putIfNotBlank(params, "business_area", request.getBusinessArea());
        putIfNotBlank(params, "operator_info_legal", request.getOperatorInfoLegal());
        putIfNotBlank(params, "operator_name", request.getOperatorName());
        putEncrypted(params, "operator_id", request.getOperatorId());
        putIfNotBlank(params, "operator_id_type", request.getOperatorIdType());
        putIfNotBlank(params, "operator_id_start_date", request.getOperatorIdStartDate());
        putIfNotBlank(params, "operator_id_end_date", request.getOperatorIdEndDate());
        putIfNotBlank(params, "operator_id_front", request.getOperatorIdFront());
        putIfNotBlank(params, "operator_id_back", request.getOperatorIdBack());
        putIfNotBlank(params, "operator_mobile", request.getOperatorMobile());
        putIfNotBlank(params, "bank_type", request.getBankType());
        putIfNotBlank(params, "bank_code", request.getBankCode());
        putIfNotBlank(params, "open_agreement", request.getOpenAgreement());
        putEncrypted(params, "bank_card_no", request.getBankCardNo());
        putIfNotBlank(params, "bank_card_name", request.getBankCardName());
        putIfNotBlank(params, "bank_branch", request.getBankBranch());
        putIfNotBlank(params, "bank_province", request.getBankProvince());
        putIfNotBlank(params, "bank_city", request.getBankCity());
        putIfNotBlank(params, "bank_area", request.getBankArea());
        putIfNotBlank(params, "bank_reserve_mobile", request.getBankReserveMobile());
        appendSimplePersons(params, "enterprise_stockholder_infos", request.getEnterpriseStockholderInfos());
        appendBeneficiaries(params, "enterprise_beneficiary_infos", request.getEnterpriseBeneficiaryInfos());
        putIfNotBlank(params, "remark", request.getRemark());
        putIfNotBlank(params, "source", request.getSource());
        putIfNotBlank(params, "back_url", request.getBackUrl());
        return execute("open.bank.account.page.url", params);
    }

    /**
     * 获取支付开户页面 URL。
     */
    public JSONObject openPayAccountPageUrl(OpenPayAccountRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("register_name", request.getRegisterName());
        params.put("enterprise_type", request.getEnterpriseType());
        params.put("legal_mobile", request.getLegalMobile());
        putIfNotBlank(params, "business_scope", request.getBusinessScope());
        putIfNotBlank(params, "industry_type", request.getIndustryType());
        putIfNotBlank(params, "registered_capital", request.getRegisteredCapital());
        putIfNotBlank(params, "legal_name", request.getLegalName());
        putIfNotBlank(params, "legal_email", request.getLegalEmail());
        putEncrypted(params, "legal_id", request.getLegalId());
        putIfNotBlank(params, "legal_id_type", request.getLegalIdType());
        putIfNotBlank(params, "legal_id_start_date", request.getLegalIdStartDate());
        putIfNotBlank(params, "legal_id_end_date", request.getLegalIdEndDate());
        putIfNotBlank(params, "legal_id_front", request.getLegalIdFront());
        putIfNotBlank(params, "legal_id_back", request.getLegalIdBack());
        putIfNotBlank(params, "business_license_name", request.getBusinessLicenseName());
        putEncrypted(params, "business_license", request.getBusinessLicense());
        putIfNotBlank(params, "business_license_start_date", request.getBusinessLicenseStartDate());
        putIfNotBlank(params, "business_license_end_date", request.getBusinessLicenseEndDate());
        putIfNotBlank(params, "business_license_photo", request.getBusinessLicensePhoto());
        putIfNotBlank(params, "address", request.getAddress());
        putIfNotBlank(params, "biz_license_scope", request.getBizLicenseScope());
        putIfNotBlank(params, "business_province", request.getBusinessProvince());
        putIfNotBlank(params, "business_city", request.getBusinessCity());
        putIfNotBlank(params, "business_area", request.getBusinessArea());
        putIfNotBlank(params, "operator_info_legal", request.getOperatorInfoLegal());
        putIfNotBlank(params, "operator_name", request.getOperatorName());
        putEncrypted(params, "operator_id", request.getOperatorId());
        putIfNotBlank(params, "operator_id_type", request.getOperatorIdType());
        putIfNotBlank(params, "operator_id_start_date", request.getOperatorIdStartDate());
        putIfNotBlank(params, "operator_id_end_date", request.getOperatorIdEndDate());
        putIfNotBlank(params, "operator_id_front", request.getOperatorIdFront());
        putIfNotBlank(params, "operator_id_back", request.getOperatorIdBack());
        putIfNotBlank(params, "bank_type", request.getBankType());
        putIfNotBlank(params, "bank_code", request.getBankCode());
        putIfNotBlank(params, "open_agreement", request.getOpenAgreement());
        putEncrypted(params, "bank_card_no", request.getBankCardNo());
        putIfNotBlank(params, "bank_card_name", request.getBankCardName());
        putIfNotBlank(params, "bank_branch", request.getBankBranch());
        putIfNotBlank(params, "bank_province", request.getBankProvince());
        putIfNotBlank(params, "bank_city", request.getBankCity());
        putIfNotBlank(params, "bank_area", request.getBankArea());
        putIfNotBlank(params, "bank_reserve_mobile", request.getBankReserveMobile());
        putIfNotBlank(params, "legel_open_will", request.getLegelOpenWill());
        putIfNotBlank(params, "special_qualification", request.getSpecialQualification());
        putIfNotBlank(params, "remark", request.getRemark());
        putIfNotBlank(params, "source", request.getSource());
        putIfNotBlank(params, "back_url", request.getBackUrl());
        return execute("open.pay.account.page.url", params);
    }

    /**
     * 获取分账方开户页面 URL。
     */
    public JSONObject openSplitAccountPageUrl(OpenSplitAccountRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("register_name", request.getRegisterName());
        params.put("mobile", request.getMobile());
        params.put("enterprise_type", request.getEnterpriseType());
        putIfNotBlank(params, "name", request.getName());
        putEncrypted(params, "id_no", request.getIdNo());
        putIfNotBlank(params, "id_type", request.getIdType());
        putIfNotBlank(params, "id_front", request.getIdFront());
        putIfNotBlank(params, "id_back", request.getIdBack());
        putIfNotBlank(params, "business_license_name", request.getBusinessLicenseName());
        putEncrypted(params, "business_license", request.getBusinessLicense());
        putIfNotBlank(params, "business_license_photo", request.getBusinessLicensePhoto());
        putIfNotBlank(params, "bank_type", request.getBankType());
        putIfNotBlank(params, "bank_code", request.getBankCode());
        putEncrypted(params, "bank_card_no", request.getBankCardNo());
        putIfNotBlank(params, "bank_card_name", request.getBankCardName());
        putIfNotBlank(params, "bank_branch", request.getBankBranch());
        putIfNotBlank(params, "bank_province", request.getBankProvince());
        putIfNotBlank(params, "bank_city", request.getBankCity());
        putIfNotBlank(params, "bank_area", request.getBankArea());
        putIfNotBlank(params, "open_agreement", request.getOpenAgreement());
        putIfNotBlank(params, "remark", request.getRemark());
        putIfNotBlank(params, "source", request.getSource());
        putIfNotBlank(params, "back_url", request.getBackUrl());
        return execute("open.split.account.page.url", params);
    }

    /**
     * 商终绑定。
     */
    public JSONObject bindMerchant(MerchantBindRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        params.put("channel_merchant_no", request.getChannelMerchantNo());
        params.put("channel_term_no", request.getChannelTermNo());
        params.put("device_type", request.getDeviceType());
        params.put("term_type", request.getTermType());
        putIfNotBlank(params, "remark", request.getRemark());
        return execute("trans.merchant.bind", params);
    }

    /**
     * 商终解绑。
     */
    public JSONObject unbindMerchant(MerchantUnbindRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        params.put("merchant_no", request.getMerchantNo());
        putIfNotBlank(params, "remark", request.getRemark());
        return execute("trans.merchant.unbind", params);
    }

    /**
     * 绑定银行卡。
     */
    public JSONObject bindBankCard(BankCardBindRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        params.put("bank_type", request.getBankType());
        params.put("bank_code", request.getBankCode());
        putEncrypted(params, "bank_card_no", request.getBankCardNo());
        putIfNotBlank(params, "bank_card_name", request.getBankCardName());
        params.put("bank_branch", request.getBankBranch());
        params.put("bank_province", request.getBankProvince());
        params.put("bank_city", request.getBankCity());
        params.put("bank_area", request.getBankArea());
        putIfNotBlank(params, "bank_reserve_mobile", request.getBankReserveMobile());
        params.put("open_agreement", request.getOpenAgreement());
        putIfNotBlank(params, "remark", request.getRemark());
        return execute("account.bank.card.bind", params);
    }

    /**
     * 解绑银行卡。
     */
    public JSONObject unbindBankCard(BankCardUnbindRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        params.put("bank_account_no", request.getBankAccountNo());
        putIfNotBlank(params, "remark", request.getRemark());
        return execute("account.bank.card.unbind", params);
    }

    /**
     * 商终列表查询。
     */
    public JSONObject queryMerchant(MerchantQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        putIfNotBlank(params, "account_no", request.getAccountNo());
        params.put("page", request.getPage());
        params.put("page_size", request.getPageSize());
        return execute("trans.merchant.query", params);
    }

    /**
     * 余额分账。
     */
    public JSONObject splitFund(FundSplitRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("account_no", request.getAccountNo());
        params.put("split_type", request.getSplitType());
        params.put("split_amount", request.getSplitAmount());
        JSONArray rules = new JSONArray();
        if (request.getSplitList() != null) {
            for (FundSplitRequest.SplitRule rule : request.getSplitList()) {
                JSONObject obj = new JSONObject(true);
                obj.put("account_no", rule.getAccountNo());
                putIfNotBlank(obj, "bank_account_no", rule.getBankAccountNo());
                obj.put("amount", rule.getAmount());
                putIfNotBlank(obj, "remark", rule.getRemark());
                rules.add(obj);
            }
        }
        params.put("split_list", rules);
        params.put("back_url", request.getBackUrl());
        return execute("trans.trade.fund.split", params);
    }

    /**
     * 分账结果查询。
     */
    public JSONObject queryFundSplit(FundSplitQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        putIfNotBlank(params, "split_seq_no", request.getSplitSeqNo());
        putIfNotBlank(params, "out_request_no", request.getOutRequestNo());
        return execute("trans.trade.fund.split.query", params);
    }

    /**
     * 账户提现。
     */
    public JSONObject withdraw(WithdrawRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("account_no", request.getAccountNo());
        params.put("bank_account_no", request.getBankAccountNo());
        params.put("withdraw_amount", request.getWithdrawAmount());
        params.put("withdraw_type", request.getWithdrawType());
        putIfNotBlank(params, "withdraw_postscript", request.getWithdrawPostscript());
        params.put("back_url", request.getBackUrl());
        return execute("account.balance.withdraw", params);
    }

    /**
     * 提现查询。
     */
    public JSONObject queryWithdraw(WithdrawQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        putIfNotBlank(params, "withdraw_seq_no", request.getWithdrawSeqNo());
        putIfNotBlank(params, "out_request_no", request.getOutRequestNo());
        return execute("account.balance.withdraw.query", params);
    }

    /**
     * 提现短信发送。
     */
    public JSONObject sendWithdrawSms(WithdrawSmsSendRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        putIfNotBlank(params, "withdraw_seq_no", request.getWithdrawSeqNo());
        putIfNotBlank(params, "out_request_no", request.getOutRequestNo());
        return execute("account.balance.withdraw.sms.send", params);
    }

    /**
     * 提现确认。
     */
    public JSONObject confirmWithdraw(WithdrawConfirmRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        putIfNotBlank(params, "withdraw_seq_no", request.getWithdrawSeqNo());
        putIfNotBlank(params, "out_request_no", request.getOutRequestNo());
        params.put("sms_code", request.getSmsCode());
        return execute("account.balance.withdraw.confirm", params);
    }

    /**
     * 账户余额查询。
     */
    public JSONObject queryBalance(BalanceQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        return execute("account.balance.query", params);
    }

    /**
     * 账户流水查询。
     */
    public JSONObject queryAccountFlow(AccountFlowQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("account_no", request.getAccountNo());
        putIfNotBlank(params, "account_code", request.getAccountCode());
        params.put("start_date", request.getStartDate());
        params.put("end_date", request.getEndDate());
        params.put("page", request.getPage());
        params.put("page_size", request.getPageSize());
        return execute("account.flow.query", params);
    }

    /**
     * OCR 识别。
     */
    public JSONObject recognizeOcr(OcrRecognizeRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("out_request_no", request.getOutRequestNo());
        params.put("file_id", request.getFileId());
        params.put("type", request.getType());
        params.put("source", request.getSource());
        return execute("ocr.recognize", params);
    }

    /**
     * OCR 识别结果查询。
     */
    public JSONObject queryOcrRecognize(OcrRecognizeQueryRequest request) throws Exception {
        JSONObject params = new JSONObject(true);
        params.put("seq_no", request.getSeqNo());
        return execute("ocr.recognize.query", params);
    }

    /**
     * 生成下载类接口使用的参数（部分接口需要额外的 header，这里预留）。
     */
    public Map<String, String> buildHeaders() {
        return new HashMap<>();
    }

    private void putIfNotBlank(JSONObject params, String key, String value) {
        if (StringUtils.isNotBlank(value)) {
            params.put(key, value);
        }
    }

    private void putEncrypted(JSONObject params, String key, String value) throws Exception {
        if (StringUtils.isNotBlank(value)) {
            params.put(key, RSAUtil.encrypt(cloudPublicKey, value));
        }
    }

    private void appendSimplePersons(JSONObject params, String key, List<OpenBankAccountRequest.SimplePerson> people) throws Exception {
        if (people == null || people.isEmpty()) {
            return;
        }
        JSONArray array = new JSONArray();
        for (OpenBankAccountRequest.SimplePerson person : people) {
            JSONObject obj = new JSONObject(true);
            putIfNotBlank(obj, "name", person.getName());
            putIfNotBlank(obj, "id_type", person.getIdType());
            putEncrypted(obj, "id_no", person.getIdNo());
            putIfNotBlank(obj, "id_start_date", person.getIdStartDate());
            putIfNotBlank(obj, "id_end_date", person.getIdEndDate());
            putIfNotBlank(obj, "id_front", person.getIdFront());
            putIfNotBlank(obj, "id_back", person.getIdBack());
            array.add(obj);
        }
        params.put(key, array);
    }

    private void appendBeneficiaries(JSONObject params, String key, List<OpenBankAccountRequest.BeneficiaryInfo> people) throws Exception {
        if (people == null || people.isEmpty()) {
            return;
        }
        JSONArray array = new JSONArray();
        for (OpenBankAccountRequest.BeneficiaryInfo person : people) {
            JSONObject obj = new JSONObject(true);
            putIfNotBlank(obj, "name", person.getName());
            putIfNotBlank(obj, "mobile", person.getMobile());
            putIfNotBlank(obj, "id_type", person.getIdType());
            putEncrypted(obj, "id_no", person.getIdNo());
            putIfNotBlank(obj, "id_start_date", person.getIdStartDate());
            putIfNotBlank(obj, "id_end_date", person.getIdEndDate());
            putIfNotBlank(obj, "id_front", person.getIdFront());
            putIfNotBlank(obj, "id_back", person.getIdBack());
            putIfNotBlank(obj, "address", person.getAddress());
            putIfNotBlank(obj, "income_type", person.getIncomeType());
            array.add(obj);
        }
        params.put(key, array);
    }
}
