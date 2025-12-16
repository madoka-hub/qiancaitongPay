package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * OCR 识别查询请求参数，对应接口文档 9.2。
 */
@Data
@Builder
public class OcrRecognizeQueryRequest {
    private String seqNo;
}
