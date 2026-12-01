package com.vdobrev.renewflow.document;

import org.springframework.stereotype.Service;

@Service
public class ContractDocumentService {

    private final ContractPdfRenderer renderer;
    private final DocumentStorage storage;

    ContractDocumentService(ContractPdfRenderer renderer, DocumentStorage storage) {
        this.renderer = renderer;
        this.storage = storage;
    }

    public String generate(ContractDocument document) {
        return storage.store(document.contractNumber(), document.issueDate(), renderer.render(document));
    }

    public byte[] read(String relativePath) {
        return storage.read(relativePath);
    }
}
