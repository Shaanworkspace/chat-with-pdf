package com.shaanlab.chatpdf.Controller;

import com.shaanlab.chatpdf.Service.PDFService;
import com.shaanlab.chatpdf.dto.ChunkText;
import com.shaanlab.chatpdf.dto.PageText;
import com.shaanlab.chatpdf.dto.UploadResponse;
import com.shaanlab.chatpdf.pdf.IndexService;
import org.springframework.ai.document.Document;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
	private final PDFService pdfService;
	private final IndexService indexService;
	public DocumentController(PDFService pdfService, IndexService indexService) {
		this.pdfService = pdfService;
		this.indexService = indexService;
	}

	@PostMapping
	public UploadResponse upload(@AuthenticationPrincipal Long userId, @RequestParam("file") MultipartFile file) throws IOException, NoSuchAlgorithmException {
		//1. client can upload doc except pdf (handle)
		if(!"application/pdf".equals(file.getContentType())){
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Please upload PDF file"
			);
		}


		byte[] pdfInBytes = file.getBytes();
		List<Document> documents = pdfService.bytePDFToDocument(pdfInBytes);
		String documentId = contentId(pdfInBytes);
		List<Document> chunkDocument = pdfService.chunk(documentId,documents);
		indexService.index(userId, chunkDocument);
		return new UploadResponse(documentId, file.getOriginalFilename(),chunkDocument.size(),"INDEXED" );
	}

	private String contentId(byte[] pdf) throws NoSuchAlgorithmException {
		MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
		byte[] hash = messageDigest.digest(pdf);
		return HexFormat.of().formatHex(hash);
	}


}
