package com.erp.sale.service;

import com.erp.sale.domain.vo.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售报表服务接口
 */
public interface ISaleReportService {

    /**
     * 获取销售概览统计
     */
    SaleOverviewVO getOverview(LocalDate startDate, LocalDate endDate);

    /**
     * 获取销售趋势
     * @param type day-按日, week-按周, month-按月
     */
    List<SaleTrendVO> getTrend(LocalDate startDate, LocalDate endDate, String type);

    /**
     * 获取销售构成分析
     * @param type category-按分类, customer-按客户
     */
    List<SaleCompositionVO> getComposition(LocalDate startDate, LocalDate endDate, String type);

    /**
     * 获取商品销售排行
     * @param orderBy amount-按金额, qty-按数量
     */
    List<GoodsRankingVO> getGoodsRanking(LocalDate startDate, LocalDate endDate, Integer limit, String orderBy);

    /**
     * 获取客户销售排行
     */
    List<CustomerRankingVO> getCustomerRanking(LocalDate startDate, LocalDate endDate, Integer limit);

    /**
     * 获取销售员业绩统计
     */
    List<SalesmanPerformanceVO> getSalesmanPerformance(LocalDate startDate, LocalDate endDate);

    /**
     * 获取订单状态分布
     */
    List<OrderStatusVO> getOrderStatus(LocalDate startDate, LocalDate endDate);
}
