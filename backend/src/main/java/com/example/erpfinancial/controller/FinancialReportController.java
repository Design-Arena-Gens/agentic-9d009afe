package com.example.erpfinancial.controller;

import com.example.erpfinancial.dto.FinancialDashboardResponse;
import com.example.erpfinancial.service.FinancialReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class FinancialReportController {

    private final FinancialReportService financialReportService;

    public FinancialReportController(FinancialReportService financialReportService) {
        this.financialReportService = financialReportService;
    }

    @GetMapping("/dashboard")
    public FinancialDashboardResponse dashboard(@RequestParam(value = "start", required = false) LocalDate start,
                                                 @RequestParam(value = "end", required = false) LocalDate end) {
        return financialReportService.dashboard(start, end);
    }
}
