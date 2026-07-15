package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.model.IncubationRecord;
import com.yusbarix.hatchery.model.Transaction;
import com.yusbarix.hatchery.model.TransactionType;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds a polished, multi-sheet .xlsx workbook for a selected date range:
 *   1. Summary              - headline KPIs for the period
 *   2. Incubation Records    - full record detail (mirrors the original template columns)
 *   3. Egg Type Breakdown    - totals per egg type
 *   4. Transactions          - POS money in / money out ledger
 */
@Service
public class ReportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public byte[] generateReport(LocalDate from, LocalDate to,
                                  List<IncubationRecord> records,
                                  List<Transaction> transactions) throws IOException {

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Styles styles = new Styles(workbook);

            buildSummarySheet(workbook, styles, from, to, records, transactions);
            buildRecordsSheet(workbook, styles, records);
            buildEggTypeBreakdownSheet(workbook, styles, records);
            buildTransactionsSheet(workbook, styles, transactions);

            workbook.write(baos);
            return baos.toByteArray();
        }
    }

    // ---------------------------------------------------------------- Summary

    private void buildSummarySheet(XSSFWorkbook wb, Styles styles, LocalDate from, LocalDate to,
                                    List<IncubationRecord> records, List<Transaction> transactions) {
        Sheet sheet = wb.createSheet("Summary");
        sheet.setColumnWidth(0, 34 * 256);
        sheet.setColumnWidth(1, 24 * 256);

        int rowIdx = 0;
        Row title = sheet.createRow(rowIdx++);
        Cell titleCell = title.createCell(0);
        titleCell.setCellValue("YUSBARIX MULTI-TRADE HATCHERING EGGS");
        titleCell.setCellStyle(styles.bigTitle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

        Row subtitle = sheet.createRow(rowIdx++);
        Cell subCell = subtitle.createCell(0);
        subCell.setCellValue("Incubation & Sales Report: " + from.format(DATE_FMT) + "  to  " + to.format(DATE_FMT));
        subCell.setCellStyle(styles.subtitle);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 1));

        rowIdx++; // spacer

        int totalEggs = records.stream().mapToInt(IncubationRecord::getNumberOfEggs).sum();
        int totalFertile = records.stream().filter(r -> r.getFertile() != null).mapToInt(IncubationRecord::getFertile).sum();
        int totalInfertile = records.stream().filter(r -> r.getInfertile() != null).mapToInt(IncubationRecord::getInfertile).sum();
        int totalHatched = records.stream().filter(r -> r.getSuccessfullyHatched() != null).mapToInt(IncubationRecord::getSuccessfullyHatched).sum();
        BigDecimal totalDeposits = records.stream().map(IncubationRecord::getDeposit)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        double hatchRate = totalEggs == 0 ? 0 : (totalHatched * 100.0) / totalEggs;

        BigDecimal totalCredit = transactions.stream().filter(t -> t.getType() == TransactionType.CREDIT)
                .map(Transaction::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDebit = transactions.stream().filter(t -> t.getType() == TransactionType.DEBIT)
                .map(Transaction::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netCash = totalCredit.subtract(totalDebit);

        Object[][] kpis = {
                {"Total Incubation Records", records.size()},
                {"Total Number of Eggs Set", totalEggs},
                {"Total Fertile", totalFertile},
                {"Total Infertile", totalInfertile},
                {"Total Successfully Hatched", totalHatched},
                {"Overall Hatch Rate", String.format("%.1f%%", hatchRate)},
                {"Total Deposits Collected (\u20A6)", totalDeposits},
                {"POS Money Credited (\u20A6)", totalCredit},
                {"POS Money Debited (\u20A6)", totalDebit},
                {"Net Cash Position (\u20A6)", netCash},
        };

        Row header = sheet.createRow(rowIdx++);
        Cell h1 = header.createCell(0); h1.setCellValue("Metric"); h1.setCellStyle(styles.headerCell);
        Cell h2 = header.createCell(1); h2.setCellValue("Value"); h2.setCellStyle(styles.headerCell);

        for (Object[] kpi : kpis) {
            Row row = sheet.createRow(rowIdx++);
            Cell label = row.createCell(0);
            label.setCellValue((String) kpi[0]);
            label.setCellStyle(styles.labelCell);

            Cell value = row.createCell(1);
            if (kpi[1] instanceof Integer i) {
                value.setCellValue(i);
            } else if (kpi[1] instanceof BigDecimal b) {
                value.setCellValue(b.doubleValue());
            } else {
                value.setCellValue(String.valueOf(kpi[1]));
            }
            value.setCellStyle(styles.valueCell);
        }

        Row generated = sheet.createRow(rowIdx + 1);
        Cell gCell = generated.createCell(0);
        gCell.setCellValue("Generated: " + LocalDate.now().format(DATE_FMT));
        gCell.setCellStyle(styles.footnote);
    }

    // ------------------------------------------------------------- Records

    private void buildRecordsSheet(XSSFWorkbook wb, Styles styles, List<IncubationRecord> records) {
        Sheet sheet = wb.createSheet("Incubation Records");
        String[] headers = {
                "SN", "Name", "Egg Code", "Date of Incubation", "No. of Eggs", "Engine Number",
                "Egg Type", "Phone Number", "Fertile", "Infertile", "Lockdown Date",
                "Successfully Hatched", "Date Hatched", "Hatch Rate %", "Deposit (\u20A6)",
                "Mode of Payment", "Balance Date", "Balance (\u20A6)", "Notes"
        };
        writeHeaderRow(sheet, styles, headers);

        int rowIdx = 1;
        for (IncubationRecord r : records) {
            Row row = sheet.createRow(rowIdx);
            CellStyle style = (rowIdx % 2 == 0) ? styles.bodyAlt : styles.body;
            int c = 0;
            setCell(row, c++, r.getSn(), style);
            setCell(row, c++, r.getCustomerName(), style);
            setCell(row, c++, r.getEggCode(), style);
            setCell(row, c++, formatDate(r.getDateOfIncubation()), style);
            setCell(row, c++, r.getNumberOfEggs(), style);
            setCell(row, c++, r.getEngineNumber(), style);
            setCell(row, c++, r.getEggType() != null ? r.getEggType().getName() : "", style);
            setCell(row, c++, r.getPhoneNumber(), style);
            setCell(row, c++, r.getFertile(), style);
            setCell(row, c++, r.getInfertile(), style);
            setCell(row, c++, formatDate(r.getLockdownDate()), style);
            setCell(row, c++, r.getSuccessfullyHatched(), style);
            setCell(row, c++, formatDate(r.getDateHatched()), style);
            Double hatchRate = r.getHatchRatePercent();
            setCell(row, c++, hatchRate == null ? "" : String.format("%.1f", hatchRate), style);
            setCell(row, c++, r.getDeposit(), style);
            setCell(row, c++, r.getModeOfPayment(), style);
            setCell(row, c++, formatDate(r.getBalanceDate()), style);
            setCell(row, c++, r.getBalance(), style);
            setCell(row, c, r.getNotes(), style);
            rowIdx++;
        }
        autoSize(sheet, headers.length);
        if (rowIdx > 1) {
            sheet.setAutoFilter(new CellRangeAddress(0, rowIdx - 1, 0, headers.length - 1));
        }
        sheet.createFreezePane(0, 1);
    }

    // ------------------------------------------------------- Egg type totals

    private void buildEggTypeBreakdownSheet(XSSFWorkbook wb, Styles styles, List<IncubationRecord> records) {
        Sheet sheet = wb.createSheet("Egg Type Breakdown");
        String[] headers = {"Egg Type", "Records", "Total Eggs", "Fertile", "Infertile", "Hatched", "Hatch Rate %", "Total Deposits (\u20A6)"};
        writeHeaderRow(sheet, styles, headers);

        Map<String, int[]> totals = new LinkedHashMap<>(); // eggs, fertile, infertile, hatched, records
        Map<String, BigDecimal> deposits = new LinkedHashMap<>();

        for (IncubationRecord r : records) {
            String type = r.getEggType() != null ? r.getEggType().getName() : "Unspecified";
            int[] agg = totals.computeIfAbsent(type, k -> new int[5]);
            agg[0] += r.getNumberOfEggs();
            agg[1] += r.getFertile() == null ? 0 : r.getFertile();
            agg[2] += r.getInfertile() == null ? 0 : r.getInfertile();
            agg[3] += r.getSuccessfullyHatched() == null ? 0 : r.getSuccessfullyHatched();
            agg[4] += 1;
            deposits.merge(type, r.getDeposit() == null ? BigDecimal.ZERO : r.getDeposit(), BigDecimal::add);
        }

        int rowIdx = 1;
        for (Map.Entry<String, int[]> entry : totals.entrySet()) {
            Row row = sheet.createRow(rowIdx);
            CellStyle style = (rowIdx % 2 == 0) ? styles.bodyAlt : styles.body;
            int[] agg = entry.getValue();
            double hatchRate = agg[0] == 0 ? 0 : (agg[3] * 100.0) / agg[0];
            int c = 0;
            setCell(row, c++, entry.getKey(), style);
            setCell(row, c++, agg[4], style);
            setCell(row, c++, agg[0], style);
            setCell(row, c++, agg[1], style);
            setCell(row, c++, agg[2], style);
            setCell(row, c++, agg[3], style);
            setCell(row, c++, String.format("%.1f", hatchRate), style);
            setCell(row, c, deposits.getOrDefault(entry.getKey(), BigDecimal.ZERO), style);
            rowIdx++;
        }
        autoSize(sheet, headers.length);
    }

    // ------------------------------------------------------------ Transactions

    private void buildTransactionsSheet(XSSFWorkbook wb, Styles styles, List<Transaction> transactions) {
        Sheet sheet = wb.createSheet("Transactions");
        String[] headers = {"Date", "Type", "Name", "Amount (\u20A6)", "Remarks"};
        writeHeaderRow(sheet, styles, headers);

        int rowIdx = 1;
        for (Transaction t : transactions) {
            Row row = sheet.createRow(rowIdx);
            CellStyle style = (rowIdx % 2 == 0) ? styles.bodyAlt : styles.body;
            int c = 0;
            setCell(row, c++, formatDate(t.getDate()), style);
            setCell(row, c++, t.getType() == TransactionType.CREDIT ? "Money In" : "Money Out", style);
            setCell(row, c++, t.getName(), style);
            setCell(row, c++, t.getAmount(), style);
            setCell(row, c, t.getRemarks(), style);
            rowIdx++;
        }
        autoSize(sheet, headers.length);
        if (rowIdx > 1) {
            sheet.setAutoFilter(new CellRangeAddress(0, rowIdx - 1, 0, headers.length - 1));
        }
        sheet.createFreezePane(0, 1);
    }

    // ------------------------------------------------------------- Helpers

    private void writeHeaderRow(Sheet sheet, Styles styles, String[] headers) {
        Row row = sheet.createRow(0);
        row.setHeightInPoints(22);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(styles.headerCell);
        }
    }

    private void autoSize(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            int current = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, Math.min(Math.max(current + 512, 3000), 12000));
        }
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    private void setCell(Row row, int col, Object value, CellStyle style) {
        Cell cell = row.createCell(col);
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Integer i) {
            cell.setCellValue(i);
        } else if (value instanceof BigDecimal b) {
            cell.setCellValue(b.doubleValue());
        } else if (value instanceof Double d) {
            cell.setCellValue(d);
        } else {
            cell.setCellValue(String.valueOf(value));
        }
        cell.setCellStyle(style);
    }

    /** Reusable, professionally themed cell styles for the workbook. */
    private static class Styles {
        final CellStyle bigTitle;
        final CellStyle subtitle;
        final CellStyle headerCell;
        final CellStyle labelCell;
        final CellStyle valueCell;
        final CellStyle body;
        final CellStyle bodyAlt;
        final CellStyle footnote;

        Styles(XSSFWorkbook wb) {
            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.WHITE.getIndex());

            bigTitle = wb.createCellStyle();
            bigTitle.setFont(titleFont);
            bigTitle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            bigTitle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            bigTitle.setAlignment(HorizontalAlignment.LEFT);
            bigTitle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font subFont = wb.createFont();
            subFont.setItalic(true);
            subFont.setFontHeightInPoints((short) 11);
            subFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            subtitle = wb.createCellStyle();
            subtitle.setFont(subFont);

            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerCell = wb.createCellStyle();
            headerCell.setFont(headerFont);
            headerCell.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerCell.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerCell.setAlignment(HorizontalAlignment.CENTER);
            headerCell.setVerticalAlignment(VerticalAlignment.CENTER);
            headerCell.setBorderBottom(BorderStyle.THIN);

            Font labelFont = wb.createFont();
            labelFont.setBold(true);
            labelCell = wb.createCellStyle();
            labelCell.setFont(labelFont);
            labelCell.setBorderBottom(BorderStyle.HAIR);

            valueCell = wb.createCellStyle();
            valueCell.setBorderBottom(BorderStyle.HAIR);
            valueCell.setAlignment(HorizontalAlignment.RIGHT);

            body = wb.createCellStyle();
            body.setBorderBottom(BorderStyle.HAIR);
            body.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());

            bodyAlt = wb.createCellStyle();
            bodyAlt.cloneStyleFrom(body);
            bodyAlt.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            bodyAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Font footFont = wb.createFont();
            footFont.setItalic(true);
            footFont.setFontHeightInPoints((short) 9);
            footFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            footnote = wb.createCellStyle();
            footnote.setFont(footFont);
        }
    }
}
