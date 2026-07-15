package com.yusbarix.hatchery.controller;

import com.yusbarix.hatchery.model.IncubationRecord;
import com.yusbarix.hatchery.model.Transaction;
import com.yusbarix.hatchery.repository.IncubationRecordRepository;
import com.yusbarix.hatchery.repository.TransactionRepository;
import com.yusbarix.hatchery.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final IncubationRecordRepository recordRepository;
    private final TransactionRepository transactionRepository;
    private final ReportService reportService;

    @GetMapping("/excel")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> downloadExcelReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) throws IOException {

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must be before the end date");
        }

        List<IncubationRecord> records =
                recordRepository.findByDateOfIncubationBetweenOrderByDateOfIncubationAscSnAsc(from, to);
        List<Transaction> transactions = transactionRepository.findByDateBetweenOrderByDateAscIdAsc(from, to);

        byte[] workbookBytes = reportService.generateReport(from, to, records, transactions);

        String filename = "Hatchery_Report_" +
                from.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_to_" +
                to.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(workbookBytes);
    }
}
