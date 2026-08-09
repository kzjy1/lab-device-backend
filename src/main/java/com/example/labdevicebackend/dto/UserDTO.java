package com.example.labdevicebackend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员新增/编辑用户参数
 */
@Data
public class UserDTO {

    /** 用户ID（编辑时传入） */
    private Long id;

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度为3-50位")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;

    /** 密码（新增必填；编辑时传空表示不修改） */
    @Size(min = 6, max = 50, message = "密码长度为6-50位")
    private String password;

    /** 真实姓名 */
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50")
    private String name;

    /** 联系电话 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 角色：0学生 1教师 2管理员 */
    @NotNull(message = "角色不能为空")
    @Min(value = 0, message = "角色取值0-2")
    @Max(value = 2, message = "角色取值0-2")
    private Integer role;
}
