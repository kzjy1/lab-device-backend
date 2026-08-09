package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.dto.EquipmentCategoryDTO;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.EquipmentCategory;
import com.example.labdevicebackend.mapper.EquipmentCategoryMapper;
import com.example.labdevicebackend.mapper.EquipmentMapper;
import com.example.labdevicebackend.service.EquipmentCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备分类服务实现
 */
@Service
@RequiredArgsConstructor
public class EquipmentCategoryServiceImpl extends ServiceImpl<EquipmentCategoryMapper, EquipmentCategory>
        implements EquipmentCategoryService {

    private final EquipmentMapper equipmentMapper;

    @Override
    public List<EquipmentCategory> listAll() {
        return list(new LambdaQueryWrapper<EquipmentCategory>().orderByAsc(EquipmentCategory::getId));
    }

    @Override
    public void addCategory(EquipmentCategoryDTO dto) {
        checkNameUnique(dto.getCategoryName().trim(), null);
        EquipmentCategory category = new EquipmentCategory();
        category.setCategoryName(dto.getCategoryName().trim());
        save(category);
    }

    @Override
    public void updateCategory(EquipmentCategoryDTO dto) {
        EquipmentCategory category = getById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        checkNameUnique(dto.getCategoryName().trim(), category.getId());
        category.setCategoryName(dto.getCategoryName().trim());
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("分类不存在");
        }
        Long count = equipmentMapper.selectCount(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getCategoryId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该分类下存在设备，无法删除");
        }
        removeById(id);
    }

    /**
     * 分类名称唯一性校验
     */
    private void checkNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<EquipmentCategory> wrapper = new LambdaQueryWrapper<EquipmentCategory>()
                .eq(EquipmentCategory::getCategoryName, name);
        if (excludeId != null) {
            wrapper.ne(EquipmentCategory::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("分类名称已存在");
        }
    }
}
