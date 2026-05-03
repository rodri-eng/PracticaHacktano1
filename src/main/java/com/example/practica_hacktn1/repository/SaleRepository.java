package com.example.practica_hacktn1.repository;

import com.example.practica_hacktn1.model.Sale;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository {
    List<Sale> findByBranchAndSoldAtBetween(String branch, LocalDateTime start, LocalDateTime end);
    List<Sale> findBySoldAtBetween(LocalDateTime start, LocalDateTime end);
}
