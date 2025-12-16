package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 提现确认请求参数，对应接口文档 7.6。
 */
@Data
@Builder
public class WithdrawConfirmRequest {
    private String withdrawSeqNo;
    private String outRequestNo;
    private String smsCode;
}
