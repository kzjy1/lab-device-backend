package com.example.labdevicebackend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 教师审核预约参数
 */
@Data
public class ReviewDTO {

    /** 审核结果：1-审核通过 2-审核拒绝 */
    @NotNull(message = "请选择审核结果")
    @Min(value = 1, message = "审核结果取值为1(通过)或2(拒绝)")
    @Max(value = 2, message = "审核结果取值为1(通过)或2(拒绝)")
    private Integer status;

    /** 审核意见 */
    @Size(max = 500, message = "审核意见长度不能超过500")
    private String remark;
}
