package com.itheima.found.common.exception;

import lombok.Getter;

/**
 * 业务异常（对应统一返回中的业务错误码，1xxx 段等）
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
