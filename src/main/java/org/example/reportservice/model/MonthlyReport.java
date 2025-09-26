package org.example.reportservice.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Table(name="monthly_report")
public class MonthlyReport {
    private Long id;
    private String customer;
    private String email;
    private String shippingAddress;
    private LocalDateTime orderDate;
    private Double totalAmount;
}
