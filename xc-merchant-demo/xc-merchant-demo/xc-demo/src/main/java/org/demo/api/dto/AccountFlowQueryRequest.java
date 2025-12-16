package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 账户流水查询请求参数，对应接口文档 7.8。
 */
@Data
@Builder
public class AccountFlowQueryRequest {
    private String accountNo;
    private String accountCode;
    private String startDate;
    private String endDate;
    private String page;
    private String pageSize;
}
