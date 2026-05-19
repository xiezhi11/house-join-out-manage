package com.warehouse.vo;

import lombok.Data;

@Data
public class OutboundOrderDetailVO {
    private Long id;
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private Integer quantity;
}
