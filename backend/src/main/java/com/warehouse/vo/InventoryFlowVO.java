package com.warehouse.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InventoryFlowVO {
    private Long id;
    private String flowNo;
    private String materialCode;
    private String materialName;
    private Integer businessType;
    private String businessTypeDesc;
    private String businessNo;
    private Integer inboundQuantity;
    private Integer outboundQuantity;
    private Integer beforeStock;
    private Integer afterStock;
    private String operator;
    private LocalDateTime operateTime;
}
