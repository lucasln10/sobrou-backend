package com.projeto.infrastructure.util;

import com.projeto.infrastructure.interfaces.TextExtractor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;

@Component
public class CsvTextExtractor implements TextExtractor {

    @Override
    public String extract(MultipartFile file) {
        StringBuilder rawText = new StringBuilder();

        try (
                CSVParser parser = CSVFormat.DEFAULT
                        .withFirstRecordAsHeader()
                        .withIgnoreHeaderCase()
                        .withTrim()
                        .parse(new InputStreamReader(file.getInputStream()))
        ) {

            // Cabeçalhos
            rawText.append("[CABEÇALHO]\n");
            parser.getHeaderMap().keySet()
                    .forEach(header -> rawText.append(header).append(" | "));
            rawText.append("\n\n");

            // Linhas
            rawText.append("[DADOS]\n");
            for (CSVRecord record : parser) {
                for (String value : record) {
                    rawText.append(value).append(" | ");
                }
                rawText.append("\n");
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao extrair texto bruto do CSV", e);
        }

        return rawText.toString();
    }
}
