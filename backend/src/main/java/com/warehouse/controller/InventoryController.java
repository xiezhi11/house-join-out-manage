package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.service.MaterialService;
import com.warehouse.vo.MaterialVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private MaterialService materialService;

    @GetMapping("/list")
    public Result<List<MaterialVO>> list(@RequestParam(required = false) String keyword) {
        return Result.success(materialService.list(keyword));
    }
}
