package com.projeto.infrastructure.util;

import com.projeto.exceptions.DomainException;
import com.projeto.infrastructure.interfaces.TextExtractor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class PdfTextExtractor implements TextExtractor {

    @Override
    public String extract(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getInputStream().readAllBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);

        } catch (Exception e) {
            throw new DomainException("Erro ao extrair texto do PDF " + e);
        }
    }
}

