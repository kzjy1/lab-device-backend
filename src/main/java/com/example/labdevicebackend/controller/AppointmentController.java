package com.example.labdevicebackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.AppointmentDTO;
import com.example.labdevicebackend.dto.ReviewDTO;
import com.example.labdevicebackend.entity.Appointment;
import com.example.labdevicebackend.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 预约管理接口
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * 学生提交预约申请
     * POST /api/appointments
     */
    @PostMapping
    @RequireRole(RoleConstants.STUDENT)
    public Result<Void> submit(@Valid @RequestBody AppointmentDTO dto) {
        appointmentService.submit(dto);
        return Result.success("预约申请提交成功，请等待教师审核", null);
    }

    /**
     * 学生查看我的预约记录
     * GET /api/appointments/my?page=1&size=10&status=0
     */
    @GetMapping("/my")
    @RequireRole(RoleConstants.STUDENT)
    public Result<IPage<Appointment>> my(@RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) Integer status) {
        return Result.success(appointmentService.pageMyAppointments(page, size, status));
    }

    /**
     * 学生取消预约（仅待审核状态）
     * PUT /api/appointments/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    @RequireRole(RoleConstants.STUDENT)
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return Result.success("预约已取消", null);
    }

    /**
     * 教师查看自己实验室设备的预约申请（status=1 即设备使用记录）
     * GET /api/appointments/teacher?page=1&size=10&status=0
     */
    @GetMapping("/teacher")
    @RequireRole(RoleConstants.TEACHER)
    public Result<IPage<Appointment>> teacher(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) Integer status) {
        return Result.success(appointmentService.pageForTeacher(page, size, status));
    }

    /**
     * 管理员查看所有预约订单
     * GET /api/appointments?page=1&size=10&status=0
     */
    @GetMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<IPage<Appointment>> all(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) Integer status) {
        return Result.success(appointmentService.pageAll(page, size, status));
    }

    /**
     * 审核预约（教师仅能审核自己实验室，管理员可审核全部）
     * PUT /api/appointments/{id}/review  body: {"status": 1, "remark": "同意"}
     */
    @PutMapping("/{id}/review")
    @RequireRole({RoleConstants.TEACHER, RoleConstants.ADMIN})
    public Result<Void> review(@PathVariable Long id, @Valid @RequestBody ReviewDTO reviewDTO) {
        appointmentService.review(id, reviewDTO);
        return Result.success(reviewDTO.getStatus() == 1 ? "已通过该预约" : "已拒绝该预约", null);
    }
}
