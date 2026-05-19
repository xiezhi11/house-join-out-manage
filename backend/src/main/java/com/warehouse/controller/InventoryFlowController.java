package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.service.InventoryFlowService;
import com.warehouse.vo.InventoryFlowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory-flow")
public class InventoryFlowController {

    @Autowired
    private InventoryFlowService inventoryFlowService;

    @GetMapping("/list")
    public Result<List<InventoryFlowVO>> list(@RequestParam(required = false) String materialCode) {
        return Result.success(inventoryFlowService.list(materialCode));
    }
}
