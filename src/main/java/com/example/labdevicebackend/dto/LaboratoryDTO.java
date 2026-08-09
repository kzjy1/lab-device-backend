package com.example.labdevicebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 实验室新增/编辑参数
 */
@Data
public class LaboratoryDTO {

    /** 实验室ID（编辑时传入） */
    private Long id;

    /** 实验室名称 */
    @NotBlank(message = "实验室名称不能为空")
    @Size(max = 100, message = "实验室名称长度不能超过100")
    private String laboratoryName;

    /** 实验室位置 */
    @Size(max = 200, message = "位置长度不能超过200")
    private String location;

    /** 负责教师ID */
    private Long teacherId;
}
