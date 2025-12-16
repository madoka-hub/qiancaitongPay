package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 余额分账请求参数，对应接口文档 7.1。
 */
@Data
@Builder
public class FundSplitRequest {
    private String outRequestNo;
    private String accountNo;
    private String splitType;
    private String splitAmount;
    private List<SplitRule> splitList;
    private String backUrl;

    @Data
    @Builder
    public static class SplitRule {
        private String accountNo;
        private String bankAccountNo;
        private String amount;
        private String remark;
    }
}
