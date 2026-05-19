package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.dto.MaterialDTO;
import com.warehouse.service.MaterialService;
import com.warehouse.vo.MaterialVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping("/list")
    public Result<List<MaterialVO>> list(@RequestParam(required = false) String keyword) {
        return Result.success(materialService.list(keyword));
    }

    @GetMapping("/{id}")
    public Result<MaterialVO> getById(@PathVariable Long id) {
        return Result.success(materialService.getById(id));
    }

    @GetMapping("/code/{materialCode}")
    public Result<MaterialVO> getByCode(@PathVariable String materialCode) {
        return Result.success(materialService.getByCode(materialCode));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated MaterialDTO dto) {
        materialService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated MaterialDTO dto) {
        materialService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        materialService.delete(id);
        return Result.success();
    }
}
