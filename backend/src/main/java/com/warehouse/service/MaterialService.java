package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.warehouse.dto.MaterialDTO;
import com.warehouse.entity.Material;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.MaterialMapper;
import com.warehouse.vo.MaterialVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialService extends ServiceImpl<MaterialMapper, Material> {

    public List<MaterialVO> list(String keyword) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Material::getMaterialCode, keyword)
                    .or().like(Material::getMaterialName, keyword));
        }
        wrapper.orderByDesc(Material::getCreateTime);
        List<Material> list = list(wrapper);
        return list.stream().map(this::convertVO).collect(Collectors.toList());
    }

    public MaterialVO getById(Long id) {
        Material material = super.getById(id);
        if (material == null) {
            throw new BusinessException("物资不存在");
        }
        return convertVO(material);
    }

    public MaterialVO getByCode(String materialCode) {
        Material material = getOne(new LambdaQueryWrapper<Material>()
                .eq(Material::getMaterialCode, materialCode));
        if (material == null) {
            throw new BusinessException("物资不存在");
        }
        return convertVO(material);
    }

    public void create(MaterialDTO dto) {
        Material exists = getOne(new LambdaQueryWrapper<Material>()
                .eq(Material::getMaterialCode, dto.getMaterialCode()));
        if (exists != null) {
            throw new BusinessException("物资编码已存在");
        }
        Material material = new Material();
        BeanUtils.copyProperties(dto, material);
        material.setStockQuantity(0);
        save(material);
    }

    public void update(MaterialDTO dto) {
        Material material = super.getById(dto.getId());
        if (material == null) {
            throw new BusinessException("物资不存在");
        }
        if (!material.getMaterialCode().equals(dto.getMaterialCode())) {
            Material exists = getOne(new LambdaQueryWrapper<Material>()
                    .eq(Material::getMaterialCode, dto.getMaterialCode()));
            if (exists != null) {
                throw new BusinessException("物资编码已存在");
            }
        }
        Material update = new Material();
        BeanUtils.copyProperties(dto, update);
        updateById(update);
    }

    public void delete(Long id) {
        Material material = super.getById(id);
        if (material == null) {
            throw new BusinessException("物资不存在");
        }
        if (material.getStockQuantity() > 0) {
            throw new BusinessException("该物资存在库存，无法删除");
        }
        removeById(id);
    }

    private MaterialVO convertVO(Material material) {
        MaterialVO vo = new MaterialVO();
        BeanUtils.copyProperties(material, vo);
        return vo;
    }
}
