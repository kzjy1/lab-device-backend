package com.example.labdevicebackend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生提交预约申请参数
 */
@Data
public class AppointmentDTO {

    /** 预约设备ID */
    @NotNull(message = "请选择要预约的设备")
    private Long equipmentId;

    /** 预约开始时间 */
    @NotNull(message = "请选择开始时间")
    @Future(message = "开始时间必须晚于当前时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 预约结束时间 */
    @NotNull(message = "请选择结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 申请备注 */
    @Size(max = 500, message = "备注长度不能超过500")
    private String remark;
}
