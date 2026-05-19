package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.dto.OutboundOrderDTO;
import com.warehouse.service.OutboundOrderService;
import com.warehouse.vo.OutboundOrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/outbound-order")
public class OutboundOrderController {

    @Autowired
    private OutboundOrderService outboundOrderService;

    @GetMapping("/list")
    public Result<List<OutboundOrderVO>> list(@RequestParam(required = false) String keyword) {
        return Result.success(outboundOrderService.list(keyword));
    }

    @GetMapping("/{id}")
    public Result<OutboundOrderVO> getById(@PathVariable Long id) {
        return Result.success(outboundOrderService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated OutboundOrderDTO dto) {
        outboundOrderService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated OutboundOrderDTO dto) {
        outboundOrderService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        outboundOrderService.delete(id);
        return Result.success();
    }

    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id) {
        outboundOrderService.confirm(id);
        return Result.success();
    }
}
