package com.example.labdevicebackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 实验室实体：对应 laboratory 表
 */
@Data
@TableName("laboratory")
public class Laboratory {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 实验室名称 */
    private String laboratoryName;

    /** 实验室位置 */
    private String location;

    /** 负责教师ID（关联 user.id） */
    private Long teacherId;

    /** 负责教师姓名（非数据库字段，展示用） */
    @TableField(exist = false)
    private String teacherName;
}
