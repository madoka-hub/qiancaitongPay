package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 商终查询请求参数，对应接口文档 6.8。
 */
@Data
@Builder
public class MerchantQueryRequest {
    private String accountNo;
    private String page;
    private String pageSize;
}
