package com.warehouse.enums;

import lombok.Getter;

@Getter
public enum OrderStatusEnum {
    DRAFT(0, "草稿"),
    COMPLETED(1, "已完成");

    private final Integer code;
    private final String desc;

    OrderStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
