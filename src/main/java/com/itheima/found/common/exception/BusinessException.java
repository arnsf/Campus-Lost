package com.itheima.found.common.exception;

import lombok.Getter;

/**
 * 业务异常：由业务代码主动抛出，携带错误码与可直接展示的提示语，
 * 最终由 GlobalExceptionHandler 统一转换为 {code, message, data} 响应。
 * <p>
 * code 取 ErrorCode 中定义的业务错误码，或直接使用 400/401/403/404/500 等通用状态码。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 响应体中的业务状态码 */
    private final int code;

    /** 未指定错误码时默认按 500（服务器异常）处理 */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}