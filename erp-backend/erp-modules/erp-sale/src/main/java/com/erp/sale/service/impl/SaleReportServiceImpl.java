package com.erp.sale.service.impl;

import com.erp.sale.domain.vo.*;
import com.erp.sale.mapper.SaleReportMapper;
import com.erp.sale.service.ISaleReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售报表服务实现
 */
@Service
@RequiredArgsConstructor
public class SaleReportServiceImpl implements ISaleReportService {

    private final SaleReportMapper reportMapper;

    @Override
    public SaleOverviewVO getOverview(LocalDate startDate, LocalDate endDate) {
        SaleOverviewVO overview = reportMapper.getOverview(startDate, endDate);
        
        if (overview == null) {
            return new SaleOverviewVO();
        }
        
        // 计算环比数据
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDate lastStartDate = startDate.minusDays(days);
        LocalDate lastEndDate = endDate.minusDays(days);
        SaleOverviewVO lastOverview = reportMapper.getLastPeriodOverview(lastStartDate, lastEndDate);
        
        if (lastOverview != null) {
            SaleOverviewVO.CompareData compareData = new SaleOverviewVO.CompareData();
            
            // 计算销售额环比
            if (lastOverview.getTotalAmount() != null && lastOverview.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal rate = overview.getTotalAmount()
                    .subtract(lastOverview.getTotalAmount())
                    .divide(lastOverview.getTotalAmount(), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
                compareData.setTotalAmountRate(rate);
            }
            
            // 计算订单数环比
            if (lastOverview.getOrderCount() != null && lastOverview.getOrderCount() > 0) {
                BigDecimal rate = new BigDecimal(overview.getOrderCount() - lastOverview.getOrderCount())
                    .divide(new BigDecimal(lastOverview.getOrderCount()), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
                compareData.setOrderCountRate(rate);
            }
            
            // 计算客单价环比
            if (lastOverview.getAvgOrderAmount() != null && lastOverview.getAvgOrderAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal rate = overview.getAvgOrderAmount()
                    .subtract(lastOverview.getAvgOrderAmount())
                    .divide(lastOverview.getAvgOrderAmount(), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
                compareData.setAvgOrderAmountRate(rate);
            }
            
            overview.setCompareData(compareData);
        }
        
        return overview;
    }

    @Override
    public List<SaleTrendVO> getTrend(LocalDate startDate, LocalDate endDate, String type) {
        switch (type.toLowerCase()) {
            case "week":
                return reportMapper.getTrendByWeek(startDate, endDate);
            case "month":
                return reportMapper.getTrendByMonth(startDate, endDate);
            case "day":
            default:
                return reportMapper.getTrendByDay(startDate, endDate);
        }
    }

    @Override
    public List<SaleCompositionVO> getComposition(LocalDate startDate, LocalDate endDate, String type) {
        if ("customer".equalsIgnoreCase(type)) {
            return reportMapper.getCompositionByCustomer(startDate, endDate);
        }
        return reportMapper.getCompositionByCategory(startDate, endDate);
    }

    @Override
    public List<GoodsRankingVO> getGoodsRanking(LocalDate startDate, LocalDate endDate, Integer limit, String orderBy) {
        if ("qty".equalsIgnoreCase(orderBy)) {
            return reportMapper.getGoodsRankingByQty(startDate, endDate, limit);
        }
        return reportMapper.getGoodsRankingByAmount(startDate, endDate, limit);
    }

    @Override
    public List<CustomerRankingVO> getCustomerRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        return reportMapper.getCustomerRanking(startDate, endDate, limit);
    }

    @Override
    public List<SalesmanPerformanceVO> getSalesmanPerformance(LocalDate startDate, LocalDate endDate) {
        return reportMapper.getSalesmanPerformance(startDate, endDate);
    }

    @Override
    public List<OrderStatusVO> getOrderStatus(LocalDate startDate, LocalDate endDate) {
        return reportMapper.getOrderStatus(startDate, endDate);
    }
}
