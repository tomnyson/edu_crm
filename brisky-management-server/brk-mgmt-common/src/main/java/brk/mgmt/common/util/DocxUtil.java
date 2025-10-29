package brk.mgmt.common.util;

import lombok.experimental.UtilityClass;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Consumer;

@UtilityClass
public class DocxUtil {
    public XWPFDocument getDocxTemplateFromResource(String fileName) throws IOException {
        try (InputStream inputStream = new ClassPathResource(fileName).getInputStream()) {
            return new XWPFDocument(inputStream);
        }
    }

    public void addTableData(XWPFDocument doc, List<String> headers,
                             Consumer<XWPFTable> tableDataBuilder) {
        for (XWPFTable tbl : doc.getTables()) {
            String tblText = tbl.getText();
            if (headers.stream().allMatch(tblText::contains)) {
                tableDataBuilder.accept(tbl);
                break;
            }
        }
    }

    public void replaceText(XWPFDocument doc, String originalText, String updatedText) {
        replaceTextInParagraphs(doc.getParagraphs(), originalText, updatedText);
        for (XWPFTable tbl : doc.getTables()) {
            for (XWPFTableRow row : tbl.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    replaceTextInParagraphs(cell.getParagraphs(), originalText, updatedText);
                }
            }
        }
    }

    private void replaceTextInParagraphs(List<XWPFParagraph> paragraphs, String originalText,
                                         String updatedText) {
        paragraphs.forEach(paragraph -> replaceTextInParagraph(paragraph, originalText, updatedText));
    }

    private void replaceTextInParagraph(XWPFParagraph paragraph, String originalText, String updatedText) {
        String paragraphText = paragraph.getParagraphText();
        if (paragraphText.contains(originalText)) {
            String updatedParagraphText = paragraphText.replace(originalText, updatedText);
            while (!paragraph.getRuns().isEmpty()) {
                paragraph.removeRun(0);
            }
            XWPFRun newRun = paragraph.createRun();
            newRun.setText(updatedParagraphText);
        }
    }
}
