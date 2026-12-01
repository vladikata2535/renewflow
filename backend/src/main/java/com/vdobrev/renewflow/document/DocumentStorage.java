package com.vdobrev.renewflow.document;

import com.vdobrev.renewflow.common.RenewflowProperties;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
class DocumentStorage {

    private final Path root;

    DocumentStorage(RenewflowProperties properties) {
        this.root = properties.documents().storagePath().toAbsolutePath().normalize();
    }

    String store(String contractNumber, LocalDate issueDate, byte[] content) {
        var relative = Path.of(String.valueOf(issueDate.getYear()),
                "%02d".formatted(issueDate.getMonthValue()), contractNumber + ".pdf");
        var target = resolve(relative.toString());
        try {
            Files.createDirectories(target.getParent());
            var temporary = Files.createTempFile(target.getParent(), contractNumber, ".tmp");
            Files.write(temporary, content);
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store contract document " + contractNumber, e);
        }
        return relative.toString().replace('\\', '/');
    }

    byte[] read(String relativePath) {
        try {
            return Files.readAllBytes(resolve(relativePath));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read contract document " + relativePath, e);
        }
    }

    private Path resolve(String relativePath) {
        var resolved = root.resolve(relativePath).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("Document path escapes the storage directory");
        }
        return resolved;
    }
}
