package com.example.labdevicebackend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

/**
 * 设备新增/编辑参数
 */
@Data
public class EquipmentDTO {

    /** 设备ID（编辑时传入） */
    private Long id;

    /** 设备名称 */
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称长度不能超过100")
    private String name;

    /** 设备分类ID */
    @NotNull(message = "请选择设备分类")
    private Long categoryId;

    /** 所属实验室ID */
    @NotNull(message = "请选择所属实验室")
    private Long laboratoryId;

    /** 设备数量 */
    @NotNull(message = "设备数量不能为空")
    @Min(value = 1, message = "设备数量至少为1")
    private Integer number;

    /** 状态：0空闲 1使用中 2维修中 3报废 */
    private Integer status;

    /** 设备描述 */
    @Size(max = 500, message = "描述长度不能超过500")
    private String description;

    /** 每日可预约开始时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime reserveStartTime;

    /** 每日可预约结束时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime reserveEndTime;
}
