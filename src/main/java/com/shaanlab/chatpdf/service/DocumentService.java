package com.shaanlab.chatpdf.service;

import com.shaanlab.chatpdf.dto.UploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentService {
	private final PDFService pdfService;
	private final IndexService indexService;

	public String uploadChunkStore(Long userId, MultipartFile file) throws NoSuchAlgorithmException, IOException {
		byte[] pdfInBytes = file.getBytes();
		List<Document> documents = pdfService.bytePDFToDocument(pdfInBytes);
		String documentId = contentId(pdfInBytes);
		List<Document> chunkDocument = pdfService.chunk(documentId,documents);
		indexService.index(userId, chunkDocument);
		return documentId;
	}

	private String contentId(byte[] pdf) throws NoSuchAlgorithmException {
		MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
		byte[] hash = messageDigest.digest(pdf);
		return HexFormat.of().formatHex(hash);
	}
}
