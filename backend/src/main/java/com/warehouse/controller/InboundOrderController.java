package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.dto.InboundOrderDTO;
import com.warehouse.service.InboundOrderService;
import com.warehouse.vo.InboundOrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inbound-order")
public class InboundOrderController {

    @Autowired
    private InboundOrderService inboundOrderService;

    @GetMapping("/list")
    public Result<List<InboundOrderVO>> list(@RequestParam(required = false) String keyword) {
        return Result.success(inboundOrderService.list(keyword));
    }

    @GetMapping("/{id}")
    public Result<InboundOrderVO> getById(@PathVariable Long id) {
        return Result.success(inboundOrderService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated InboundOrderDTO dto) {
        inboundOrderService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated InboundOrderDTO dto) {
        inboundOrderService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inboundOrderService.delete(id);
        return Result.success();
    }

    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id) {
        inboundOrderService.confirm(id);
        return Result.success();
    }
}
