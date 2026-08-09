package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.LaboratoryDTO;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.Laboratory;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.mapper.EquipmentMapper;
import com.example.labdevicebackend.mapper.LaboratoryMapper;
import com.example.labdevicebackend.mapper.UserMapper;
import com.example.labdevicebackend.service.LaboratoryService;
import com.example.labdevicebackend.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 实验室服务实现
 */
@Service
@RequiredArgsConstructor
public class LaboratoryServiceImpl extends ServiceImpl<LaboratoryMapper, Laboratory> implements LaboratoryService {

    private final UserMapper userMapper;
    private final EquipmentMapper equipmentMapper;

    @Override
    public IPage<Laboratory> pageLaboratories(long page, long size, String keyword) {
        LambdaQueryWrapper<Laboratory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Laboratory::getLaboratoryName, keyword.trim());
        }
        wrapper.orderByDesc(Laboratory::getId);
        IPage<Laboratory> result = page(new Page<>(page, size), wrapper);
        fillTeacherName(result.getRecords());
        return result;
    }

    @Override
    public List<Laboratory> listAll() {
        List<Laboratory> list = list(new LambdaQueryWrapper<Laboratory>().orderByDesc(Laboratory::getId));
        fillTeacherName(list);
        return list;
    }

    @Override
    public Laboratory getMyLaboratory() {
        Long userId = UserContext.getUserId();
        Laboratory laboratory = getOne(new LambdaQueryWrapper<Laboratory>()
                .eq(Laboratory::getTeacherId, userId).last("LIMIT 1"));
        if (laboratory == null) {
            throw new BusinessException("当前教师尚未分配实验室");
        }
        fillTeacherName(List.of(laboratory));
        return laboratory;
    }

    @Override
    public void addLaboratory(LaboratoryDTO dto) {
        checkTeacher(dto.getTeacherId());
        Laboratory laboratory = new Laboratory();
        laboratory.setLaboratoryName(dto.getLaboratoryName().trim());
        laboratory.setLocation(dto.getLocation());
        laboratory.setTeacherId(dto.getTeacherId());
        save(laboratory);
    }

    @Override
    public void updateLaboratory(LaboratoryDTO dto) {
        Laboratory laboratory = getById(dto.getId());
        if (laboratory == null) {
            throw new BusinessException("实验室不存在");
        }
        // 教师只能修改自己负责的实验室
        if (RoleConstants.TEACHER == UserContext.getRole()
                && !laboratory.getTeacherId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "无权修改其他教师的实验室");
        }
        checkTeacher(dto.getTeacherId());
        laboratory.setLaboratoryName(dto.getLaboratoryName().trim());
        laboratory.setLocation(dto.getLocation());
        laboratory.setTeacherId(dto.getTeacherId());
        updateById(laboratory);
    }

    @Override
    public void deleteLaboratory(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("实验室不存在");
        }
        Long count = equipmentMapper.selectCount(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getLaboratoryId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该实验室下存在设备，无法删除");
        }
        removeById(id);
    }

    /**
     * 校验负责教师存在且角色为教师
     */
    private void checkTeacher(Long teacherId) {
        if (teacherId == null) {
            return;
        }
        User teacher = userMapper.selectById(teacherId);
        if (teacher == null || teacher.getRole() != RoleConstants.TEACHER) {
            throw new BusinessException("负责教师不存在或角色不正确");
        }
    }

    /**
     * 批量填充分类教师姓名
     */
    private void fillTeacherName(List<Laboratory> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> teacherIds = list.stream().map(Laboratory::getTeacherId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        if (teacherIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = userMapper.selectBatchIds(teacherIds).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        list.forEach(l -> {
            if (l.getTeacherId() != null) {
                l.setTeacherName(nameMap.get(l.getTeacherId()));
            }
        });
    }
}
