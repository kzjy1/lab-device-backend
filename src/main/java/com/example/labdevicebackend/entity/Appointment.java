package com.example.labdevicebackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约实体：对应 appointment 表
 * status: 0-待审核 1-审核通过 2-审核拒绝 3-已取消
 */
@Data
@TableName("appointment")
public class Appointment {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 预约用户ID */
    private Long userId;

    /** 预约设备ID */
    private Long equipmentId;

    /** 预约开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 预约结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 状态：0待审核 1审核通过 2审核拒绝 3已取消 */
    private Integer status;

    /** 申请备注/审核意见 */
    private String remark;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // ==================== 非数据库字段（展示用） ====================

    /** 预约人姓名 */
    @TableField(exist = false)
    private String userName;

    /** 设备名称 */
    @TableField(exist = false)
    private String equipmentName;

    /** 所属实验室名称 */
    @TableField(exist = false)
    private String laboratoryName;
}
