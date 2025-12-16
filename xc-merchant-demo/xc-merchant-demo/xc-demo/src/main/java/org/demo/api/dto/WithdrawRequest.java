package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 提现请求参数，对应接口文档 7.3。
 */
@Data
@Builder
public class WithdrawRequest {
    private String outRequestNo;
    private String accountNo;
    private String bankAccountNo;
    private String withdrawAmount;
    private String withdrawType;
    private String withdrawPostscript;
    private String backUrl;
}
