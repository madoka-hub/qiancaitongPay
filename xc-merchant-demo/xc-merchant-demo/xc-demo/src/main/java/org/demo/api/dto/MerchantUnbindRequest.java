package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 商终解绑请求参数，对应接口文档 6.5。
 */
@Data
@Builder
public class MerchantUnbindRequest {
    private String accountNo;
    private String merchantNo;
    private String remark;
}
