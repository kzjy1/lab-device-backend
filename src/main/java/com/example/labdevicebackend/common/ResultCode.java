package com.example.labdevicebackend.common;

/**
 * 统一响应状态码枚举
 */
public enum ResultCode {

    /** 操作成功 */
    SUCCESS(200, "操作成功"),

    /** 通用业务失败 */
    ERROR(500, "系统繁忙，请稍后再试"),

    /** 参数校验失败 */
    PARAM_ERROR(400, "参数错误"),

    /** 未登录或令牌失效 */
    UNAUTHORIZED(401, "未登录或登录已过期"),

    /** 无权限访问 */
    FORBIDDEN(403, "无权限访问");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
