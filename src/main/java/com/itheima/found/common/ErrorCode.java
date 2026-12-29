package com.itheima.found.common;

/**
 * 业务错误码常量。
 * <p>
 * 错误码分段规则：
 * <ul>
 *   <li>2xx 成功；400 参数错误；401 未登录或令牌失效；403 无权限；404 资源不存在；500 服务器异常</li>
 *   <li>1xxx 段为业务错误码，用于表达"资源状态冲突"等具体业务场景，
 *       前端按 code 做分支处理，message 可直接展示给用户</li>
 * </ul>
 */
public final class ErrorCode {

    private ErrorCode() {
    }

    /** 用户名已存在（注册） */
    public static final int USERNAME_EXISTS = 1001;
    /** 重复认领申请 */
    public static final int DUPLICATE_CLAIM = 1002;
    /** 物品当前状态不允许该操作（已认领 / 已关闭） */
    public static final int ITEM_STATUS_NOT_ALLOWED = 1003;
    /** 用户名格式不正确（预留：当前由参数校验统一返回 400 + 校验提示，未使用此码） */
    public static final int USERNAME_INVALID = 1004;
    /** 密码格式不正确（预留：当前由参数校验统一返回 400 + 校验提示，未使用此码） */
    public static final int PASSWORD_INVALID = 1005;
    /** 信息已关闭 */
    public static final int ITEM_CLOSED = 1006;
    /** 信息已归还（已完成结案） */
    public static final int ITEM_RETURNED = 1007;
}