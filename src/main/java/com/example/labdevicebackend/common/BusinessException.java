package com.example.labdevicebackend.common;

import lombok.Getter;

/**
 * 业务异常：业务规则校验不通过时抛出，由全局异常处理器统一转换为 Result
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 状态码，默认 500 */
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
}
