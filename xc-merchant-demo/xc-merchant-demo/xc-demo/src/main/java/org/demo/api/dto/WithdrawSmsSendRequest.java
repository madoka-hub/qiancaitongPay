package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 提现短信发送请求参数，对应接口文档 7.5。
 */
@Data
@Builder
public class WithdrawSmsSendRequest {
    private String withdrawSeqNo;
    private String outRequestNo;
}
