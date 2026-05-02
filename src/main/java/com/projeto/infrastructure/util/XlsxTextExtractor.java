package com.projeto.infrastructure.util;

import com.projeto.infrastructure.interfaces.TextExtractor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class XlsxTextExtractor implements TextExtractor {

    @Override
    public String extract(MultipartFile file) {
        StringBuilder rawText = new StringBuilder();
        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                for (int c = 0; c < row.getLastCellNum(); c++) {
                    Cell cell = row.getCell(c);
                    String value = formatter.formatCellValue(cell);

                    rawText.append(value).append(" | ");
                }

                rawText.append("\n");
            }

        } catch (IOException e) {
            throw new RuntimeException("Erro ao extrair texto bruto do XLSX", e);
        }

        return rawText.toString();
    }
}
