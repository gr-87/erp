package com.erp.sale.mapper;

import com.erp.sale.domain.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售报表Mapper
 */
@Mapper
public interface SaleReportMapper {

    /**
     * 获取销售概览统计
     */
    SaleOverviewVO getOverview(@Param("startDate") LocalDate startDate, 
                               @Param("endDate") LocalDate endDate);

    /**
     * 获取上期销售概览统计（用于环比计算）
     */
    SaleOverviewVO getLastPeriodOverview(@Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);

    /**
     * 获取销售趋势（按日）
     */
    List<SaleTrendVO> getTrendByDay(@Param("startDate") LocalDate startDate, 
                                     @Param("endDate") LocalDate endDate);

    /**
     * 获取销售趋势（按周）
     */
    List<SaleTrendVO> getTrendByWeek(@Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate);

    /**
     * 获取销售趋势（按月）
     */
    List<SaleTrendVO> getTrendByMonth(@Param("startDate") LocalDate startDate, 
                                       @Param("endDate") LocalDate endDate);

    /**
     * 获取销售构成分析（按分类）
     */
    List<SaleCompositionVO> getCompositionByCategory(@Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);

    /**
     * 获取销售构成分析（按客户）
     */
    List<SaleCompositionVO> getCompositionByCustomer(@Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);

    /**
     * 获取商品销售排行（按金额）
     */
    List<GoodsRankingVO> getGoodsRankingByAmount(@Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate, 
                                                  @Param("limit") Integer limit);

    /**
     * 获取商品销售排行（按数量）
     */
    List<GoodsRankingVO> getGoodsRankingByQty(@Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate, 
                                               @Param("limit") Integer limit);

    /**
     * 获取客户销售排行
     */
    List<CustomerRankingVO> getCustomerRanking(@Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate, 
                                                @Param("limit") Integer limit);

    /**
     * 获取销售员业绩统计
     */
    List<SalesmanPerformanceVO> getSalesmanPerformance(@Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate);

    /**
     * 获取订单状态分布
     */
    List<OrderStatusVO> getOrderStatus(@Param("startDate") LocalDate startDate, 
                                        @Param("endDate") LocalDate endDate);
}
