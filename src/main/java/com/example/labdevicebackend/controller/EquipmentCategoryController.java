package com.example.labdevicebackend.controller;

import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.EquipmentCategoryDTO;
import com.example.labdevicebackend.entity.EquipmentCategory;
import com.example.labdevicebackend.service.EquipmentCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备分类管理接口
 */
@RestController
@RequestMapping("/api/equipment-categories")
@RequiredArgsConstructor
public class EquipmentCategoryController {

    private final EquipmentCategoryService categoryService;

    /**
     * 全部分类列表（所有登录用户）
     * GET /api/equipment-categories
     */
    @GetMapping
    public Result<List<EquipmentCategory>> list() {
        return Result.success(categoryService.listAll());
    }

    /**
     * 新增分类（管理员）
     * POST /api/equipment-categories
     */
    @PostMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> add(@Valid @RequestBody EquipmentCategoryDTO dto) {
        categoryService.addCategory(dto);
        return Result.success("新增成功", null);
    }

    /**
     * 编辑分类（管理员）
     * PUT /api/equipment-categories
     */
    @PutMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> update(@Valid @RequestBody EquipmentCategoryDTO dto) {
        if (dto.getId() == null) {
            return Result.error(400, "分类ID不能为空");
        }
        categoryService.updateCategory(dto);
        return Result.success("修改成功", null);
    }

    /**
     * 删除分类（管理员）
     * DELETE /api/equipment-categories/{id}
     */
    @DeleteMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }
}
