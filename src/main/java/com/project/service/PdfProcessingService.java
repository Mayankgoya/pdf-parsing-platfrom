package com.project.service;

import com.project.dto.ExtractedDataDto;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfProcessingService {

    private static final Pattern INVOICE_NUMBER_PATTERN = Pattern.compile("(?i)(?:Invoice(?: Number)?|Invoice No\\.?|Inv\\.? #?)\\s*[:\\-]?\\s*(\\S+)");
    private static final Pattern CUSTOMER_NAME_PATTERN = Pattern.compile("(?i)(?:Customer(?: Name)?|Bill To|Billed To)\\s*[:\\-]?\\s*(.+)");
    private static final Pattern DATE_PATTERN = Pattern.compile("(?i)(\\b\\d{2}[\\/\\-]\\d{2}[\\/\\-]\\d{2,4}\\b|\\b\\d{4}[\\/\\-]\\d{2}[\\/\\-]\\d{2}\\b)");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?i)(?:Total(?: Due)?|Amount(?: Due)?|Grand Total|Invoice Total)\\s*[:\\-]?\\s*\\$?([\\d,]+\\.\\d{2})");
    private static final Pattern PRODUCT_SECTION_PATTERN = Pattern.compile("(?is)(?:Description|Product Details|Item|Items)(.*?)(?:Total|Amount Due|Grand Total|Invoice Total|$)");

    private static final Pattern SALES_ROW_PREFIX_PATTERN = Pattern.compile("^(ORD\\d+)\\s+(\\d{4}-\\d{2}-\\d{2})\\s+(.+)$");
    private static final Pattern SALES_ROW_SUFFIX_PATTERN = Pattern.compile("(.+)\\s+(\\d+)\\s+(\\$[\\d,]+\\.\\d{2})\\s+(\\$[\\d,]+\\.\\d{2})\\s+(North|East|West|South)$");
    private static final List<String> SALES_CATEGORIES = Arrays.asList(
            "Office Supplies",
            "Electronics",
            "Accessories",
            "Furniture",
            "Fitness"
    );

    public List<ExtractedDataDto> extractData(MultipartFile file) throws IOException {
        String text = extractText(file);

        // Check if it looks like the Sales Dataset
        if (text.contains("Order ID") && text.contains("Total Revenue")) {
            return extractSalesData(text);
        }

        // Fallback to Invoice parsing
        return extractInvoiceData(text);
    }

    private List<ExtractedDataDto> extractSalesData(String text) {
        List<ExtractedDataDto> results = new ArrayList<>();
        String[] lines = text.split("\\R");

        for (String line : lines) {
            String normalizedLine = line.trim().replaceAll("\\s+", " ");
            if (normalizedLine.isEmpty() || normalizedLine.startsWith("Order ID ")) {
                continue;
            }

            Matcher prefixMatcher = SALES_ROW_PREFIX_PATTERN.matcher(normalizedLine);
            if (!prefixMatcher.matches()) {
                continue;
            }

            Matcher suffixMatcher = SALES_ROW_SUFFIX_PATTERN.matcher(prefixMatcher.group(3));
            if (!suffixMatcher.matches()) {
                continue;
            }

            String productAndCategory = suffixMatcher.group(1).trim();
            String category = findSalesCategory(productAndCategory);
            if (category == null) {
                continue;
            }

            String productName = productAndCategory.substring(0, productAndCategory.length() - category.length()).trim();
            if (productName.isEmpty()) {
                continue;
            }

            Map<String, String> rowData = new LinkedHashMap<>();
            rowData.put("Order ID", prefixMatcher.group(1).trim());
            rowData.put("Order Date", prefixMatcher.group(2).trim());
            rowData.put("Product Name", productName);
            rowData.put("Category", category);
            rowData.put("Quantity", suffixMatcher.group(2).trim());
            rowData.put("Unit Price", suffixMatcher.group(3).trim());
            rowData.put("Total Revenue", suffixMatcher.group(4).trim());
            rowData.put("Region", suffixMatcher.group(5).trim());
            results.add(new ExtractedDataDto(rowData));
        }

        return results;
    }

    private String findSalesCategory(String productAndCategory) {
        for (String category : SALES_CATEGORIES) {
            if (productAndCategory.endsWith(" " + category)) {
                return category;
            }
        }
        return null;
    }

    private List<ExtractedDataDto> extractInvoiceData(String text) {
        String invoiceNumber = findFirstMatch(INVOICE_NUMBER_PATTERN, text);
        String customerName = findFirstMatch(CUSTOMER_NAME_PATTERN, text);
        String date = findFirstMatch(DATE_PATTERN, text);
        String amount = findFirstMatch(AMOUNT_PATTERN, text);
        String productDetails = extractProductDetails(text);

        Map<String, String> rowData = new LinkedHashMap<>();
        rowData.put("Invoice Number", invoiceNumber != null ? invoiceNumber : "");
        rowData.put("Customer Name", customerName != null ? customerName : "");
        rowData.put("Date", date != null ? date : "");
        rowData.put("Amount", amount != null ? amount : "");
        rowData.put("Product Details", productDetails);

        List<ExtractedDataDto> results = new ArrayList<>();
        results.add(new ExtractedDataDto(rowData));
        return results;
    }

    private String extractText(MultipartFile file) throws IOException {
        byte[] pdfBytes = file.getBytes();
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String findFirstMatch(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private String extractProductDetails(String text) {
        Matcher matcher = PRODUCT_SECTION_PATTERN.matcher(text);
        if (matcher.find()) {
            String section = matcher.group(1);
            String[] lines = section.split("\\r?\\n");
            StringBuilder builder = new StringBuilder();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (trimmed.matches("(?i).*(Total|Amount Due|Grand Total|Invoice Total).*")) {
                    break;
                }
                builder.append(trimmed).append("; ");
            }
            String value = builder.toString().trim();
            if (value.endsWith(";")) {
                value = value.substring(0, value.length() - 1).trim();
            }
            if (!value.isEmpty()) {
                return value;
            }
        }
        return "";
    }
}
