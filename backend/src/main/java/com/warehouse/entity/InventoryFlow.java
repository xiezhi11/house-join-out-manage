package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("inventory_flow")
public class InventoryFlow {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String flowNo;

    private String materialCode;

    private String materialName;

    private Integer businessType;

    private String businessNo;

    private Integer inboundQuantity;

    private Integer outboundQuantity;

    private Integer beforeStock;

    private Integer afterStock;

    private String operator;

    private LocalDateTime operateTime;

    private LocalDateTime createTime;
}
