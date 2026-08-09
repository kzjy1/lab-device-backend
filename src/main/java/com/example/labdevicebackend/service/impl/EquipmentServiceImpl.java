package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.EquipmentDTO;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.EquipmentCategory;
import com.example.labdevicebackend.entity.Laboratory;
import com.example.labdevicebackend.mapper.EquipmentCategoryMapper;
import com.example.labdevicebackend.mapper.EquipmentMapper;
import com.example.labdevicebackend.mapper.LaboratoryMapper;
import com.example.labdevicebackend.service.EquipmentService;
import com.example.labdevicebackend.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 设备服务实现
 */
@Service
@RequiredArgsConstructor
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment> implements EquipmentService {

    private final EquipmentCategoryMapper categoryMapper;
    private final LaboratoryMapper laboratoryMapper;

    @Override
    public IPage<Equipment> pageEquipments(long page, long size, String keyword,
                                           Long categoryId, Long laboratoryId, Integer status) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Equipment::getName, keyword.trim());
        }
        wrapper.eq(categoryId != null, Equipment::getCategoryId, categoryId)
                .eq(laboratoryId != null, Equipment::getLaboratoryId, laboratoryId)
                .eq(status != null, Equipment::getStatus, status)
                .orderByDesc(Equipment::getId);
        IPage<Equipment> result = page(new Page<>(page, size), wrapper);
        fillNames(result.getRecords());
        return result;
    }

    @Override
    public Equipment getDetail(Long id) {
        Equipment equipment = getById(id);
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        fillNames(List.of(equipment));
        return equipment;
    }

    @Override
    public void addEquipment(EquipmentDTO dto) {
        checkRelation(dto.getCategoryId(), dto.getLaboratoryId());
        checkReserveTime(dto.getReserveStartTime(), dto.getReserveEndTime());
        Equipment equipment = new Equipment();
        copyFromDto(equipment, dto);
        if (equipment.getStatus() == null) {
            equipment.setStatus(0);
        }
        save(equipment);
    }

    @Override
    public void updateEquipment(EquipmentDTO dto) {
        Equipment equipment = getById(dto.getId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        // 教师只能编辑自己实验室的设备
        if (RoleConstants.TEACHER == UserContext.getRole() && !isTeacherOfEquipment(equipment.getId())) {
            throw new BusinessException(403, "无权修改其他实验室的设备");
        }
        checkRelation(dto.getCategoryId(), dto.getLaboratoryId());
        checkReserveTime(dto.getReserveStartTime(), dto.getReserveEndTime());
        copyFromDto(equipment, dto);
        updateById(equipment);
    }

    @Override
    public void deleteEquipment(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("设备不存在");
        }
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || status < 0 || status > 3) {
            throw new BusinessException("状态取值只能为0-3");
        }
        Equipment equipment = getById(id);
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (RoleConstants.TEACHER == UserContext.getRole() && !isTeacherOfEquipment(id)) {
            throw new BusinessException(403, "无权修改其他实验室的设备状态");
        }
        equipment.setStatus(status);
        updateById(equipment);
    }

    @Override
    public void updateReserveTime(Long id, LocalTime startTime, LocalTime endTime) {
        Equipment equipment = getById(id);
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (RoleConstants.TEACHER == UserContext.getRole() && !isTeacherOfEquipment(id)) {
            throw new BusinessException(403, "无权设置其他实验室设备的可预约时间");
        }
        checkReserveTime(startTime, endTime);
        equipment.setReserveStartTime(startTime);
        equipment.setReserveEndTime(endTime);
        updateById(equipment);
    }

    @Override
    public boolean isTeacherOfEquipment(Long equipmentId) {
        Equipment equipment = getById(equipmentId);
        if (equipment == null || equipment.getLaboratoryId() == null) {
            return false;
        }
        Laboratory laboratory = laboratoryMapper.selectById(equipment.getLaboratoryId());
        return laboratory != null && UserContext.getUserId().equals(laboratory.getTeacherId());
    }

    /**
     * 校验分类与实验室存在
     */
    private void checkRelation(Long categoryId, Long laboratoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException("设备分类不存在");
        }
        if (laboratoryMapper.selectById(laboratoryId) == null) {
            throw new BusinessException("所属实验室不存在");
        }
    }

    /**
     * 校验可预约时间段合法性
     */
    private void checkReserveTime(LocalTime start, LocalTime end) {
        if (start != null && end != null && !start.isBefore(end)) {
            throw new BusinessException("可预约开始时间必须早于结束时间");
        }
    }

    private void copyFromDto(Equipment equipment, EquipmentDTO dto) {
        equipment.setName(dto.getName().trim());
        equipment.setCategoryId(dto.getCategoryId());
        equipment.setLaboratoryId(dto.getLaboratoryId());
        equipment.setNumber(dto.getNumber());
        equipment.setDescription(dto.getDescription());
        equipment.setReserveStartTime(dto.getReserveStartTime());
        equipment.setReserveEndTime(dto.getReserveEndTime());
        if (dto.getStatus() != null) {
            equipment.setStatus(dto.getStatus());
        }
    }

    /**
     * 批量填充分类名称、实验室名称与位置
     */
    private void fillNames(List<Equipment> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> categoryIds = list.stream().map(Equipment::getCategoryId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Set<Long> laboratoryIds = list.stream().map(Equipment::getLaboratoryId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());

        Map<Long, String> categoryNameMap = categoryIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(EquipmentCategory::getId, EquipmentCategory::getCategoryName));
        Map<Long, Laboratory> labMap = laboratoryIds.isEmpty() ? Map.of()
                : laboratoryMapper.selectBatchIds(laboratoryIds).stream()
                .collect(Collectors.toMap(Laboratory::getId, l -> l));

        list.forEach(e -> {
            if (e.getCategoryId() != null) {
                e.setCategoryName(categoryNameMap.get(e.getCategoryId()));
            }
            Laboratory lab = e.getLaboratoryId() == null ? null : labMap.get(e.getLaboratoryId());
            if (lab != null) {
                e.setLaboratoryName(lab.getLaboratoryName());
                e.setLaboratoryLocation(lab.getLocation());
            }
        });
    }
}
