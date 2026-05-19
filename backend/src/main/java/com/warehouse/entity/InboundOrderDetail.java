package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("inbound_order_detail")
public class InboundOrderDetail {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;

    private String materialCode;

    private String materialName;

    private String spec;

    private String unit;

    private Integer quantity;

    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
