
package com.oracle.ai.adf.rag.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Configuration
public class RagConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(RagConfiguration.class);

    @Value("${langchain4j.easy-rag.path-to-documents}")
    private String documentsPath;

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore,
                                             EmbeddingModel embeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3)
                .minScore(0.6)
                .build();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ingestDocuments(ApplicationReadyEvent event) {
        // Get beans from context after all beans are fully initialized
        EmbeddingModel embeddingModel = event.getApplicationContext().getBean(EmbeddingModel.class);
        EmbeddingStore<TextSegment> embeddingStore = event.getApplicationContext().getBean(EmbeddingStore.class);

        logger.info("Starting document ingestion from: {}", documentsPath);

        Path documentPath = Paths.get(documentsPath);
        File directory = documentPath.toFile();

        if (!directory.exists() || !directory.isDirectory()) {
            logger.error("Document path does not exist or is not a directory: {}", documentsPath);
            return;
        }

        try {
            // Load documents
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(
                    documentPath,
                    new ApacheTikaDocumentParser()
            );

            logger.info("Loaded {} documents", documents.size());

            if (documents.isEmpty()) {
                logger.warn("No documents found in {}", documentsPath);
                return;
            }

            // Split documents into segments
            DocumentSplitter splitter = DocumentSplitters.recursive(300, 30);

            // Ingest into embedding store
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(splitter)
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            ingestor.ingest(documents);

            logger.info("Successfully ingested {} documents into the embedding store", documents.size());

        } catch (Exception e) {
            logger.error("Error during document ingestion", e);
        }
    }
}