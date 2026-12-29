package com.itheima.found.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结果：{code, message, data}。
 * <p>
 * 所有接口（含异常响应）都使用该结构：code=200 表示成功，其余为失败，
 * message 可直接展示给用户，data 为业务数据（失败时通常为 null）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 业务状态码：200 成功，其余见 ErrorCode / 通用 HTTP 状态码 */
    private int code;
    /** 提示信息：成功时为 success，失败时为可直接展示的错误提示 */
    private String message;
    /** 业务数据：失败时通常为 null */
    private T data;

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /** 成功（携带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /** 失败：指定错误码与提示信息 */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}