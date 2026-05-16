package com.erp.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.base.domain.dto.CustomerDTO;
import com.erp.base.domain.dto.CustomerQueryDTO;
import com.erp.base.domain.entity.BaseCustomer;
import com.erp.base.mapper.BaseCustomerMapper;
import com.erp.base.service.ICustomerService;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户服务实现
 */
@Service
public class CustomerServiceImpl implements ICustomerService {

    private final BaseCustomerMapper customerMapper;

    public CustomerServiceImpl(BaseCustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public PageResult<BaseCustomer> queryPage(CustomerQueryDTO query) {
        Page<BaseCustomer> page = new Page<>(query.getPageNum(), query.getPageSize());

        LambdaQueryWrapper<BaseCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getCustomerCode()), BaseCustomer::getCustomerCode, query.getCustomerCode())
               .like(StringUtils.hasText(query.getCustomerName()), BaseCustomer::getCustomerName, query.getCustomerName())
               .eq(query.getCustomerType() != null, BaseCustomer::getCustomerType, query.getCustomerType())
               .eq(query.getLevel() != null, BaseCustomer::getLevel, query.getLevel())
               .eq(query.getStatus() != null, BaseCustomer::getStatus, query.getStatus())
               .eq(query.getSalesmanId() != null, BaseCustomer::getSalesmanId, query.getSalesmanId())
               .orderByDesc(BaseCustomer::getCreateTime);

        Page<BaseCustomer> result = customerMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(),
                query.getPageNum(), query.getPageSize());
    }

    @Override
    public List<BaseCustomer> listAllEnabled() {
        LambdaQueryWrapper<BaseCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseCustomer::getStatus, 1)
               .orderByAsc(BaseCustomer::getCustomerCode);
        return customerMapper.selectList(wrapper);
    }

    @Override
    public BaseCustomer getById(Long id) {
        return customerMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCustomer(CustomerDTO dto) {
        // 生成或校验客户编码
        String customerCode = dto.getCustomerCode();
        if (!StringUtils.hasText(customerCode)) {
            customerCode = generateCustomerCode();
        } else {
            // 校验编码唯一性
            LambdaQueryWrapper<BaseCustomer> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseCustomer::getCustomerCode, customerCode);
            if (customerMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("客户编码已存在");
            }
        }

        BaseCustomer customer = new BaseCustomer();
        BeanUtils.copyProperties(dto, customer);
        customer.setCustomerCode(customerCode);

        // 设置默认值
        if (customer.getCustomerType() == null) {
            customer.setCustomerType(1);
        }
        if (customer.getCreditLimit() == null) {
            customer.setCreditLimit(BigDecimal.ZERO);
        }
        if (customer.getPaymentDays() == null) {
            customer.setPaymentDays(0);
        }
        if (customer.getLevel() == null) {
            customer.setLevel(1);
        }
        if (customer.getStatus() == null) {
            customer.setStatus(1);
        }

        customerMapper.insert(customer);
        return customer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomer(Long id, CustomerDTO dto) {
        BaseCustomer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }

        // 校验编码唯一性
        if (StringUtils.hasText(dto.getCustomerCode()) && !dto.getCustomerCode().equals(customer.getCustomerCode())) {
            LambdaQueryWrapper<BaseCustomer> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BaseCustomer::getCustomerCode, dto.getCustomerCode())
                   .ne(BaseCustomer::getId, id);
            if (customerMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("客户编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, customer);
        customer.setId(id);
        customerMapper.updateById(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        BaseCustomer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }

        // TODO: 检查是否有未完成的销售单据

        customerMapper.deleteById(id);
    }

    /**
     * 生成客户编码
     */
    private String generateCustomerCode() {
        String prefix = "KH";
        LambdaQueryWrapper<BaseCustomer> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(BaseCustomer::getCustomerCode, prefix)
               .orderByDesc(BaseCustomer::getCustomerCode)
               .last("LIMIT 1");
        BaseCustomer lastCustomer = customerMapper.selectOne(wrapper);

        int seq = 1;
        if (lastCustomer != null) {
            String lastCode = lastCustomer.getCustomerCode();
            seq = Integer.parseInt(lastCode.substring(prefix.length())) + 1;
        }

        return prefix + String.format("%03d", seq);
    }
}
