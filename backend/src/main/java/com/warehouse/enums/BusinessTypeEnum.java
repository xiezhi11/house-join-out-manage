package com.warehouse.enums;

import lombok.Getter;

@Getter
public enum BusinessTypeEnum {
    INBOUND(1, "入库"),
    OUTBOUND(2, "出库");

    private final Integer code;
    private final String desc;

    BusinessTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
