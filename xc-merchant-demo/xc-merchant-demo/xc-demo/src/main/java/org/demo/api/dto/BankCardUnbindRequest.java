package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 解绑银行卡请求参数，对应接口文档 6.7。
 */
@Data
@Builder
public class BankCardUnbindRequest {
    private String accountNo;
    private String bankAccountNo;
    private String remark;
}
