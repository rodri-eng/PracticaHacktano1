package com.example.practica_hacktn1;
import com.example.practica_hacktn1.dto.SalesAggregates;
import com.example.practica_hacktn1.model.Sale;
import com.example.practica_hacktn1.repository.SaleRepository;
import com.example.practica_hacktn1.services.SalesAggregationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SalesAggregationServiceTest {

    @Mock
    private SaleRepository salesRepository;

    @InjectMocks
    private SalesAggregationService salesAggregationService;

    private Sale createSale(String sku, int units, double price, String branch) {
        Sale sale = new Sale();
        sale.setSku(sku);
        sale.setUnits(units);
        sale.setPrice(price);
        sale.setBranch(branch);
        return sale;
    }

    @Test
    void shouldCalculateCorrectAggregatesWithValidData() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 10, 1.99, "Miraflores"),
                createSale("OREO_DOUBLE", 5, 2.49, "San Isidro"),
                createSale("OREO_CLASSIC", 15, 1.99, "Miraflores")
        );

        when(salesRepository.findByDateRange(any(), any())).thenReturn(mockSales);

        SalesAggregates result = salesAggregationService.calculateAggregates(
                LocalDate.now().minusDays(7), LocalDate.now(), null
        );

        assertEquals(30, result.getTotalUnits());
        assertEquals(42.43, result.getTotalRevenue());
        assertEquals(62.20, result.getTotalRevenue());
        assertEquals("OREO_CLASSIC", result.getTopSku());
        assertEquals("Miraflores", result.getTopBranch());
    }

    @Test
    void shouldReturnZeroesWhenListIsEmpty() {
        when(salesRepository.findByDateRange(any(), any())).thenReturn(Collections.emptyList());

        SalesAggregates result = salesAggregationService.calculateAggregates(
                LocalDate.now().minusDays(7), LocalDate.now(), null
        );

        assertEquals(0, result.getTotalUnits());
        assertEquals(0.0, result.getTotalRevenue());
        assertEquals("N/A", result.getTopSku());
        assertEquals("N/A", result.getTopBranch());
    }

    @Test
    void shouldFilterByBranchCorrectly() {
        List<Sale> mockSales = List.of(
                createSale("OREO_THINS", 20, 2.00, "San Isidro")
        );
        when(salesRepository.findByDateRangeAndBranch(any(), any(), eq("San Isidro"))).thenReturn(mockSales);

        SalesAggregates result = salesAggregationService.calculateAggregates(
                LocalDate.now().minusDays(7), LocalDate.now(), "San Isidro"
        );

        assertEquals(20, result.getTotalUnits());
        assertEquals("San Isidro", result.getTopBranch());
        verify(salesRepository).findByDateRangeAndBranch(any(), any(), eq("San Isidro"));
    }

    @Test
    void shouldFilterByDateCorrectly() {
        when(salesRepository.findByDateRange(any(), any())).thenReturn(Collections.emptyList());

        LocalDate from = LocalDate.of(2025, 9, 1);
        LocalDate to = LocalDate.of(2025, 9, 7);

        salesAggregationService.calculateAggregates(from, to, null);

        verify(salesRepository).findByDateRange(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    @Test
    void shouldCalculateTopSkuCorrectlyOnTie() {
        List<Sale> mockSales = List.of(
                createSale("OREO_CLASSIC", 10, 1.0, "Lima"),
                createSale("OREO_CHOCO", 10, 1.0, "Lima") // Empate técnico a 10 unidades
        );
        when(salesRepository.findByDateRange(any(), any())).thenReturn(mockSales);

        SalesAggregates result = salesAggregationService.calculateAggregates(
                LocalDate.now(), LocalDate.now(), null
        );

        boolean isValidTopSku = result.getTopSku().equals("OREO_CLASSIC") || result.getTopSku().equals("OREO_CHOCO");
        assertEquals(true, isValidTopSku);
    }
}