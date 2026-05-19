package com.warehouse.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class OutboundOrderDTO {
    private Long id;

    private String orderNo;

    @NotBlank(message = "操作人不能为空")
    private String operator;

    private String remark;

    @Valid
    @NotEmpty(message = "出库明细不能为空")
    private List<OutboundOrderDetailDTO> details;
}
