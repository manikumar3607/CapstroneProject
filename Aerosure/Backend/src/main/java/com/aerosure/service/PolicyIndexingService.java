package com.aerosure.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class PolicyIndexingService {

    @Autowired
    private VectorStore vectorStore;

    public void indexPolicy(String filePath, Long claimId) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }

        try (PDDocument pdDocument = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(pdDocument);

            // Create a metadata-enriched document
            Document document = new Document(text, Map.of("claimId", String.valueOf(claimId)));
            
            // Split text into chunks (RAG works best with smaller snippets)
            TokenTextSplitter splitter = new TokenTextSplitter();
            List<Document> chunks = splitter.apply(List.of(document));

            // Embed and store the chunks
            vectorStore.add(chunks);
            System.out.println("AI: Policy document indexed for Claim ID #" + claimId);
        }
    }
}
