package com.shaanlab.chatpdf.dto;

public record UploadResponse(String documentId,
                             int chunks,
                             String status
) {
}
