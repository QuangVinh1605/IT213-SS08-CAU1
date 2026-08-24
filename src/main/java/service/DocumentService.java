package service;


import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentService {

    private final TextSplitter tokenTextSplitter;

    public DocumentService(TextSplitter tokenTextSplitter) {
        this.tokenTextSplitter = tokenTextSplitter;
    }

    public List<Document> process(Resource resource) {

        TikaDocumentReader reader =
                new TikaDocumentReader(resource);

        List<Document> documents = reader.get();

        return tokenTextSplitter.apply(documents);
    }
}