package com.example.labdevicebackend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 维修记录新增参数
 */
@Data
public class RepairRecordDTO {

    /** 维修内容描述 */
    @NotBlank(message = "维修内容不能为空")
    @Size(max = 500, message = "维修内容长度不能超过500")
    private String content;

    /** 维修时间（不传默认当前时间） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime repairTime;
}
