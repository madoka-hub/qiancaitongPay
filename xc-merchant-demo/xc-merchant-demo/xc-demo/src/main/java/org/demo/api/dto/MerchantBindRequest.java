package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 商终绑定请求参数，对应接口文档 6.4。
 */
@Data
@Builder
public class MerchantBindRequest {
    private String accountNo;
    private String channelMerchantNo;
    private String channelTermNo;
    private String deviceType;
    private String termType;
    private String remark;
}
