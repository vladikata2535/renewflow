package com.vdobrev.renewflow.document;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

class ContractPdfRendererTest {

    private final ContractPdfRenderer renderer = new ContractPdfRenderer();

    @Test
    void rendersSinglePageA4ContractWithCustomerPlanAndPrices() throws IOException {
        var pdf = renderer.render(document());

        try (var reader = new PdfReader(pdf)) {
            var text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertThat(reader.getNumberOfPages()).isEqualTo(1);
            assertThat(reader.getPageSize(1).getWidth()).isEqualTo(595f);
            assertThat(text).contains(
                    "NovaTel", "RF-20260615-00042", "Ivan Petrov", "NT-100201", "Nova L Loyalty 24",
                    "50 GB", "19.99 EUR", "15%", "16.99 EUR", "01.08.2026 - 31.07.2028", "Mira Dimova");
        }
    }

    private static ContractDocument document() {
        return new ContractDocument(
                "RF-20260615-00042",
                LocalDate.of(2026, 6, 15),
                new ContractDocument.Party("Ivan Petrov", "NT-100201", "+359881048271", "ivan.petrov@example.com",
                        "CONSUMER"),
                new ContractDocument.Terms("Nova L", "Nova L Loyalty 24", 50, 3000, 24, new BigDecimal("19.99"), 15,
                        new BigDecimal("16.99"), LocalDate.of(2026, 8, 1), LocalDate.of(2028, 7, 31)),
                "Mira Dimova");
    }
}
