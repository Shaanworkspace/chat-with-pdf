package com.shaanlab.chatpdf.dto;

public record UploadResponse(String documentId,
                             String fileName,
                             int chunks,
                             String status
) {
}
