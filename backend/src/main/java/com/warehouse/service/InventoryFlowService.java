package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.entity.InventoryFlow;
import com.warehouse.enums.BusinessTypeEnum;
import com.warehouse.mapper.InventoryFlowMapper;
import com.warehouse.vo.InventoryFlowVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryFlowService extends ServiceImpl<InventoryFlowMapper, InventoryFlow> {

    public List<InventoryFlowVO> list(String materialCode) {
        LambdaQueryWrapper<InventoryFlow> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialCode)) {
            wrapper.eq(InventoryFlow::getMaterialCode, materialCode);
        }
        wrapper.orderByDesc(InventoryFlow::getOperateTime);
        List<InventoryFlow> list = list(wrapper);
        return list.stream().map(this::convertVO).collect(Collectors.toList());
    }

    private InventoryFlowVO convertVO(InventoryFlow flow) {
        InventoryFlowVO vo = new InventoryFlowVO();
        BeanUtils.copyProperties(flow, vo);
        vo.setBusinessTypeDesc(BusinessTypeEnum.INBOUND.getCode().equals(flow.getBusinessType())
                ? BusinessTypeEnum.INBOUND.getDesc() : BusinessTypeEnum.OUTBOUND.getDesc());
        return vo;
    }
}
