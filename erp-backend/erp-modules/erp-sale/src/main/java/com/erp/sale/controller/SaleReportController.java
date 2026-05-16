package com.erp.sale.controller;

import com.erp.common.result.R;
import com.erp.sale.domain.vo.*;
import com.erp.sale.service.ISaleReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售报表控制器
 */
@Tag(name = "销售报表")
@RestController
@RequestMapping("/api/v1/sale/report")
@RequiredArgsConstructor
public class SaleReportController {

    private final ISaleReportService reportService;

    @Operation(summary = "获取销售概览统计")
    @GetMapping("/overview")
    public R<SaleOverviewVO> getOverview(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return R.ok(reportService.getOverview(startDate, endDate));
    }

    @Operation(summary = "获取销售趋势")
    @GetMapping("/trend")
    public R<List<SaleTrendVO>> getTrend(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "day") String type) {
        return R.ok(reportService.getTrend(startDate, endDate, type));
    }

    @Operation(summary = "获取销售构成分析")
    @GetMapping("/composition")
    public R<List<SaleCompositionVO>> getComposition(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "category") String type) {
        return R.ok(reportService.getComposition(startDate, endDate, type));
    }

    @Operation(summary = "获取商品销售排行")
    @GetMapping("/goods-ranking")
    public R<List<GoodsRankingVO>> getGoodsRanking(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "amount") String orderBy) {
        return R.ok(reportService.getGoodsRanking(startDate, endDate, limit, orderBy));
    }

    @Operation(summary = "获取客户销售排行")
    @GetMapping("/customer-ranking")
    public R<List<CustomerRankingVO>> getCustomerRanking(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(reportService.getCustomerRanking(startDate, endDate, limit));
    }

    @Operation(summary = "获取销售员业绩统计")
    @GetMapping("/salesman-performance")
    public R<List<SalesmanPerformanceVO>> getSalesmanPerformance(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return R.ok(reportService.getSalesmanPerformance(startDate, endDate));
    }

    @Operation(summary = "获取订单状态分布")
    @GetMapping("/order-status")
    public R<List<OrderStatusVO>> getOrderStatus(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return R.ok(reportService.getOrderStatus(startDate, endDate));
    }
}
