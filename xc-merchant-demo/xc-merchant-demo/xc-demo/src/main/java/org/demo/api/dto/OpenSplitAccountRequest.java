package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 分账方开户页面请求参数，对应接口文档 6.3。
 */
@Data
@Builder
public class OpenSplitAccountRequest {
    /** 外部标识。 */
    private String outRequestNo;
    /** 注册名称。 */
    private String registerName;
    /** 联系手机号。 */
    private String mobile;
    /** 主体类别 09 企业 19 个体工商户 2 个人。 */
    private String enterpriseType;
    /** 姓名。 */
    private String name;
    /** 证件号（需平台公钥加密）。 */
    private String idNo;
    /** 证件类型。 */
    private String idType;
    /** 证件正面文件标识。 */
    private String idFront;
    /** 证件反面文件标识。 */
    private String idBack;
    /** 营业执照名称。 */
    private String businessLicenseName;
    /** 统一社会信用代码（需平台公钥加密）。 */
    private String businessLicense;
    /** 营业执照照片文件标识。 */
    private String businessLicensePhoto;
    /** 银行账户类型 1 对公 2 对私。 */
    private String bankType;
    /** 银行编码。 */
    private String bankCode;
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
    /** 开户许可证文件标识。 */
    private String openAgreement;
    /** 备注。 */
    private String remark;
    /** 来源。 */
    private String source;
    /** 回调地址。 */
    private String backUrl;
}
