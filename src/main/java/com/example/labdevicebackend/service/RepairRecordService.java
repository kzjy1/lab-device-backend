package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.RepairRecordDTO;
import com.example.labdevicebackend.entity.RepairRecord;

import java.util.List;

/**
 * 维修记录服务接口
 */
public interface RepairRecordService extends IService<RepairRecord> {

    /** 查询某设备的维修记录（按时间倒序） */
    List<RepairRecord> listByEquipment(Long equipmentId);

    /** 新增维修记录（管理员或设备所属实验室教师） */
    void addRecord(Long equipmentId, RepairRecordDTO dto);
}
