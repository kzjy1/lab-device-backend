package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.RepairRecordDTO;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.RepairRecord;
import com.example.labdevicebackend.mapper.RepairRecordMapper;
import com.example.labdevicebackend.service.EquipmentService;
import com.example.labdevicebackend.service.RepairRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 维修记录服务实现
 */
@Service
@RequiredArgsConstructor
public class RepairRecordServiceImpl extends ServiceImpl<RepairRecordMapper, RepairRecord>
        implements RepairRecordService {

    private final EquipmentService equipmentService;

    @Override
    public List<RepairRecord> listByEquipment(Long equipmentId) {
        Equipment equipment = equipmentService.getById(equipmentId);
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        List<RepairRecord> records = list(new LambdaQueryWrapper<RepairRecord>()
                .eq(RepairRecord::getEquipmentId, equipmentId)
                .orderByDesc(RepairRecord::getRepairTime));
        records.forEach(r -> r.setEquipmentName(equipment.getName()));
        return records;
    }

    @Override
    public void addRecord(Long equipmentId, RepairRecordDTO dto) {
        Equipment equipment = equipmentService.getById(equipmentId);
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        // 教师只能为自己实验室的设备登记维修记录
        if (RoleConstants.TEACHER == com.example.labdevicebackend.utils.UserContext.getRole()
                && !equipmentService.isTeacherOfEquipment(equipmentId)) {
            throw new BusinessException(403, "无权登记其他实验室设备的维修记录");
        }
        RepairRecord record = new RepairRecord();
        record.setEquipmentId(equipmentId);
        record.setContent(dto.getContent().trim());
        record.setRepairTime(dto.getRepairTime() == null ? LocalDateTime.now() : dto.getRepairTime());
        save(record);
    }
}
