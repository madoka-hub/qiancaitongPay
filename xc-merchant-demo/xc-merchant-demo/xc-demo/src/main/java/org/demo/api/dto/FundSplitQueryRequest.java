package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 分账查询请求参数，对应接口文档 7.2。
 */
@Data
@Builder
public class FundSplitQueryRequest {
    private String splitSeqNo;
    private String outRequestNo;
}
