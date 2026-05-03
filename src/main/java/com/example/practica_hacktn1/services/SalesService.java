package com.example.practica_hacktn1.services;

import com.example.practica_hacktn1.dto.SaleRequest;
import com.example.practica_hacktn1.dto.SaleResponse;
import com.example.practica_hacktn1.model.Sale;
import com.example.practica_hacktn1.repository.SaleRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final SaleRepository saleRepository;

    public SaleResponse createSale(SaleRequest request) {

        validateBranchAccess(request.branch());

        Sale sale = new Sale();
        sale.setSku(request.sku());
        sale.setUnits(request.units());
        sale.setPrice(request.price());
        sale.setBranch(request.branch());
        sale.setSoldAt(request.soldAt());
        sale.setCreatedBy(getCurrentUsername());

        return mapToResponse(saleRepository.save(sale));
    }

    public SaleResponse getSaleById(String id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        validateBranchAccess(sale.getBranch());
        return mapToResponse(sale);
    }

    public Page<SaleResponse> getAllSales(LocalDate from, LocalDate to, String branch, Pageable pageable) {
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.atTime(LocalTime.MAX);

        String userRole = getCurrentUserRole();
        String userBranch = getCurrentUserBranch();

        if ("ROLE_BRANCH".equals(userRole)) {
            return saleRepository.findBySoldAtBetweenAndBranch(start, end, userBranch, pageable)
                    .map(this::mapToResponse);
        }

        if (branch != null) {
            return saleRepository.findBySoldAtBetweenAndBranch(start, end, branch, pageable)
                    .map(this::mapToResponse);
        }

        return saleRepository.findBySoldAtBetween(start, end, pageable)
                .map(this::mapToResponse);
    }

    public SaleResponse updateSale(String id, SaleRequest request) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        validateBranchAccess(sale.getBranch());

        sale.setSku(request.sku());
        sale.setUnits(request.units());
        sale.setPrice(request.price());
        return mapToResponse(saleRepository.save(sale));
    }

    public void deleteSale(String id) {

        if (!"ROLE_CENTRAL".equals(getCurrentUserRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo la oficina CENTRAL puede eliminar ventas");
        }
        saleRepository.deleteById(id);
    }

    private void validateBranchAccess(String targetBranch) {
        String role = getCurrentUserRole();
        String userBranch = getCurrentUserBranch();

        if ("ROLE_BRANCH".equals(role) && !targetBranch.equalsIgnoreCase(userBranch)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado a la sucursal: " + targetBranch);
        }
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private String getCurrentUserRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().map(GrantedAuthority::getAuthority).findFirst().orElse("");
    }

    private String getCurrentUserBranch() {
        return "Obtener sucursal desde CustomUserDetails";
    }

    private SaleResponse mapToResponse(Sale sale) {
        return new SaleResponse(sale.getId(), sale.getSku(), sale.getUnits(),
                sale.getPrice(), sale.getBranch(), sale.getSoldAt(), sale.getCreatedBy());
    }
}