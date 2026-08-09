package com.example.labdevicebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 公告发布/编辑参数
 */
@Data
public class NoticeDTO {

    /** 公告ID（编辑时传入） */
    private Long id;

    /** 公告标题 */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200")
    private String title;

    /** 公告内容 */
    @NotBlank(message = "公告内容不能为空")
    private String content;
}
