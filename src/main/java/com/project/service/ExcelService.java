package com.project.service;

import com.project.dto.ExtractedDataDto;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ExcelService {

    public byte[] generateExcel(List<ExtractedDataDto> extractedData) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Extracted Data");
            CellStyle headerStyle = createHeaderStyle(workbook);

            if (extractedData == null || extractedData.isEmpty()) {
                 workbook.write(outputStream);
                 return outputStream.toByteArray();
            }

            // Extract all unique headers
            Set<String> headers = new LinkedHashSet<>();
            for (ExtractedDataDto dto : extractedData) {
                if (dto.getData() != null) {
                    headers.addAll(dto.getData().keySet());
                }
            }

            List<String> headerList = new ArrayList<>(headers);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headerList.get(i));
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (ExtractedDataDto dto : extractedData) {
                Row row = sheet.createRow(rowIndex++);
                Map<String, String> rowData = dto.getData() != null ? dto.getData() : Collections.emptyMap();
                for (int i = 0; i < headerList.size(); i++) {
                    String value = rowData.get(headerList.get(i));
                    row.createCell(i).setCellValue(value != null ? value : "");
                }
            }

            for (int i = 0; i < headerList.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
