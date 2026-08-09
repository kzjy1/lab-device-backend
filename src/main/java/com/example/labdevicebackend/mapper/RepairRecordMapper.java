package com.example.labdevicebackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.labdevicebackend.entity.RepairRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 维修记录 Mapper
 */
@Mapper
public interface RepairRecordMapper extends BaseMapper<RepairRecord> {
}
