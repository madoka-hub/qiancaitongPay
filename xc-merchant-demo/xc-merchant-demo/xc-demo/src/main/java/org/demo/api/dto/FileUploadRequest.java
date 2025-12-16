package org.demo.api.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 通用文件上传请求体。
 */
@Data
@Builder
public class FileUploadRequest {
    /**
     * 文件名称（不含后缀）。
     */
    private String fileName;
    /**
     * 文件类型/后缀。
     */
    private String fileType;
    /**
     * 文件内容字节数组，调用方自行读取文件。
     */
    private byte[] fileBytes;
}

