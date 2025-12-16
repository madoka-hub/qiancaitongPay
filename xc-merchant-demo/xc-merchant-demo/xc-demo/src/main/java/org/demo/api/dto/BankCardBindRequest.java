package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 绑定银行卡请求参数，对应接口文档 6.6。
 */
@Data
@Builder
public class BankCardBindRequest {
    private String accountNo;
    private String bankType;
    private String bankCode;
    private String bankCardNo;
    private String bankCardName;
    private String bankBranch;
    private String bankProvince;
    private String bankCity;
    private String bankArea;
    private String bankReserveMobile;
    private String openAgreement;
    private String remark;
}
