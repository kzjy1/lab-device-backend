package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.EquipmentDTO;
import com.example.labdevicebackend.entity.Equipment;

import java.time.LocalTime;

/**
 * 设备服务接口
 */
public interface EquipmentService extends IService<Equipment> {

    /** 分页查询设备（名称模糊 + 分类/实验室/状态筛选） */
    IPage<Equipment> pageEquipments(long page, long size, String keyword,
                                    Long categoryId, Long laboratoryId, Integer status);

    /** 设备详情（含分类、实验室信息） */
    Equipment getDetail(Long id);

    /** 新增设备（管理员） */
    void addEquipment(EquipmentDTO dto);

    /** 编辑设备（管理员或该设备所属实验室的负责教师） */
    void updateEquipment(EquipmentDTO dto);

    /** 删除设备（管理员） */
    void deleteEquipment(Long id);

    /** 更新设备状态 */
    void updateStatus(Long id, Integer status);

    /** 设置设备每日可预约时间段 */
    void updateReserveTime(Long id, LocalTime startTime, LocalTime endTime);

    /** 判断当前教师是否为设备所属实验室的负责人 */
    boolean isTeacherOfEquipment(Long equipmentId);
}
