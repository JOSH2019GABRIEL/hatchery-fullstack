package com.yusbarix.hatchery.service;

import com.yusbarix.hatchery.dto.report.DashboardSummaryResponse;
import com.yusbarix.hatchery.model.IncubationRecord;
import com.yusbarix.hatchery.model.Transaction;
import com.yusbarix.hatchery.model.TransactionType;
import com.yusbarix.hatchery.repository.IncubationRecordRepository;
import com.yusbarix.hatchery.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncubationRecordRepository recordRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse summarize(LocalDate from, LocalDate to) {
        List<IncubationRecord> records =
                recordRepository.findByDateOfIncubationBetweenOrderByDateOfIncubationAscSnAsc(from, to);
        List<Transaction> txns = transactionRepository.findByDateBetweenOrderByDateAscIdAsc(from, to);

        long totalEggs = records.stream().mapToInt(IncubationRecord::getNumberOfEggs).sum();
        long totalFertile = records.stream().filter(r -> r.getFertile() != null).mapToInt(IncubationRecord::getFertile).sum();
        long totalInfertile = records.stream().filter(r -> r.getInfertile() != null).mapToInt(IncubationRecord::getInfertile).sum();
        long totalHatched = records.stream().filter(r -> r.getSuccessfullyHatched() != null)
                .mapToInt(IncubationRecord::getSuccessfullyHatched).sum();
        double hatchRate = totalEggs == 0 ? 0 : (totalHatched * 100.0) / totalEggs;

        BigDecimal totalDeposits = records.stream().map(IncubationRecord::getDeposit)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = txns.stream().filter(t -> t.getType() == TransactionType.CREDIT)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDebit = txns.stream().filter(t -> t.getType() == TransactionType.DEBIT)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummaryResponse(
                records.size(), totalEggs, totalFertile, totalInfertile, totalHatched, hatchRate,
                totalDeposits, totalCredit, totalDebit, totalCredit.subtract(totalDebit));
    }
}
