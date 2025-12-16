package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 提现查询请求参数，对应接口文档 7.4。
 */
@Data
@Builder
public class WithdrawQueryRequest {
    private String withdrawSeqNo;
    private String outRequestNo;
}
