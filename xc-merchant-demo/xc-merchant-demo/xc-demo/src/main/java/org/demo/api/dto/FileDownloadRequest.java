package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 文件下载请求参数。
 */
@Data
@Builder
public class FileDownloadRequest {
    /** 文件标识。 */
    private String fileNo;
}
