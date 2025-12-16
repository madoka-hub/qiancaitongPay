package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * OCR 识别请求参数，对应接口文档 9.1。
 */
@Data
@Builder
public class OcrRecognizeRequest {
    private String outRequestNo;
    private String fileId;
    private String type;
    private String source;
}
