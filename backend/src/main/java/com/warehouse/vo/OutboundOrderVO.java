package com.warehouse.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OutboundOrderVO {
    private Long id;
    private String orderNo;
    private Integer status;
    private String statusDesc;
    private String operator;
    private LocalDateTime operateTime;
    private String remark;
    private LocalDateTime createTime;
    private List<OutboundOrderDetailVO> details;
}
