package com.example.erpfinancial.dto;

import java.math.BigDecimal;
import java.util.List;

public record FinancialDashboardResponse(
        BigDecimal totalReceivables,
        BigDecimal totalPayables,
        BigDecimal cashIn,
        BigDecimal cashOut,
        BigDecimal netCashFlow,
        List<MonthlyCashFlowPoint> monthlyCashFlow
) {
    public record MonthlyCashFlowPoint(String month, BigDecimal cashIn, BigDecimal cashOut) {
    }
}
