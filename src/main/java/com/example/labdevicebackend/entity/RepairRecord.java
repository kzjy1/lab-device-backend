package com.example.labdevicebackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维修记录实体：对应 repair_record 表
 */
@Data
@TableName("repair_record")
public class RepairRecord {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备ID */
    private Long equipmentId;

    /** 维修内容描述 */
    private String content;

    /** 维修时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime repairTime;

    /** 设备名称（非数据库字段，展示用） */
    @TableField(exist = false)
    private String equipmentName;
}
