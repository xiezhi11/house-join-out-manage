package com.warehouse.vo;

import lombok.Data;

@Data
public class InboundOrderDetailVO {
    private Long id;
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private Integer quantity;
}
