package com.erp.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.entity.BaseGoods;
import com.erp.base.domain.entity.BaseUnit;
import com.erp.base.mapper.BaseGoodsMapper;
import com.erp.base.mapper.BaseUnitMapper;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.framework.security.SecurityUtils;
import com.erp.purchase.domain.dto.PurRequestDTO;
import com.erp.purchase.domain.dto.PurRequestQueryDTO;
import com.erp.purchase.domain.entity.PurRequest;
import com.erp.purchase.domain.entity.PurRequestItem;
import com.erp.purchase.domain.vo.PurRequestDetailVO;
import com.erp.purchase.domain.vo.PurRequestVO;
import com.erp.purchase.mapper.PurRequestItemMapper;
import com.erp.purchase.mapper.PurRequestMapper;
import com.erp.purchase.service.IPurOrderService;
import com.erp.purchase.service.IPurRequestService;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购申请服务实现
 */
@Service
public class PurRequestServiceImpl implements IPurRequestService {

    private final PurRequestMapper requestMapper;
    private final PurRequestItemMapper requestItemMapper;
    private final BaseGoodsMapper goodsMapper;
    private final BaseUnitMapper unitMapper;
    private final IPurOrderService orderService;

    public PurRequestServiceImpl(PurRequestMapper requestMapper,
                                 PurRequestItemMapper requestItemMapper,
                                 BaseGoodsMapper goodsMapper,
                                 BaseUnitMapper unitMapper,
                                 @Lazy IPurOrderService orderService) {
        this.requestMapper = requestMapper;
        this.requestItemMapper = requestItemMapper;
        this.goodsMapper = goodsMapper;
        this.unitMapper = unitMapper;
        this.orderService = orderService;
    }

