package com.projeto.domain.dashboard.service;

import com.projeto.domain.dashboard.dto.*;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.extract.repository.ExtractRepository;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.domain.dashboard.repository.DashboardRepository;
import com.projeto.exceptions.BusinessException;
import com.projeto.exceptions.ResourceNotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final UserRepository userRepository;
    private final ExtractRepository extractRepository;

    public DashboardService(DashboardRepository dashboardRepository, UserRepository userRepository, ExtractRepository extractRepository) {
        this.dashboardRepository = dashboardRepository;
        this.userRepository = userRepository;
        this.extractRepository = extractRepository;
    }

    public DashboardDTO buildDashboard(UserDetails userDetails, List<String> extractIds) {
        if (userDetails == null) {
            throw new BusinessException("Usuário não autenticado");
        }
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        if (extractIds == null || extractIds.isEmpty()) {
            return buildGlobal(user);
        }
        List<Long> extractIdsLong;
        try {
            extractIdsLong = extractIds.stream()
                    .map(Long::parseLong)
                    .toList();
        } catch (NumberFormatException e) {
            throw new BusinessException("IDs de extrato inválidos");
        }
        validateExtractOwnershipBatch(extractIdsLong, user.getId());
        return buildByExtracts(user, extractIdsLong);
    }


    public DashboardDTO buildGlobal(User user) {

        BigDecimal balance = dashboardRepository.getBalance(user.getId());
        DashboardSummaryDTO summary = dashboardRepository.getInOut(user.getId());
        List<CategoryTotalDTO> byCategory = dashboardRepository.getExpensesByCategory(user.getId());
        List<YearlyTotalDTO> yearly = dashboardRepository.getYearlyEvolution(user.getId());

        return new DashboardDTO(balance, summary, byCategory, yearly);
    }


    public DashboardDTO buildByExtracts(User user, List<Long> extractIds) {

        BigDecimal balance = dashboardRepository.getBalanceByExtracts(user.getId(), extractIds);
        DashboardSummaryDTO summary = dashboardRepository.getInOutByExtracts(user.getId(), extractIds);
        List<CategoryTotalDTO> byCategory =
                dashboardRepository.getExpensesByCategoryByExtracts(user.getId(), extractIds);
        List<YearlyTotalDTO> yearly =
                dashboardRepository.getYearlyEvolutionByExtracts(user.getId(), extractIds);

        return new DashboardDTO(balance, summary, byCategory, yearly);
    }


    private void validateExtractOwnershipBatch(List<Long> extractIds, Long userId) {
        long owned = extractRepository.countOwnedByUser(extractIds, userId);

        if (owned != extractIds.size()) {
            throw new BusinessException("Um ou mais extratos não pertencem ao usuário");
        }
    }

    public List<MonthlyTotalDTO> getMonthlyByYear(
            UserDetails userDetails,
            Integer year,
            List<String> extractIds
    ) {
        if (year == null || year < 2000 || year > 2100) {
            throw new BusinessException("Ano inválido");
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));

        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = start.plusYears(1);

        if (extractIds == null || extractIds.isEmpty()) {
            return dashboardRepository.getMonthlyEvolutionByYear(
                    user.getId(), start, end
            );
        }

        List<Long> extractIdsLong = extractIds.stream()
                .map(Long::parseLong)
                .toList();

        validateExtractOwnershipBatch(extractIdsLong, user.getId());

        return dashboardRepository.getMonthlyEvolutionByYearAndExtracts(
                user.getId(),
                start,
                end,
                extractIdsLong
        );
    }

    private LocalDate startOfYear(Integer year) {
        return LocalDate.of(year, 1, 1);
    }

    private LocalDate startOfNextYear(Integer year) {
        return LocalDate.of(year + 1, 1, 1);
    }
}
