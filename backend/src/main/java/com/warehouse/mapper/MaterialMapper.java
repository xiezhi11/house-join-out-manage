package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.Material;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MaterialMapper extends BaseMapper<Material> {

    @Select("SELECT * FROM material WHERE material_code = #{materialCode} AND deleted = 0 FOR UPDATE")
    Material selectByCodeForUpdate(@Param("materialCode") String materialCode);

    @Update("UPDATE material SET stock_quantity = stock_quantity + #{quantity}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE material SET stock_quantity = stock_quantity - #{quantity}, update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND stock_quantity >= #{quantity}")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
