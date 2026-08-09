package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.EquipmentCategoryDTO;
import com.example.labdevicebackend.entity.EquipmentCategory;

import java.util.List;

/**
 * 设备分类服务接口
 */
public interface EquipmentCategoryService extends IService<EquipmentCategory> {

    /** 全部分类列表 */
    List<EquipmentCategory> listAll();

    /** 新增分类 */
    void addCategory(EquipmentCategoryDTO dto);

    /** 编辑分类 */
    void updateCategory(EquipmentCategoryDTO dto);

    /** 删除分类（存在设备时禁止删除） */
    void deleteCategory(Long id);
}
