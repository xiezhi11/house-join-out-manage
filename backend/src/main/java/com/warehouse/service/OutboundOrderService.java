package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.dto.OutboundOrderDTO;
import com.warehouse.dto.OutboundOrderDetailDTO;
import com.warehouse.entity.InventoryFlow;
import com.warehouse.entity.Material;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.entity.OutboundOrderDetail;
import com.warehouse.enums.BusinessTypeEnum;
import com.warehouse.enums.OrderStatusEnum;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.InventoryFlowMapper;
import com.warehouse.mapper.MaterialMapper;
import com.warehouse.mapper.OutboundOrderDetailMapper;
import com.warehouse.mapper.OutboundOrderMapper;
import com.warehouse.vo.OutboundOrderDetailVO;
import com.warehouse.vo.OutboundOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OutboundOrderService extends ServiceImpl<OutboundOrderMapper, OutboundOrder> {

    @Autowired
    private OutboundOrderDetailMapper detailMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private InventoryFlowMapper flowMapper;

    public List<OutboundOrderVO> list(String keyword) {
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(OutboundOrder::getOrderNo, keyword);
        }
        wrapper.orderByDesc(OutboundOrder::getCreateTime);
        List<OutboundOrder> list = list(wrapper);
        return list.stream().map(this::convertVO).collect(Collectors.toList());
    }

    public OutboundOrderVO getById(Long id) {
        OutboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        return convertVO(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(OutboundOrderDTO dto) {
        String orderNo = generateOrderNo();
        OutboundOrder order = new OutboundOrder();
        order.setOrderNo(orderNo);
        order.setStatus(OrderStatusEnum.DRAFT.getCode());
        order.setOperator(dto.getOperator());
        order.setRemark(dto.getRemark());
        save(order);

        saveDetails(order.getId(), dto.getDetails());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(OutboundOrderDTO dto) {
        OutboundOrder order = super.getById(dto.getId());
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可修改");
        }
        order.setOperator(dto.getOperator());
        order.setRemark(dto.getRemark());
        updateById(order);

        detailMapper.delete(new LambdaQueryWrapper<OutboundOrderDetail>()
                .eq(OutboundOrderDetail::getOrderId, order.getId()));

        saveDetails(order.getId(), dto.getDetails());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        OutboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可删除");
        }
        removeById(id);
        detailMapper.delete(new LambdaQueryWrapper<OutboundOrderDetail>()
                .eq(OutboundOrderDetail::getOrderId, id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        OutboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可确认");
        }

        List<OutboundOrderDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getOrderId, id));

        Map<String, Integer> materialQuantityMap = new HashMap<>();
        for (OutboundOrderDetail detail : details) {
            materialQuantityMap.merge(detail.getMaterialCode(), detail.getQuantity(), Integer::sum);
        }

        List<String> materialCodes = new ArrayList<>(materialQuantityMap.keySet());
        Collections.sort(materialCodes);

        LocalDateTime now = LocalDateTime.now();
        for (String materialCode : materialCodes) {
            Material material = materialMapper.selectByCodeForUpdate(materialCode);
            if (material == null) {
                throw new BusinessException("物资不存在：" + materialCode);
            }

            Integer totalQuantity = materialQuantityMap.get(materialCode);
            if (material.getStockQuantity() < totalQuantity) {
                throw new BusinessException("物资库存不足：" + material.getMaterialName()
                        + "，当前库存：" + material.getStockQuantity()
                        + "，需要：" + totalQuantity);
            }

            int beforeStock = material.getStockQuantity();
            int updateCount = materialMapper.decreaseStock(material.getId(), totalQuantity);
            if (updateCount == 0) {
                throw new BusinessException("物资库存不足：" + material.getMaterialName());
            }
            int afterStock = beforeStock - totalQuantity;

            List<OutboundOrderDetail> materialDetails = details.stream()
                    .filter(d -> d.getMaterialCode().equals(materialCode))
                    .collect(Collectors.toList());

            for (OutboundOrderDetail detail : materialDetails) {
                InventoryFlow flow = new InventoryFlow();
                flow.setFlowNo(generateFlowNo());
                flow.setMaterialCode(material.getMaterialCode());
                flow.setMaterialName(material.getMaterialName());
                flow.setBusinessType(BusinessTypeEnum.OUTBOUND.getCode());
                flow.setBusinessNo(order.getOrderNo());
                flow.setInboundQuantity(0);
                flow.setOutboundQuantity(detail.getQuantity());
                flow.setBeforeStock(beforeStock);
                flow.setAfterStock(afterStock);
                flow.setOperator(order.getOperator());
                flow.setOperateTime(now);
                flowMapper.insert(flow);

                beforeStock = afterStock;
            }
        }

        order.setStatus(OrderStatusEnum.COMPLETED.getCode());
        order.setOperateTime(now);
        updateById(order);
    }

    private void saveDetails(Long orderId, List<OutboundOrderDetailDTO> detailDTOs) {
        for (OutboundOrderDetailDTO detailDTO : detailDTOs) {
            Material material = materialMapper.selectOne(
                    new LambdaQueryWrapper<Material>()
                            .eq(Material::getMaterialCode, detailDTO.getMaterialCode()));
            if (material == null) {
                throw new BusinessException("物资不存在：" + detailDTO.getMaterialCode());
            }

            OutboundOrderDetail detail = new OutboundOrderDetail();
            detail.setOrderId(orderId);
            detail.setMaterialCode(material.getMaterialCode());
            detail.setMaterialName(material.getMaterialName());
            detail.setSpec(material.getSpec());
            detail.setUnit(material.getUnit());
            detail.setQuantity(detailDTO.getQuantity());
            detailMapper.insert(detail);
        }
    }

    private OutboundOrderVO convertVO(OutboundOrder order) {
        OutboundOrderVO vo = new OutboundOrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusDesc(OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())
                ? OrderStatusEnum.DRAFT.getDesc() : OrderStatusEnum.COMPLETED.getDesc());

        List<OutboundOrderDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getOrderId, order.getId()));
        List<OutboundOrderDetailVO> detailVOs = details.stream().map(d -> {
            OutboundOrderDetailVO dvo = new OutboundOrderDetailVO();
            BeanUtils.copyProperties(d, dvo);
            return dvo;
        }).collect(Collectors.toList());
        vo.setDetails(detailVOs);
        return vo;
    }

    private String generateOrderNo() {
        return "CK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private String generateFlowNo() {
        return "FL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
