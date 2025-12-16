package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 账户余额查询请求参数，对应接口文档 7.7。
 */
@Data
@Builder
public class BalanceQueryRequest {
    private String accountNo;
}
