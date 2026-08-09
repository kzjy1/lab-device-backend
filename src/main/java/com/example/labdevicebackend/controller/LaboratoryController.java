package com.example.labdevicebackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.LaboratoryDTO;
import com.example.labdevicebackend.entity.Laboratory;
import com.example.labdevicebackend.service.LaboratoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 实验室管理接口
 */
@RestController
@RequestMapping("/api/laboratories")
@RequiredArgsConstructor
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    /**
     * 分页查询实验室（所有登录用户）
     * GET /api/laboratories?page=1&size=10&keyword=xx
     */
    @GetMapping
    public Result<IPage<Laboratory>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String keyword) {
        return Result.success(laboratoryService.pageLaboratories(page, size, keyword));
    }

    /**
     * 实验室全部列表（下拉选择用）
     * GET /api/laboratories/all
     */
    @GetMapping("/all")
    public Result<List<Laboratory>> all() {
        return Result.success(laboratoryService.listAll());
    }

    /**
     * 教师查看自己负责的实验室
     * GET /api/laboratories/mine
     */
    @GetMapping("/mine")
    @RequireRole(RoleConstants.TEACHER)
    public Result<Laboratory> mine() {
        return Result.success(laboratoryService.getMyLaboratory());
    }

    /**
     * 实验室详情
     * GET /api/laboratories/{id}
     */
    @GetMapping("/{id}")
    public Result<Laboratory> get(@PathVariable Long id) {
        return Result.success(laboratoryService.getById(id));
    }

    /**
     * 新增实验室（管理员）
     * POST /api/laboratories
     */
    @PostMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> add(@Valid @RequestBody LaboratoryDTO dto) {
        laboratoryService.addLaboratory(dto);
        return Result.success("新增成功", null);
    }

    /**
     * 编辑实验室（管理员或该实验室负责教师）
     * PUT /api/laboratories
     */
    @PutMapping
    @RequireRole({RoleConstants.ADMIN, RoleConstants.TEACHER})
    public Result<Void> update(@Valid @RequestBody LaboratoryDTO dto) {
        if (dto.getId() == null) {
            return Result.error(400, "实验室ID不能为空");
        }
        laboratoryService.updateLaboratory(dto);
        return Result.success("修改成功", null);
    }

    /**
     * 删除实验室（管理员）
     * DELETE /api/laboratories/{id}
     */
    @DeleteMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        laboratoryService.deleteLaboratory(id);
        return Result.success("删除成功", null);
    }
}
