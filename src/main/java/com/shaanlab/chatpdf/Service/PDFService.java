package com.shaanlab.chatpdf.Service;

import com.shaanlab.chatpdf.dto.ChunkText;
import com.shaanlab.chatpdf.dto.PageText;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import org.springframework.ai.document.Document;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class PDFService {
	private final TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
			.withChunkSize(100)
			.withChunkOverlap(20)
			.withMinChunkSizeChars(200)
			.build();

	public List<Document> bytePDFToDocument(byte[] pdfInBytes){
		ByteArrayResource resource = new ByteArrayResource(pdfInBytes);
		PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(resource);
		List<Document> documents = pagePdfDocumentReader.get();
		return documents;
	}

	public List<PageText> docsToPageText(List<Document> docs){
		List<PageText> pageTexts = new ArrayList<>();
		for(Document d : docs){
			int page = (Integer) d.getMetadata().get("page_number");
			String text = d.getText();

			PageText p = new PageText(page,text);
			pageTexts.add(p);
		}
		return pageTexts;
	}

	public List<Document> chunk(String documentId, List<Document> pages){
		List<Document> chunks = new ArrayList<>();

		for(Document doc : pages){
			int pageNumber = (Integer) doc.getMetadata().get("page_number");
			List<Document> pageChunks = tokenTextSplitter.split(doc);
			for(int chunkIdx = 0;chunkIdx<pageChunks.size();chunkIdx++){
				Document currDoc = pageChunks.get(chunkIdx);
				String doctText = currDoc.getText();
				String chunkId = documentId
						+"-p"+pageNumber
						+"-c"+chunkIdx;
				Document document = Document.builder()
						.id(chunkId)
						.text(doctText)
						.metadata("page",pageNumber)
						.metadata("chunkIndex",chunkIdx)
						.metadata("documentId",documentId)
						.build();

				chunks.add(document);
			}
		}

		return chunks;
	}


	public List<ChunkText> chunkDocToChunkText(List<Document> chunks){
		List<ChunkText> chunkText = new ArrayList<>();
		for(Document d : chunks){
			int page = (Integer) d.getMetadata().get("page");
			int chunkIndex = (Integer) d.getMetadata().get("chunkIndex");
			String text = d.getText();

			ChunkText p = new ChunkText(page,chunkIndex,text);
			chunkText.add(p);
		}
		return chunkText;
	}




}








