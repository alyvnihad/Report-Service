package org.example.reportservice.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "product-report")
public class Top10SalesReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private long salesCount;
}
