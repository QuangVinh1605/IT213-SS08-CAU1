package service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentIngestionService {

    private static final Logger log =
            LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;

    public DocumentIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;

        this.textSplitter = TokenTextSplitter.builder()
                .withChunkSize(600)
                .withMinChunkSizeChars(120)
                .withMaxNumChunks(10000)
                .build();
    }

    @Transactional
    public void ingest(Resource resource, String category) {

        if (resource == null || !resource.exists() || !resource.isReadable()) {
            log.error("Document does not exist or cannot be read: {}", resource);
            throw new IllegalArgumentException(
                    "Document does not exist or cannot be read"
            );
        }

        try {
            TikaDocumentReader reader =
                    new TikaDocumentReader(resource);

            List<Document> documents = reader.get();

            String filename = resource.getFilename();

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("category", category);
            metadata.put("source_file", filename);

            documents.forEach(document ->
                    document.getMetadata().putAll(metadata)
            );

            List<Document> chunks =
                    textSplitter.apply(documents);

            vectorStore.add(chunks);

            log.info(
                    "Document ingestion completed successfully. " +
                            "file={}, category={}, documents={}, chunks={}",
                    filename,
                    category,
                    documents.size(),
                    chunks.size()
            );

        } catch (Exception e) {
            log.error(
                    "Failed to ingest document: {}",
                    resource.getFilename(),
                    e
            );

            throw new RuntimeException(
                    "Document ingestion failed",
                    e
            );
        }
    }
}