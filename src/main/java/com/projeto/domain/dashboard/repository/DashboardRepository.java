package com.projeto.domain.dashboard.repository;

import com.projeto.domain.dashboard.dto.CategoryTotalDTO;
import com.projeto.domain.dashboard.dto.DashboardSummaryDTO;
import com.projeto.domain.dashboard.dto.MonthlyTotalDTO;
import com.projeto.domain.dashboard.dto.YearlyTotalDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BigDecimal getBalance(Long userId) {
        String sql = """
            SELECT COALESCE(SUM(
                CASE WHEN type = 'IN' THEN amount ELSE -amount END
            ), 0)
            FROM tb_transactions
            WHERE user_id = ?
        """;

        return jdbcTemplate.queryForObject(sql, BigDecimal.class, userId);
    }

    public BigDecimal getBalanceByExtracts(Long userId, List<Long> extractIds) {
        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = """
        SELECT COALESCE(SUM(
            CASE WHEN type = 'IN' THEN amount ELSE -amount END
        ), 0)
        FROM tb_transactions
        WHERE user_id = ?
          AND extract_id IN (""" + inSql + ")";

        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.addAll(extractIds);

        return jdbcTemplate.queryForObject(sql, BigDecimal.class, params.toArray());
    }


    public DashboardSummaryDTO getInOut(Long userId) {
        String sql = """
        SELECT 
            COALESCE(SUM(CASE WHEN type = 'IN' THEN amount END), 0) AS total_in,
            COALESCE(SUM(CASE WHEN type = 'OUT' THEN amount END), 0) AS total_out
        FROM tb_transactions
        WHERE user_id = ?
    """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new DashboardSummaryDTO(
                        rs.getBigDecimal("total_in"),
                        rs.getBigDecimal("total_out")
                ), userId);
    }

    public DashboardSummaryDTO getInOutByExtracts(Long userId, List<Long> extractIds) {

        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = """
        SELECT 
            COALESCE(SUM(CASE WHEN type = 'IN' THEN amount END), 0) AS total_in,
            COALESCE(SUM(CASE WHEN type = 'OUT' THEN amount END), 0) AS total_out
        FROM tb_transactions
        WHERE user_id = ?
          AND extract_id IN (""" + inSql + ")";

        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.addAll(extractIds);

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new DashboardSummaryDTO(
                        rs.getBigDecimal("total_in"),
                        rs.getBigDecimal("total_out")
                ), params.toArray());
    }



    public List<CategoryTotalDTO> getExpensesByCategory(Long userId) {
        String sql = """
        SELECT category, SUM(amount) AS total
        FROM tb_transactions
        WHERE user_id = ?
          AND type = 'OUT'
        GROUP BY category
        ORDER BY total DESC
    """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new CategoryTotalDTO(
                        rs.getString("category"),
                        rs.getBigDecimal("total")
                ), userId);
    }

    public List<CategoryTotalDTO> getExpensesByCategoryByExtracts(Long userId, List<Long> extractIds) {

        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = String.format("""
        SELECT category, SUM(amount) AS total
        FROM tb_transactions
        WHERE user_id = ?
          AND extract_id IN (%s)
          AND type = 'OUT'
        GROUP BY category
        ORDER BY total DESC
        """, inSql);

        List<Object> params = new ArrayList<>(1 + extractIds.size());
        params.add(userId);
        params.addAll(extractIds);

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new CategoryTotalDTO(
                        rs.getString("category"),
                        rs.getBigDecimal("total")
                ), params.toArray());
    }




    public List<MonthlyTotalDTO> getMonthlyEvolution(Long userId) {
        String sql = """
        SELECT 
          DATE_FORMAT(date, '%Y-%m') AS month,
          SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
        FROM tb_transactions
        WHERE user_id = ?
        GROUP BY month
        ORDER BY month
    """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new MonthlyTotalDTO(
                        rs.getString("month"),
                        rs.getBigDecimal("total")
                ), userId);
    }

    public List<MonthlyTotalDTO> getMonthlyEvolutionByExtracts(Long userId, List<Long> extractIds) {

        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = String.format("""
        SELECT 
          DATE_FORMAT(date, '%%Y-%%m') AS month,
          SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
        FROM tb_transactions
        WHERE user_id = ?
          AND extract_id IN (%s)
        GROUP BY month
        ORDER BY month
        """, inSql);

        List<Object> params = new ArrayList<>(1 + extractIds.size());
        params.add(userId);
        params.addAll(extractIds);

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new MonthlyTotalDTO(
                        rs.getString("month"),
                        rs.getBigDecimal("total")
                ), params.toArray());
    }


    public List<YearlyTotalDTO> getYearlyEvolution(Long userId) {
        String sql = """
        SELECT 
          YEAR(date) AS year,
          SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
        FROM tb_transactions
        WHERE user_id = ?
        GROUP BY YEAR(date)
        ORDER BY year
    """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new YearlyTotalDTO(
                        rs.getInt("year"),
                        rs.getBigDecimal("total")
                ), userId);
    }

    public List<YearlyTotalDTO> getYearlyEvolutionByExtracts(
            Long userId,
            List<Long> extractIds
    ) {

        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = String.format("""
        SELECT 
          YEAR(date) AS year,
          SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
        FROM tb_transactions
        WHERE user_id = ?
          AND extract_id IN (%s)
        GROUP BY YEAR(date)
        ORDER BY year
        """, inSql);

        List<Object> params = new ArrayList<>(1 + extractIds.size());
        params.add(userId);
        params.addAll(extractIds);

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new YearlyTotalDTO(
                        rs.getInt("year"),
                        rs.getBigDecimal("total")
                ), params.toArray());
    }

    public List<MonthlyTotalDTO> getMonthlyEvolutionByYear(
            Long userId,
            LocalDate start,
            LocalDate end
    ) {
        String sql = """
    SELECT 
      DATE_FORMAT(date, '%Y-%m') AS month,
      SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
    FROM tb_transactions
    WHERE user_id = ?
      AND date >= ?
      AND date < ?
    GROUP BY month
    ORDER BY month
    """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new MonthlyTotalDTO(
                        rs.getString("month"),
                        rs.getBigDecimal("total")
                ), userId, start, end);
    }


    public List<MonthlyTotalDTO> getMonthlyEvolutionByYearAndExtracts(
            Long userId,
            LocalDate start,
            LocalDate end,
            List<Long> extractIds
    ) {
        String inSql = extractIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = String.format("""
    SELECT 
      DATE_FORMAT(date, '%%Y-%%m') AS month,
      SUM(CASE WHEN type = 'OUT' THEN amount ELSE 0 END) AS total
    FROM tb_transactions
    WHERE user_id = ?
      AND date >= ?
      AND date < ?
      AND extract_id IN (%s)
    GROUP BY month
    ORDER BY month
    """, inSql);

        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.add(start);
        params.add(end);
        params.addAll(extractIds);

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new MonthlyTotalDTO(
                        rs.getString("month"),
                        rs.getBigDecimal("total")
                ), params.toArray());
    }



}
