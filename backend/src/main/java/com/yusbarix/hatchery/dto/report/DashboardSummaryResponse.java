package com.yusbarix.hatchery.dto.report;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DashboardSummaryResponse {
    private long totalRecords;
    private long totalEggs;
    private long totalFertile;
    private long totalInfertile;
    private long totalHatched;
    private double hatchRatePercent;
    private BigDecimal totalDeposits;
    private BigDecimal totalCredit;
    private BigDecimal totalDebit;
    private BigDecimal netCash;
}
