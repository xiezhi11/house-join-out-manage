package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.dto.InboundOrderDTO;
import com.warehouse.dto.InboundOrderDetailDTO;
import com.warehouse.entity.InboundOrder;
import com.warehouse.entity.InboundOrderDetail;
import com.warehouse.entity.InventoryFlow;
import com.warehouse.entity.Material;
import com.warehouse.enums.BusinessTypeEnum;
import com.warehouse.enums.OrderStatusEnum;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.InboundOrderDetailMapper;
import com.warehouse.mapper.InboundOrderMapper;
import com.warehouse.mapper.InventoryFlowMapper;
import com.warehouse.mapper.MaterialMapper;
import com.warehouse.vo.InboundOrderDetailVO;
import com.warehouse.vo.InboundOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InboundOrderService extends ServiceImpl<InboundOrderMapper, InboundOrder> {

    @Autowired
    private InboundOrderDetailMapper detailMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private InventoryFlowMapper flowMapper;

    public List<InboundOrderVO> list(String keyword) {
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(InboundOrder::getOrderNo, keyword);
        }
        wrapper.orderByDesc(InboundOrder::getCreateTime);
        List<InboundOrder> list = list(wrapper);
        return list.stream().map(this::convertVO).collect(Collectors.toList());
    }

    public InboundOrderVO getById(Long id) {
        InboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        return convertVO(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(InboundOrderDTO dto) {
        String orderNo = generateOrderNo();
        InboundOrder order = new InboundOrder();
        order.setOrderNo(orderNo);
        order.setStatus(OrderStatusEnum.DRAFT.getCode());
        order.setOperator(dto.getOperator());
        order.setRemark(dto.getRemark());
        save(order);

        saveDetails(order.getId(), dto.getDetails());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(InboundOrderDTO dto) {
        InboundOrder order = super.getById(dto.getId());
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可修改");
        }
        order.setOperator(dto.getOperator());
        order.setRemark(dto.getRemark());
        updateById(order);

        detailMapper.delete(new LambdaQueryWrapper<InboundOrderDetail>()
                .eq(InboundOrderDetail::getOrderId, order.getId()));

        saveDetails(order.getId(), dto.getDetails());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        InboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可删除");
        }
        removeById(id);
        detailMapper.delete(new LambdaQueryWrapper<InboundOrderDetail>()
                .eq(InboundOrderDetail::getOrderId, id));
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        InboundOrder order = super.getById(id);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())) {
            throw new BusinessException("仅草稿状态可确认");
        }

        List<InboundOrderDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getOrderId, id));

        LocalDateTime now = LocalDateTime.now();
        for (InboundOrderDetail detail : details) {
            Material material = materialMapper.selectByCodeForUpdate(detail.getMaterialCode());
            if (material == null) {
                throw new BusinessException("物资不存在：" + detail.getMaterialCode());
            }

            int beforeStock = material.getStockQuantity();
            materialMapper.increaseStock(material.getId(), detail.getQuantity());
            int afterStock = beforeStock + detail.getQuantity();

            InventoryFlow flow = new InventoryFlow();
            flow.setFlowNo(generateFlowNo());
            flow.setMaterialCode(material.getMaterialCode());
            flow.setMaterialName(material.getMaterialName());
            flow.setBusinessType(BusinessTypeEnum.INBOUND.getCode());
            flow.setBusinessNo(order.getOrderNo());
            flow.setInboundQuantity(detail.getQuantity());
            flow.setOutboundQuantity(0);
            flow.setBeforeStock(beforeStock);
            flow.setAfterStock(afterStock);
            flow.setOperator(order.getOperator());
            flow.setOperateTime(now);
            flowMapper.insert(flow);
        }

        order.setStatus(OrderStatusEnum.COMPLETED.getCode());
        order.setOperateTime(now);
        updateById(order);
    }

    private void saveDetails(Long orderId, List<InboundOrderDetailDTO> detailDTOs) {
        for (InboundOrderDetailDTO detailDTO : detailDTOs) {
            Material material = materialMapper.selectOne(
                    new LambdaQueryWrapper<Material>()
                            .eq(Material::getMaterialCode, detailDTO.getMaterialCode()));
            if (material == null) {
                throw new BusinessException("物资不存在：" + detailDTO.getMaterialCode());
            }

            InboundOrderDetail detail = new InboundOrderDetail();
            detail.setOrderId(orderId);
            detail.setMaterialCode(material.getMaterialCode());
            detail.setMaterialName(material.getMaterialName());
            detail.setSpec(material.getSpec());
            detail.setUnit(material.getUnit());
            detail.setQuantity(detailDTO.getQuantity());
            detailMapper.insert(detail);
        }
    }

    private InboundOrderVO convertVO(InboundOrder order) {
        InboundOrderVO vo = new InboundOrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusDesc(OrderStatusEnum.DRAFT.getCode().equals(order.getStatus())
                ? OrderStatusEnum.DRAFT.getDesc() : OrderStatusEnum.COMPLETED.getDesc());

        List<InboundOrderDetail> details = detailMapper.selectList(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getOrderId, order.getId()));
        List<InboundOrderDetailVO> detailVOs = details.stream().map(d -> {
            InboundOrderDetailVO dvo = new InboundOrderDetailVO();
            BeanUtils.copyProperties(d, dvo);
            return dvo;
        }).collect(Collectors.toList());
        vo.setDetails(detailVOs);
        return vo;
    }

    private String generateOrderNo() {
        return "RK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private String generateFlowNo() {
        return "FL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
