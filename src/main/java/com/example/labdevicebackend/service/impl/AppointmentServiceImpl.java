package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.AppointmentDTO;
import com.example.labdevicebackend.dto.ReviewDTO;
import com.example.labdevicebackend.entity.Appointment;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.Laboratory;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.mapper.AppointmentMapper;
import com.example.labdevicebackend.mapper.EquipmentMapper;
import com.example.labdevicebackend.mapper.LaboratoryMapper;
import com.example.labdevicebackend.mapper.UserMapper;
import com.example.labdevicebackend.service.AppointmentService;
import com.example.labdevicebackend.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 预约服务实现
 */
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment>
        implements AppointmentService {

    private final EquipmentMapper equipmentMapper;
    private final LaboratoryMapper laboratoryMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(AppointmentDTO dto) {
        // 1. 悲观锁锁定设备行，串行化同一设备的并发预约
        Equipment equipment = equipmentMapper.selectByIdForUpdate(dto.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        // 2. 设备状态校验：仅空闲设备可预约
        if (equipment.getStatus() == null || equipment.getStatus() != 0) {
            throw new BusinessException("该设备当前不可预约（使用中/维修中/已报废）");
        }
        // 3. 时间合法性校验
        LocalDateTime now = LocalDateTime.now();
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (!dto.getEndTime().isAfter(now)) {
            throw new BusinessException("预约时间不能早于当前时间");
        }
        // 4. 可预约时段校验（教师设置的每日开放时间）
        if (equipment.getReserveStartTime() != null
                && dto.getStartTime().toLocalTime().isBefore(equipment.getReserveStartTime())) {
            throw new BusinessException("该设备每日 " + equipment.getReserveStartTime() + " 之后才可预约");
        }
        if (equipment.getReserveEndTime() != null
                && dto.getEndTime().toLocalTime().isAfter(equipment.getReserveEndTime())) {
            throw new BusinessException("该设备每日 " + equipment.getReserveEndTime() + " 之前须结束使用");
        }
        // 5. 冲突检测：与"待审核/审核通过"的预约时间段重叠即视为重复预约
        Long conflict = baseMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getEquipmentId, dto.getEquipmentId())
                .in(Appointment::getStatus, 0, 1)
                .lt(Appointment::getStartTime, dto.getEndTime())
                .gt(Appointment::getEndTime, dto.getStartTime()));
        if (conflict != null && conflict > 0) {
            throw new BusinessException("该时间段已被预约，请更换时间");
        }
        // 6. 生成预约单（状态：待审核）
        Appointment appointment = new Appointment();
        appointment.setUserId(UserContext.getUserId());
        appointment.setEquipmentId(dto.getEquipmentId());
        appointment.setStartTime(dto.getStartTime());
        appointment.setEndTime(dto.getEndTime());
        appointment.setStatus(0);
        appointment.setRemark(dto.getRemark());
        appointment.setCreateTime(now);
        save(appointment);
    }

    @Override
    public IPage<Appointment> pageMyAppointments(long page, long size, Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, UserContext.getUserId())
                .eq(status != null, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime);
        IPage<Appointment> result = page(new Page<>(page, size), wrapper);
        fillNames(result.getRecords());
        return result;
    }

    @Override
    public void cancel(Long id) {
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        // 越权防护：只能取消自己的预约
        if (!appointment.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "无权取消他人的预约");
        }
        if (appointment.getStatus() != 0) {
            throw new BusinessException("仅待审核状态的预约可以取消");
        }
        appointment.setStatus(3);
        updateById(appointment);
    }

    @Override
    public IPage<Appointment> pageForTeacher(long page, long size, Integer status) {
        // 1. 查出当前教师负责的实验室
        List<Laboratory> labs = laboratoryMapper.selectList(new LambdaQueryWrapper<Laboratory>()
                .eq(Laboratory::getTeacherId, UserContext.getUserId()));
        if (labs.isEmpty()) {
            return new Page<>(page, size);
        }
        // 2. 查出实验室下的设备
        List<Long> labIds = labs.stream().map(Laboratory::getId).collect(Collectors.toList());
        List<Equipment> equipments = equipmentMapper.selectList(new LambdaQueryWrapper<Equipment>()
                .in(Equipment::getLaboratoryId, labIds));
        if (equipments.isEmpty()) {
            return new Page<>(page, size);
        }
        // 3. 查询这些设备的预约申请
        List<Long> equipmentIds = equipments.stream().map(Equipment::getId).collect(Collectors.toList());
        IPage<Appointment> result = page(new Page<>(page, size), new LambdaQueryWrapper<Appointment>()
                .in(Appointment::getEquipmentId, equipmentIds)
                .eq(status != null, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime));
        fillNames(result.getRecords());
        return result;
    }

    @Override
    public IPage<Appointment> pageAll(long page, long size, Integer status) {
        IPage<Appointment> result = page(new Page<>(page, size), new LambdaQueryWrapper<Appointment>()
                .eq(status != null, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime));
        fillNames(result.getRecords());
        return result;
    }

    @Override
    public void review(Long id, ReviewDTO reviewDTO) {
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if (appointment.getStatus() != 0) {
            throw new BusinessException("该预约已被处理，不能重复审核");
        }
        // 越权防护：教师只能审核自己实验室设备的预约
        if (RoleConstants.TEACHER == UserContext.getRole()) {
            Equipment equipment = equipmentMapper.selectById(appointment.getEquipmentId());
            Laboratory lab = (equipment == null || equipment.getLaboratoryId() == null)
                    ? null : laboratoryMapper.selectById(equipment.getLaboratoryId());
            if (lab == null || !UserContext.getUserId().equals(lab.getTeacherId())) {
                throw new BusinessException(403, "无权审核其他实验室的预约");
            }
        }
        appointment.setStatus(reviewDTO.getStatus());
        appointment.setRemark(reviewDTO.getRemark());
        updateById(appointment);
    }

    /**
     * 批量填充预约人姓名、设备名称、实验室名称
     */
    private void fillNames(List<Appointment> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> userIds = records.stream().map(Appointment::getUserId).collect(Collectors.toSet());
        Set<Long> equipmentIds = records.stream().map(Appointment::getEquipmentId).collect(Collectors.toSet());

        Map<Long, String> userNameMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        List<Equipment> equipments = equipmentMapper.selectBatchIds(equipmentIds);
        Map<Long, Equipment> equipmentMap = equipments.stream()
                .collect(Collectors.toMap(Equipment::getId, e -> e));

        Set<Long> labIds = equipments.stream().map(Equipment::getLaboratoryId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> labNameMap = labIds.isEmpty() ? Map.of()
                : laboratoryMapper.selectBatchIds(labIds).stream()
                .collect(Collectors.toMap(Laboratory::getId, Laboratory::getLaboratoryName));

        records.forEach(a -> {
            a.setUserName(userNameMap.get(a.getUserId()));
            Equipment e = equipmentMap.get(a.getEquipmentId());
            if (e != null) {
                a.setEquipmentName(e.getName());
                if (e.getLaboratoryId() != null) {
                    a.setLaboratoryName(labNameMap.get(e.getLaboratoryId()));
                }
            }
        });
    }
}
