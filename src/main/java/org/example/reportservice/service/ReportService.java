package org.example.reportservice.service;

import lombok.RequiredArgsConstructor;
import org.example.reportservice.model.Top10SalesReport;
import org.example.reportservice.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

/**
 * Service layer for handling sales reports.
 *  - Fetching sales count of products from the Order Service and saving them into the database
 *  - Generating top 10 sales report
 *  - Generating monthly sales report
 *  */

@Service
@RequiredArgsConstructor
public class ReportService {

    private final RestTemplate restTemplate;
    private final ReportRepository reportRepository;
    private final ExcelService excelService;

    @Value("${order.service.url}")
    private String orderUrl;

    // Calls the Order Service to get sales count for a product and creates the corresponding record in the database.
    public void salesCount(String productName) {
        Long salesCount = restTemplate.getForObject(orderUrl + "/sales-count/" + productName, Long.class);

        if (salesCount != null) {
            reportRepository.findByName(productName).map(
                    item -> {
                        item.setSalesCount(salesCount);
                        return reportRepository.save(item);
                    }
            ).orElseGet(() -> {
                Top10SalesReport productReport = new Top10SalesReport();
                productReport.setName(productName);
                productReport.setSalesCount(salesCount);
                return reportRepository.save(productReport);
            });
        }
    }

    // Generates a report of the top 10 best-selling products.
    public String salesTop10() throws IOException {
        return excelService.top10Sales();
    }

    // Generates a monthly sales report.
    public String salesMonthly() throws IOException {
        return excelService.monthlyReport();

    }
}
