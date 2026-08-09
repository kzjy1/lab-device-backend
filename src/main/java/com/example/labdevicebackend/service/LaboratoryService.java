package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.LaboratoryDTO;
import com.example.labdevicebackend.entity.Laboratory;

import java.util.List;

/**
 * 实验室服务接口
 */
public interface LaboratoryService extends IService<Laboratory> {

    /** 分页查询实验室（名称模糊搜索） */
    IPage<Laboratory> pageLaboratories(long page, long size, String keyword);

    /** 实验室列表（不分页，下拉选择用） */
    List<Laboratory> listAll();

    /** 查询当前教师负责的实验室 */
    Laboratory getMyLaboratory();

    /** 新增实验室 */
    void addLaboratory(LaboratoryDTO dto);

    /** 编辑实验室 */
    void updateLaboratory(LaboratoryDTO dto);

    /** 删除实验室（存在设备时禁止删除） */
    void deleteLaboratory(Long id);
}
