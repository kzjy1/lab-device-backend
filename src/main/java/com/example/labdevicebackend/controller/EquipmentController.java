package com.example.labdevicebackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.EquipmentDTO;
import com.example.labdevicebackend.dto.RepairRecordDTO;
import com.example.labdevicebackend.entity.Equipment;
import com.example.labdevicebackend.entity.RepairRecord;
import com.example.labdevicebackend.service.EquipmentService;
import com.example.labdevicebackend.service.RepairRecordService;
import com.fasterxml.jackson.annotation.JsonFormat;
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

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * 设备管理接口
 */
@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final RepairRecordService repairRecordService;

    /**
     * 分页查询设备（所有登录用户）
     * GET /api/equipments?page=1&size=10&keyword=xx&categoryId=1&laboratoryId=1&status=0
     */
    @GetMapping
    public Result<IPage<Equipment>> page(@RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Long laboratoryId,
                                         @RequestParam(required = false) Integer status) {
        return Result.success(equipmentService.pageEquipments(page, size, keyword, categoryId, laboratoryId, status));
    }

    /**
     * 设备详情（所有登录用户）
     * GET /api/equipments/{id}
     */
    @GetMapping("/{id}")
    public Result<Equipment> detail(@PathVariable Long id) {
        return Result.success(equipmentService.getDetail(id));
    }

    /**
     * 新增设备（管理员）
     * POST /api/equipments
     */
    @PostMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> add(@Valid @RequestBody EquipmentDTO dto) {
        equipmentService.addEquipment(dto);
        return Result.success("新增成功", null);
    }

    /**
     * 编辑设备（管理员或设备所属实验室教师）
     * PUT /api/equipments
     */
    @PutMapping
    @RequireRole({RoleConstants.ADMIN, RoleConstants.TEACHER})
    public Result<Void> update(@Valid @RequestBody EquipmentDTO dto) {
        if (dto.getId() == null) {
            return Result.error(400, "设备ID不能为空");
        }
        equipmentService.updateEquipment(dto);
        return Result.success("修改成功", null);
    }

    /**
     * 删除设备（管理员）
     * DELETE /api/equipments/{id}
     */
    @DeleteMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return Result.success("删除成功", null);
    }

    /**
     * 更新设备状态
     * PUT /api/equipments/{id}/status  body: {"status": 1}
     */
    @PutMapping("/{id}/status")
    @RequireRole({RoleConstants.ADMIN, RoleConstants.TEACHER})
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        equipmentService.updateStatus(id, body.get("status"));
        return Result.success("状态更新成功", null);
    }

    /**
     * 设置设备每日可预约时间段
     * PUT /api/equipments/{id}/reserve-time  body: {"reserveStartTime": "08:00:00", "reserveEndTime": "20:00:00"}
     */
    @PutMapping("/{id}/reserve-time")
    @RequireRole({RoleConstants.ADMIN, RoleConstants.TEACHER})
    public Result<Void> updateReserveTime(@PathVariable Long id, @RequestBody ReserveTimeBody body) {
        equipmentService.updateReserveTime(id, body.getReserveStartTime(), body.getReserveEndTime());
        return Result.success("可预约时间设置成功", null);
    }

    /**
     * 查询设备维修记录（所有登录用户）
     * GET /api/equipments/{id}/repairs
     */
    @GetMapping("/{id}/repairs")
    public Result<List<RepairRecord>> repairs(@PathVariable Long id) {
        return Result.success(repairRecordService.listByEquipment(id));
    }

    /**
     * 登记维修记录（管理员或设备所属实验室教师）
     * POST /api/equipments/{id}/repairs
     */
    @PostMapping("/{id}/repairs")
    @RequireRole({RoleConstants.ADMIN, RoleConstants.TEACHER})
    public Result<Void> addRepair(@PathVariable Long id, @Valid @RequestBody RepairRecordDTO dto) {
        repairRecordService.addRecord(id, dto);
        return Result.success("维修记录登记成功", null);
    }

    /**
     * 可预约时间请求体
     */
    @lombok.Data
    public static class ReserveTimeBody {
        @JsonFormat(pattern = "HH:mm:ss")
        private LocalTime reserveStartTime;
        @JsonFormat(pattern = "HH:mm:ss")
        private LocalTime reserveEndTime;
    }
}
