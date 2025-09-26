package org.example.reportservice.repository;


import org.example.reportservice.model.Top10SalesReport;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.Optional;


public interface ReportRepository extends JpaRepository<Top10SalesReport, Long> {

    Optional<Top10SalesReport> findByName(String name);

    @Query("select oi from Top10SalesReport oi order by oi.salesCount desc ")
    List<Top10SalesReport> findTopBySalesCount(PageRequest pageable);

}
