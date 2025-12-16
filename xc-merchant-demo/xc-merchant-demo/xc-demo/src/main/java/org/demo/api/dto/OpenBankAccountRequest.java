package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 银行账户开户页面请求参数，对应接口文档 6.1。
 */
@Data
@Builder
public class OpenBankAccountRequest {
    /** 外部标识，需全局唯一。 */
    private String outRequestNo;
    /** 注册名称。 */
    private String registerName;
    /** 法人手机号。 */
    private String legalMobile;
    /** 企业主体类别：09 企业、19 个体工商户。 */
    private String enterpriseType;
    /** 经营类目编码。 */
    private String businessScope;
    /** 经营内容编码。 */
    private String industryType;
    /** 注册资本。 */
    private String registeredCapital;
    /** 法人姓名。 */
    private String legalName;
    /** 法人证件号（需平台公钥加密）。 */
    private String legalId;
    /** 法人证件类型。 */
    private String legalIdType;
    /** 法人证件有效期开始 yyyy-MM-dd。 */
    private String legalIdStartDate;
    /** 法人证件有效期结束 yyyy-MM-dd 或 9999-12-31。 */
    private String legalIdEndDate;
    /** 法人证件正面文件标识。 */
    private String legalIdFront;
    /** 法人证件反面文件标识。 */
    private String legalIdBack;
    /** 特殊资质文件标识。 */
    private String specialQualification;
    /** 营业执照名称。 */
    private String businessLicenseName;
    /** 营业执照统一社会信用代码（需平台公钥加密）。 */
    private String businessLicense;
    /** 营业执照有效期开始 yyyy-MM-dd。 */
    private String businessLicenseStartDate;
    /** 营业执照有效期结束 yyyy-MM-dd 或 9999-12-31。 */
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
    /** 联系人是否同法人 TRUE/FALSE。 */
    private String operatorInfoLegal;
    /** 联系人姓名。 */
    private String operatorName;
    /** 联系人证件号（需平台公钥加密）。 */
    private String operatorId;
    /** 联系人证件类型。 */
    private String operatorIdType;
    /** 联系人证件有效期开始 yyyy-MM-dd。 */
    private String operatorIdStartDate;
    /** 联系人证件有效期结束 yyyy-MM-dd 或 9999-12-31。 */
    private String operatorIdEndDate;
    /** 联系人证件正面文件标识。 */
    private String operatorIdFront;
    /** 联系人证件反面文件标识。 */
    private String operatorIdBack;
    /** 联系人手机号。 */
    private String operatorMobile;
    /** 银行账户类型 1 对公 2 对私。 */
    private String bankType;
    /** 银行编码。 */
    private String bankCode;
    /** 开户许可证文件标识。 */
    private String openAgreement;
    /** 银行账号（需平台公钥加密）。 */
    private String bankCardNo;
    /** 银行账户名称。 */
    private String bankCardName;
    /** 银行开户行。 */
    private String bankBranch;
    /** 银行所在省。 */
    private String bankProvince;
    /** 银行所在市。 */
    private String bankCity;
    /** 银行所在区。 */
    private String bankArea;
    /** 银行预留手机号。 */
    private String bankReserveMobile;
    /** 企业股东信息列表。 */
    private List<SimplePerson> enterpriseStockholderInfos;
    /** 企业受益人信息列表。 */
    private List<BeneficiaryInfo> enterpriseBeneficiaryInfos;
    /** 备注。 */
    private String remark;
    /** 来源。 */
    private String source;
    /** 回调地址。 */
    private String backUrl;

    /**
     * 简单人员证件信息。
     */
    @Data
    @Builder
    public static class SimplePerson {
        private String name;
        private String idType;
        private String idNo;
        private String idStartDate;
        private String idEndDate;
        private String idFront;
        private String idBack;
    }

    /**
     * 受益人信息。
     */
    @Data
    @Builder
    public static class BeneficiaryInfo {
        private String name;
        private String mobile;
        private String idType;
        private String idNo;
        private String idStartDate;
        private String idEndDate;
        private String idFront;
        private String idBack;
        private String address;
        private String incomeType;
    }
}
