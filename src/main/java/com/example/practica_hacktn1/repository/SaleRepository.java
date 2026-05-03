package com.example.practica_hacktn1.repository;

import com.example.practica_hacktn1.model.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, String> {

    List<Sale> findByBranchAndSoldAtBetween(String branch, LocalDateTime start, LocalDateTime end);
    List<Sale> findBySoldAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT s FROM Sale s WHERE s.soldAt >= :startDate AND s.soldAt < :endDate")
    List<Sale> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT s FROM Sale s WHERE s.soldAt >= :startDate AND s.soldAt < :endDate AND s.branch = :branch")
    List<Sale> findByDateRangeAndBranch(LocalDateTime startDate, LocalDateTime endDate, String branch);

    Page<Sale> findBySoldAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);
    Page<Sale> findBySoldAtBetweenAndBranch(LocalDateTime from, LocalDateTime to, String branch, Pageable pageable);

}
