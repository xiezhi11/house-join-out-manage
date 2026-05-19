package com.warehouse.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OutboundOrderDetailDTO {
    private Long id;

    @NotBlank(message = "物资编码不能为空")
    private String materialCode;

    private String materialName;

    private String spec;

    private String unit;

    @NotNull(message = "出库数量不能为空")
    @Min(value = 1, message = "出库数量必须大于0")
    private Integer quantity;
}
