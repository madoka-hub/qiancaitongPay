package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 支付账户开户请求参数实体，字段对应接口文档 6.2。
 */
@Data
@Builder
public class OpenPayAccountRequest {
    /** 外部请求号，需保持唯一。 */
    private String outRequestNo;
    /** 注册企业名称。 */
    private String registerName;
    /** 企业类型：09 企业，19 个体工商户。 */
    private String enterpriseType;
    /** 法人手机号。 */
    private String legalMobile;
    /** 经营类目编码。 */
    private String businessScope;
    /** 经营内容编码。 */
    private String industryType;
    /** 注册资本，数字字符串。 */
    private String registeredCapital;
    /** 法人姓名。 */
    private String legalName;
    /** 法人邮箱。 */
    private String legalEmail;
    /** 法人证件号码（需平台公钥加密）。 */
    private String legalId;
    /** 法人证件类型，例：1 身份证。 */
    private String legalIdType;
    /** 法人证件有效期开始 yyyy-MM-dd。 */
    private String legalIdStartDate;
    /** 法人证件有效期结束 yyyy-MM-dd，长期用 9999-12-31。 */
    private String legalIdEndDate;
    /** 法人证件正面文件标识。 */
    private String legalIdFront;
    /** 法人证件反面文件标识。 */
    private String legalIdBack;
    /** 营业执照名称。 */
    private String businessLicenseName;
    /** 营业执照统一社会信用代码（需平台公钥加密）。 */
    private String businessLicense;
    /** 营业执照有效期开始 yyyy-MM-dd。 */
    private String businessLicenseStartDate;
    /** 营业执照有效期结束 yyyy-MM-dd，长期用 9999-12-31。 */
    private String businessLicenseEndDate;
    /** 营业执照照片文件标识。 */
    private String businessLicensePhoto;
    /** 详细地址。 */
    private String address;
    /** 营业执照经营范围文本。 */
    private String bizLicenseScope;
    /** 经营所在省编码。 */
    private String businessProvince;
    /** 经营所在市编码。 */
    private String businessCity;
    /** 经营所在区编码。 */
    private String businessArea;
    /** 是否同法人信息 TRUE/FALSE。 */
    private String operatorInfoLegal;
    /** 联系人姓名。 */
    private String operatorName;
    /** 联系人证件号（需平台公钥加密）。 */
    private String operatorId;
    /** 联系人证件类型。 */
    private String operatorIdType;
    /** 联系人证件有效期开始 yyyy-MM-dd。 */
    private String operatorIdStartDate;
    /** 联系人证件有效期结束 yyyy-MM-dd，长期用 9999-12-31。 */
    private String operatorIdEndDate;
    /** 联系人证件正面文件标识。 */
    private String operatorIdFront;
    /** 联系人证件反面文件标识。 */
    private String operatorIdBack;
    /** 银行账户类型 1 对公 2 对私。 */
    private String bankType;
    /** 银行编码。 */
    private String bankCode;
    /** 开户许可证文件标识。 */
    private String openAgreement;
    /** 银行账号（需平台公钥加密）。 */
    private String bankCardNo;
    /** 银行账户名称，默认使用执照或法人名称。 */
    private String bankCardName;
    /** 银行开户行。 */
    private String bankBranch;
    /** 银行所在省。 */
    private String bankProvince;
    /** 银行所在市。 */
    private String bankCity;
    /** 银行所在区。 */
    private String bankArea;
    /** 银行预留手机号，默认法人手机号。 */
    private String bankReserveMobile;
    /** 法人开户意愿文件标识。 */
    private String legelOpenWill;
    /** 特殊资质文件标识。 */
    private String specialQualification;
    /** 备注信息。 */
    private String remark;
    /** 来源 xc:小冲。 */
    private String source;
    /** 异步通知地址。 */
    private String backUrl;
}
