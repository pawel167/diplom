package com.example.diplom.service;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ExportService {
    public void exportExcel(List<ReportRow> rows, Path target) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("report");
            Row header = sheet.createRow(0);
            writeRow(header, "Студент", "Группа", "Специальность", "Зона", "Причина", "Поставлен", "Снят");
            CellStyle greenStyle = createStyle(workbook, IndexedColors.LIGHT_GREEN);
            CellStyle yellowStyle = createStyle(workbook, IndexedColors.LIGHT_YELLOW);
            CellStyle redStyle = createStyle(workbook, IndexedColors.ROSE);

            int index = 1;
            for (ReportRow row : rows) {
                Row data = sheet.createRow(index++);
                writeRow(data,
                        row.studentName(),
                        row.groupName(),
                        row.specialtyName(),
                        row.zoneName(),
                        row.reasonDescription(),
                        row.dateStarted() == null ? "" : row.dateStarted().toString(),
                        row.dateEnded() == null ? "" : row.dateEnded().toString());
                applyExcelZoneStyle(data, row.zoneName(), greenStyle, yellowStyle, redStyle);
            }
            for (int i = 0; i < 7; i++) {
                sheet.autoSizeColumn(i);
            }
            try (OutputStream output = Files.newOutputStream(target)) {
                workbook.write(output);
            }
        }
    }

    public void exportWord(List<ReportRow> rows, Path target) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFTable table = document.createTable(rows.size() + 1, 7);
            writeWordRow(table, 0, "Студент", "Группа", "Специальность", "Зона", "Причина", "Поставлен", "Снят");
            for (int i = 0; i < rows.size(); i++) {
                ReportRow row = rows.get(i);
                writeWordRow(table, i + 1,
                        row.studentName(),
                        row.groupName(),
                        row.specialtyName(),
                        row.zoneName(),
                        row.reasonDescription(),
                        row.dateStarted() == null ? "" : row.dateStarted().toString(),
                        row.dateEnded() == null ? "" : row.dateEnded().toString());
                applyWordZoneStyle(table, i + 1, row.zoneName());
            }
            try (OutputStream output = Files.newOutputStream(target)) {
                document.write(output);
            }
        }
    }

    private static void writeRow(Row row, String... values) {
        for (int i = 0; i < values.length; i++) {
            row.createCell(i).setCellValue(values[i]);
        }
    }

    private static void writeWordRow(XWPFTable table, int rowIndex, String... values) {
        for (int i = 0; i < values.length; i++) {
            table.getRow(rowIndex).getCell(i).setText(values[i]);
        }
    }

    private static CellStyle createStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static void applyExcelZoneStyle(Row row, String zoneName, CellStyle green, CellStyle yellow, CellStyle red) {
        CellStyle style = switch (normalizeZone(zoneName)) {
            case "green" -> green;
            case "yellow" -> yellow;
            case "red" -> red;
            default -> null;
        };
        if (style == null) {
            return;
        }
        for (int i = 0; i < 7; i++) {
            row.getCell(i).setCellStyle(style);
        }
    }

    private static void applyWordZoneStyle(XWPFTable table, int rowIndex, String zoneName) {
        String hex = switch (normalizeZone(zoneName)) {
            case "green" -> "C6EFCE";
            case "yellow" -> "FFF2CC";
            case "red" -> "F4CCCC";
            default -> null;
        };
        if (hex == null) {
            return;
        }
        for (XWPFTableCell cell : table.getRow(rowIndex).getTableCells()) {
            cell.setColor(hex);
        }
    }

    private static String normalizeZone(String zoneName) {
        if (zoneName == null) {
            return "";
        }
        String zone = zoneName.trim().toLowerCase();
        if (zone.equals("зеленая") || zone.equals("зелёная") || zone.equals("green")) {
            return "green";
        }
        if (zone.equals("желтая") || zone.equals("жёлтая") || zone.equals("yellow")) {
            return "yellow";
        }
        if (zone.equals("красная") || zone.equals("red")) {
            return "red";
        }
        return "";
    }
}
