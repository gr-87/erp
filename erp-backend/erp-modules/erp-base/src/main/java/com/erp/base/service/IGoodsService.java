package com.erp.base.service;

import com.erp.base.domain.dto.GoodsDTO;
import com.erp.base.domain.dto.GoodsQueryDTO;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.vo.GoodsDetailVO;
import com.erp.common.result.PageResult;

import java.util.List;

/**
 * 商品服务接口
 */
public interface IGoodsService {

    /**
     * 分页查询商品
     */
    PageResult<BaseGoods> queryPage(GoodsQueryDTO query);

    /**
     * 获取所有启用的商品
     */
    List<GoodsDetailVO> listAllEnabled();

    /**
     * 获取商品详情
     */
    GoodsDetailVO getDetailById(Long id);

    /**
     * 根据条码查询商品
     */
    GoodsDetailVO getByBarcode(String barcode);

    /**
     * 新增商品
     */
    Long addGoods(GoodsDTO dto);

    /**
     * 修改商品
     */
    void updateGoods(Long id, GoodsDTO dto);

    /**
     * 删除商品
     */
    void deleteGoods(Long id);

    /**
     * 批量修改商品状态
     */
    void batchUpdateStatus(List<Long> ids, Integer status);
}
