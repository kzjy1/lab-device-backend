package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.AppointmentDTO;
import com.example.labdevicebackend.dto.ReviewDTO;
import com.example.labdevicebackend.entity.Appointment;

/**
 * 预约服务接口
 */
public interface AppointmentService extends IService<Appointment> {

    /**
     * 学生提交预约申请
     * 校验：设备状态、可预约时段、时间合法性、预约冲突
     */
    void submit(AppointmentDTO dto);

    /**
     * 学生分页查询自己的预约记录（可按状态筛选）
     */
    IPage<Appointment> pageMyAppointments(long page, long size, Integer status);

    /**
     * 学生取消预约（仅本人、仅待审核状态）
     */
    void cancel(Long id);

    /**
     * 教师分页查询自己实验室设备的预约申请（可按状态筛选）
     */
    IPage<Appointment> pageForTeacher(long page, long size, Integer status);

    /**
     * 管理员分页查询所有预约订单（可按状态筛选）
     */
    IPage<Appointment> pageAll(long page, long size, Integer status);

    /**
     * 审核预约（教师仅能审核自己实验室的预约，管理员可审核全部）
     */
    void review(Long id, ReviewDTO reviewDTO);
}
