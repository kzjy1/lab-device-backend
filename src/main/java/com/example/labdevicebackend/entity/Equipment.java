package com.example.labdevicebackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 设备实体：对应 equipment 表
 * status: 0-空闲 1-使用中 2-维修中 3-报废
 */
@Data
@TableName("equipment")
public class Equipment {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备名称 */
    private String name;

    /** 设备分类ID */
    private Long categoryId;

    /** 所属实验室ID */
    private Long laboratoryId;

    /** 设备数量 */
    private Integer number;

    /** 状态：0空闲 1使用中 2维修中 3报废 */
    private Integer status;

    /** 设备描述 */
    private String description;

    /** 每日可预约开始时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime reserveStartTime;

    /** 每日可预约结束时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime reserveEndTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // ==================== 非数据库字段（展示用） ====================

    /** 分类名称 */
    @TableField(exist = false)
    private String categoryName;

    /** 实验室名称 */
    @TableField(exist = false)
    private String laboratoryName;

    /** 实验室位置 */
    @TableField(exist = false)
    private String laboratoryLocation;
}
