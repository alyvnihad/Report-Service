package org.example.reportservice.service;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.reportservice.model.MonthlyReport;
import org.example.reportservice.model.Top10SalesReport;
import org.example.reportservice.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.util.List;

/**
 * Service class for generating Excel reports using Apache POI.
 * - Exporting the top 10 sales report to Excel (admin)
 * - Exporting the monthly sales report to Excel (admin)
 * */

@Service
@RequiredArgsConstructor
public class ExcelService {

    private final RestTemplate restTemplate;
    private final ReportRepository reportRepository;

    @Value("${folder.path}")
    private String folderUrl;

    @Value("${order.service.url}")
    private String orderUrl;

    // Exporting the top 10 sales report to Excel file
    public String top10Sales() throws IOException {
        String folderPath = folderUrl;
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String filePath = folderPath + "\\top10 sales sheet-" + System.currentTimeMillis() + ".xlsx";
        String[] columns = {"ID", "Name", "Sales Count"};
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Report TOP Sales");
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);

        }

        List<Top10SalesReport> list = reportRepository.findTopBySalesCount(PageRequest.of(0,10));

        int rowIndex = 1;
        for (Top10SalesReport report : list) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(report.getId());
            row.createCell(1).setCellValue(report.getName());
            row.createCell(2).setCellValue(report.getSalesCount());
        }

        try (FileOutputStream fileOutputStream = new FileOutputStream(filePath)) {
            workbook.write(fileOutputStream);
        }

        workbook.close();
        return filePath;
    }

    // Exporting the monthly sales report to Excel file
    public String monthlyReport()throws IOException{
        String folderPath = folderUrl;
        File file = new File(folderPath);
        if(!file.exists()){
            file.mkdirs();
        }
        String filePath = folderPath + "\\Monthly Report Sheet -" +System.currentTimeMillis() + ".xlsx";

        String []columns = {"ID","NAME", "EMAIL","ORDER DATE", "SHIPPING ADDRESS","TOTAL AMOUNT"};
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Monthly Report");

        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }
        ResponseEntity<List<MonthlyReport>> response  = restTemplate.exchange(
                orderUrl + "/monthly-sales",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<MonthlyReport>>() {
                }
        );
        List<MonthlyReport> reports = response.getBody();
        int rowIndex =1;
        if (reports != null) {
            for(MonthlyReport report: reports){
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(report.getId());
                row.createCell(1).setCellValue(report.getCustomer());
                row.createCell(2).setCellValue(report.getEmail());
                row.createCell(3).setCellValue(report.getOrderDate().toString());
                row.createCell(4).setCellValue(report.getShippingAddress());
                row.createCell(5).setCellValue(report.getTotalAmount());
            }
            FileOutputStream fileOutputStream = new FileOutputStream(filePath);
            workbook.write(fileOutputStream);
            workbook.close();
        }

        return filePath;
    }
}
