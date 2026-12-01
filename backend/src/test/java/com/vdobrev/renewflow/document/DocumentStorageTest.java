package com.vdobrev.renewflow.document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.vdobrev.renewflow.common.RenewflowProperties;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DocumentStorageTest {

    @TempDir
    private Path root;

    @Test
    void storesDocumentUnderYearAndMonthAndReadsItBack() {
        var storage = storage();

        var path = storage.store("RF-20260615-00042", LocalDate.of(2026, 6, 15), new byte[] {1, 2, 3});

        assertThat(path).isEqualTo("2026/06/RF-20260615-00042.pdf");
        assertThat(root.resolve(path)).exists();
        assertThat(storage.read(path)).containsExactly(1, 2, 3);
    }

    @Test
    void replacesThePreviousFileWhenTheDocumentIsRegenerated() throws Exception {
        var storage = storage();
        storage.store("RF-20260615-00042", LocalDate.of(2026, 6, 15), new byte[] {1});

        var path = storage.store("RF-20260615-00042", LocalDate.of(2026, 6, 15), new byte[] {9, 9});

        assertThat(Files.readAllBytes(root.resolve(path))).containsExactly(9, 9);
        try (var files = Files.list(root.resolve("2026/06"))) {
            assertThat(files).hasSize(1);
        }
    }

    @Test
    void refusesPathsOutsideTheStorageDirectory() {
        var storage = storage();

        assertThatIllegalArgumentException().isThrownBy(() -> storage.read("../../etc/passwd"));
    }

    private DocumentStorage storage() {
        return new DocumentStorage(new RenewflowProperties(
                new RenewflowProperties.Jwt("unit-test-jwt-secret-0123456789abcdef", "renewflow",
                        Duration.ofMinutes(15), Duration.ofDays(7)),
                new RenewflowProperties.Eligibility(60, 90),
                new RenewflowProperties.Documents(root)));
    }
}
