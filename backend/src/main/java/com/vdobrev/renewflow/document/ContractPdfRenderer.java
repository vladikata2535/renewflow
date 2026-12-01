package com.vdobrev.renewflow.document;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.pdf.draw.LineSeparator;
import org.springframework.stereotype.Component;

@Component
class ContractPdfRenderer {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Color PRIMARY = new Color(0x1E, 0x4E, 0x8C);
    private static final Color MUTED = new Color(0x5F, 0x66, 0x6D);
    private static final Color RULE = new Color(0xD0, 0xD5, 0xDB);

    private static final Font BRAND = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, PRIMARY);
    private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
    private static final Font SECTION = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, PRIMARY);
    private static final Font LABEL = FontFactory.getFont(FontFactory.HELVETICA, 9, MUTED);
    private static final Font VALUE = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font VALUE_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private static final Font SMALL = FontFactory.getFont(FontFactory.HELVETICA, 8, MUTED);

    private static final List<String> GENERAL_TERMS = List.of(
            "The contract term starts on the start date above and lasts for the stated number of months.",
            "Monthly fees are invoiced in advance; the discount applies for the full contract term.",
            "Usage beyond the included data and minutes is charged according to the NovaTel price list.",
            "Early termination by the customer is subject to a fee equal to the remaining discount value.",
            "The customer may port the number to another operator at any time after the minimum term.");

    byte[] render(ContractDocument document) {
        var output = new ByteArrayOutputStream();
        var pdf = new Document(PageSize.A4, 48, 48, 48, 48);
        PdfWriter.getInstance(pdf, output);
        pdf.addTitle("NovaTel contract " + document.contractNumber());
        pdf.open();
        pdf.add(header(document));
        pdf.add(rule());
        pdf.add(section("Customer"));
        pdf.add(customer(document.customer()));
        pdf.add(section("Plan and offer"));
        pdf.add(terms(document.terms()));
        pdf.add(section("General terms"));
        pdf.add(generalTerms());
        pdf.add(signatures(document));
        pdf.add(footer());
        pdf.close();
        return output.toByteArray();
    }

    private static PdfPTable header(ContractDocument document) {
        var table = table(2, 1f, 1f);
        var brand = cell(new Phrase("NovaTel", BRAND));
        brand.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(brand);
        var details = new Paragraph();
        details.setLeading(16);
        details.setAlignment(Element.ALIGN_RIGHT);
        details.add(new Chunk("Mobile service contract\n", TITLE));
        details.add(new Chunk("No. " + document.contractNumber() + "\n", VALUE_BOLD));
        details.add(new Chunk("Issued on " + format(document.issueDate()), LABEL));
        var detailsCell = cell(details);
        detailsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(detailsCell);
        return table;
    }

    private static PdfPTable customer(ContractDocument.Party customer) {
        var table = table(4, 1f, 1.6f, 1f, 1.6f);
        addField(table, "Name", customer.fullName());
        addField(table, "Customer number", customer.customerNumber());
        addField(table, "Phone number", customer.phoneNumber());
        addField(table, "Email", customer.email());
        addField(table, "Segment", customer.segment());
        addField(table, "", "");
        return table;
    }

    private static PdfPTable terms(ContractDocument.Terms terms) {
        var table = table(4, 1f, 1.6f, 1f, 1.6f);
        addField(table, "Plan", terms.planName());
        addField(table, "Offer", terms.offerName());
        addField(table, "Included data", terms.dataGb() + " GB");
        addField(table, "Included minutes", String.valueOf(terms.minutes()));
        addField(table, "Duration", terms.durationMonths() + " months");
        addField(table, "Contract term", format(terms.startDate()) + " - " + format(terms.endDate()));
        addField(table, "Base monthly price", money(terms.monthlyPrice()));
        addField(table, "Discount", terms.discountPercent() + "%");
        var label = cell(new Phrase("Monthly price", LABEL));
        table.addCell(label);
        var value = cell(new Phrase(money(terms.effectiveMonthlyPrice()), VALUE_BOLD));
        table.addCell(value);
        table.addCell(cell(new Phrase("")));
        table.addCell(cell(new Phrase("")));
        return table;
    }

    private static Paragraph generalTerms() {
        var paragraph = new Paragraph();
        paragraph.setSpacingAfter(18);
        for (var index = 0; index < GENERAL_TERMS.size(); index++) {
            var term = new Paragraph((index + 1) + ". " + GENERAL_TERMS.get(index), VALUE);
            term.setSpacingAfter(3);
            paragraph.add(term);
        }
        return paragraph;
    }

    private static PdfPTable signatures(ContractDocument document) {
        var table = table(2, 1f, 1f);
        table.setSpacingBefore(24);
        table.addCell(signature("Customer", document.customer().fullName()));
        table.addCell(signature("NovaTel agent", document.agentName()));
        return table;
    }

    private static PdfPCell signature(String role, String name) {
        var paragraph = new Paragraph();
        paragraph.add(new Chunk("\n\n______________________________\n", VALUE));
        paragraph.add(new Chunk(role + ": " + name, LABEL));
        return cell(paragraph);
    }

    private static Paragraph footer() {
        var footer = new Paragraph(
                "NovaTel is a fictional mobile operator. This contract is part of a demonstration system.", SMALL);
        footer.setSpacingBefore(36);
        footer.setAlignment(Element.ALIGN_CENTER);
        return footer;
    }

    private static Paragraph section(String title) {
        var paragraph = new Paragraph(title, SECTION);
        paragraph.setSpacingBefore(14);
        paragraph.setSpacingAfter(6);
        return paragraph;
    }

    private static Paragraph rule() {
        var line = new LineSeparator(0.8f, 100, RULE, Element.ALIGN_CENTER, -4);
        var paragraph = new Paragraph(new Chunk(line));
        paragraph.setSpacingAfter(6);
        return paragraph;
    }

    private static void addField(PdfPTable table, String label, String value) {
        table.addCell(cell(new Phrase(label, LABEL)));
        table.addCell(cell(new Phrase(value, VALUE)));
    }

    private static PdfPTable table(int columns, float... widths) {
        var table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        table.setWidths(widths);
        return table;
    }

    private static PdfPCell cell(Phrase content) {
        var cell = new PdfPCell(content);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingBottom(5);
        return cell;
    }

    private static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EUR";
    }

    private static String format(LocalDate date) {
        return date.format(DATE);
    }
}
