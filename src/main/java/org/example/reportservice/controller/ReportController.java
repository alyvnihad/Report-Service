package org.example.reportservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.reportservice.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * REST Controller for generating and retrieving sales reports
 *  - Writing product sales count into the database
 *  - Retrieving top 10 sold products
 *  - Retrieving monthly sales report
 * */
@RestController
@RequestMapping("reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;


    // Stores sales count of a specific product into the database
    @PostMapping("sales-count/{name}")
    public void SalesCount(@PathVariable String name)  {
        reportService.salesCount(name);
    }

    // Retrieves the top 10 sold products report
    @GetMapping("sales-top")
    public String salesTop10() throws IOException {
        return reportService.salesTop10();
    }

    // Retrieves monthly sales report
    @GetMapping("monthly-sales")
    public String monthlySales() throws IOException {
        return reportService.salesMonthly();
    }

}