    @Override
    public PageResult<PurRequestVO> queryPage(PurRequestQueryDTO query) {
        Page<PurRequest> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<PurRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getRequestNo()), PurRequest::getRequestNo, query.getRequestNo())
               .eq(query.getStatus() != null, PurRequest::getStatus, query.getStatus())
               .eq(query.getApplicantId() != null, PurRequest::getApplicantId, query.getApplicantId())
               .ge(query.getStartDate() != null, PurRequest::getRequestDate, query.getStartDate())
               .le(query.getEndDate() != null, PurRequest::getRequestDate, query.getEndDate())
               .orderByDesc(PurRequest::getCreateTime);

        Page<PurRequest> result = requestMapper.selectPage(page, wrapper);
        
        List<PurRequestVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public PurRequestDetailVO getDetailById(Long id) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        return convertToDetailVO(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addRequest(PurRequestDTO dto) {
        PurRequest request = new PurRequest();
        request.setRequestNo(generateRequestNo());
        request.setRequestDate(dto.getRequestDate());
        request.setExpectDate(dto.getExpectDate());
        request.setApplicantId(SecurityUtils.getUserId());
        request.setDeptId(SecurityUtils.getDeptId());
        request.setStatus(0); // 草稿
        request.setRemark(dto.getRemark());
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurRequestDTO.ItemDTO item : dto.getItems()) {
            BigDecimal amount = item.getRequestQty().multiply(
                    item.getReferencePrice() != null ? item.getReferencePrice() : BigDecimal.ZERO);
            totalAmount = totalAmount.add(amount);
        }
        request.setTotalAmount(totalAmount);
        
        requestMapper.insert(request);
        
        // 保存明细
        saveRequestItems(request.getId(), dto.getItems());
        
        return request.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRequest(Long id, PurRequestDTO dto) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的申请可以修改");
        }
        
        request.setRequestDate(dto.getRequestDate());
        request.setExpectDate(dto.getExpectDate());
        request.setRemark(dto.getRemark());
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurRequestDTO.ItemDTO item : dto.getItems()) {
            BigDecimal amount = item.getRequestQty().multiply(
                    item.getReferencePrice() != null ? item.getReferencePrice() : BigDecimal.ZERO);
            totalAmount = totalAmount.add(amount);
        }
        request.setTotalAmount(totalAmount);
        
        requestMapper.updateById(request);
        
        // 删除旧明细，保存新明细
        LambdaQueryWrapper<PurRequestItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurRequestItem::getRequestId, id);
        requestItemMapper.delete(deleteWrapper);
        
        saveRequestItems(id, dto.getItems());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRequest(Long id) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的申请可以删除");
        }
        
        // 删除明细
        LambdaQueryWrapper<PurRequestItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(PurRequestItem::getRequestId, id);
        requestItemMapper.delete(deleteWrapper);
        
        // 删除主表
        requestMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitRequest(Long id) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的申请可以提交");
        }
        
        request.setStatus(1); // 待审核
        requestMapper.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRequest(Long id, Boolean approved, String auditRemark) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (request.getStatus() != 1) {
            throw new BusinessException("只有待审核状态的申请可以审核");
        }
        
        request.setStatus(approved ? 2 : 3); // 已审核/已驳回
        request.setAuditUserId(SecurityUtils.getUserId());
        request.setAuditTime(LocalDateTime.now());
        request.setAuditRemark(auditRemark);
        requestMapper.updateById(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long convertToOrder(Long id, Long supplierId, Long warehouseId, String expectDate) {
        PurRequest request = requestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("采购申请不存在");
        }
        if (request.getStatus() != 2) {
            throw new BusinessException("只有已审核状态的申请可以转订单");
        }
        
        // 获取申请明细
        LambdaQueryWrapper<PurRequestItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurRequestItem::getRequestId, id);
        List<PurRequestItem> items = requestItemMapper.selectList(wrapper);
        
        // 创建订单DTO
        com.erp.purchase.domain.dto.PurOrderDTO orderDTO = new com.erp.purchase.domain.dto.PurOrderDTO();
        orderDTO.setSupplierId(supplierId);
        orderDTO.setOrderDate(LocalDate.now());
        if (StringUtils.hasText(expectDate)) {
            orderDTO.setExpectDate(LocalDate.parse(expectDate));
        } else {
            orderDTO.setExpectDate(request.getExpectDate());
        }
        orderDTO.setWarehouseId(warehouseId);
        orderDTO.setRemark("由采购申请[" + request.getRequestNo() + "]转换");
        
        // 转换明细
        List<com.erp.purchase.domain.dto.PurOrderDTO.ItemDTO> orderItems = new ArrayList<>();
        for (PurRequestItem item : items) {
            com.erp.purchase.domain.dto.PurOrderDTO.ItemDTO orderItem = 
                    new com.erp.purchase.domain.dto.PurOrderDTO.ItemDTO();
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setOrderQty(item.getRequestQty());
            orderItem.setPrice(item.getReferencePrice() != null ? item.getReferencePrice() : BigDecimal.ZERO);
            orderItem.setTaxRate(BigDecimal.ZERO);
            orderItems.add(orderItem);
        }
        orderDTO.setItems(orderItems);
        
        // 创建订单
        Long orderId = orderService.addOrder(orderDTO);
        
        // 更新申请状态
        request.setStatus(4); // 已转订单
        requestMapper.updateById(request);
        
        return orderId;
    }

    /**
     * 生成申请单号
     */
    private String generateRequestNo() {
        String prefix = "CGSQ" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        LambdaQueryWrapper<PurRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(PurRequest::getRequestNo, prefix)
               .orderByDesc(PurRequest::getRequestNo)
               .last("LIMIT 1");
        PurRequest last = requestMapper.selectOne(wrapper);
        
        int seq = 1;
        if (last != null) {
            String lastNo = last.getRequestNo();
            seq = Integer.parseInt(lastNo.substring(prefix.length())) + 1;
        }
        
        return prefix + String.format("%04d", seq);
    }

    /**
     * 保存申请明细
     */
    private void saveRequestItems(Long requestId, List<PurRequestDTO.ItemDTO> items) {
        for (PurRequestDTO.ItemDTO itemDTO : items) {
            BaseGoods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在：" + itemDTO.getGoodsId());
            }
            
            PurRequestItem item = new PurRequestItem();
            item.setRequestId(requestId);
            item.setGoodsId(goods.getId());
            item.setGoodsCode(goods.getGoodsCode());
            item.setGoodsName(goods.getGoodsName());
            item.setSpec(goods.getSpec());
            item.setUnitId(goods.getUnitId());
            
            // 获取单位名称
            if (goods.getUnitId() != null) {
                BaseUnit unit = unitMapper.selectById(goods.getUnitId());
                if (unit != null) {
                    item.setUnitName(unit.getUnitName());
                }
            }
            
            item.setRequestQty(itemDTO.getRequestQty());
            item.setReferencePrice(itemDTO.getReferencePrice() != null ? 
                    itemDTO.getReferencePrice() : goods.getCostPrice());
            item.setAmount(item.getRequestQty().multiply(item.getReferencePrice()));
            item.setRemark(itemDTO.getRemark());
            
            requestItemMapper.insert(item);
        }
    }

    private PurRequestVO convertToVO(PurRequest request) {
        PurRequestVO vo = new PurRequestVO();
        BeanUtils.copyProperties(request, vo);
        vo.setStatusName(getStatusName(request.getStatus()));
        // TODO: 获取申请人、部门、审核人名称
        return vo;
    }

    private PurRequestDetailVO convertToDetailVO(PurRequest request) {
        PurRequestDetailVO vo = new PurRequestDetailVO();
        BeanUtils.copyProperties(request, vo);
        vo.setStatusName(getStatusName(request.getStatus()));
        
        // 获取明细
        LambdaQueryWrapper<PurRequestItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurRequestItem::getRequestId, request.getId());
        List<PurRequestItem> items = requestItemMapper.selectList(wrapper);
        
        vo.setItems(items.stream().map(item -> {
            PurRequestDetailVO.ItemVO itemVO = new PurRequestDetailVO.ItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));
        
        return vo;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审核";
            case 2 -> "已审核";
            case 3 -> "已驳回";
            case 4 -> "已转订单";
            default -> "";
        };
    }
}
