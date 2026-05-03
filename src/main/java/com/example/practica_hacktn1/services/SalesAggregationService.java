package com.example.practica_hacktn1.services;

import com.example.practica_hacktn1.dto.SalesAggregates;
import com.example.practica_hacktn1.model.Sale;
import com.example.practica_hacktn1.repository.SaleRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SalesAggregationService {

    private final SaleRepository salesRepository;

    public SalesAggregationService(SaleRepository salesRepository) {
        this.salesRepository = salesRepository;
    }

    public SalesAggregates calculateAggregates(LocalDate from, LocalDate to, String branch) {

        LocalDateTime startOfDay = from.atStartOfDay();
        LocalDateTime endOfNextDay = to.plusDays(1).atStartOfDay();

        List<Sale> sales;
        if (branch != null && !branch.trim().isEmpty()) {
            sales = salesRepository.findByDateRangeAndBranch(startOfDay, endOfNextDay, branch);
        } else {
            sales = salesRepository.findByDateRange(startOfDay, endOfNextDay);
        }


        if (sales == null || sales.isEmpty()) {
            return new SalesAggregates(0, 0.0, "N/A", "N/A");
        }

        int totalUnits = sales.stream()
                .mapToInt(Sale::getUnits)
                .sum();

        double totalRevenue = sales.stream()
                .mapToDouble(s -> s.getUnits() * s.getPrice())
                .sum();
        totalRevenue = Math.round(totalRevenue * 100.0) / 100.0;

        String topSku = sales.stream()
                .collect(Collectors.groupingBy(Sale::getSku, Collectors.summingInt(Sale::getUnits)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        String topBranch = sales.stream()
                .collect(Collectors.groupingBy(Sale::getBranch, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        return new SalesAggregates(totalUnits, totalRevenue, topSku, topBranch);
    }
}