package com.example.labdevicebackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.labdevicebackend.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预约 Mapper
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}
