package com.example.labdevicebackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.labdevicebackend.entity.Equipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 设备 Mapper
 */
@Mapper
public interface EquipmentMapper extends BaseMapper<Equipment> {

    /**
     * 悲观锁查询设备：预约提交时对设备行加锁，
     * 串行化同一设备的并发预约，防止超卖/冲突漏判
     */
    @Select("SELECT * FROM equipment WHERE id = #{id} FOR UPDATE")
    Equipment selectByIdForUpdate(@Param("id") Long id);
}
