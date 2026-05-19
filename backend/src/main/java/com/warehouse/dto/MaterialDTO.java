package com.warehouse.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class MaterialDTO {
    private Long id;

    @NotBlank(message = "物资编码不能为空")
    private String materialCode;

    @NotBlank(message = "物资名称不能为空")
    private String materialName;

    private String spec;

    @NotBlank(message = "单位不能为空")
    private String unit;
}
