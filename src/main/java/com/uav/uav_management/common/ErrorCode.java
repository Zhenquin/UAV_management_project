package com.uav.uav_management.common;

public enum ErrorCode {

    SUCCESS(200, "操作成功"),

    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    BAD_GATEWAY(502, "网关错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),

    DATA_NOT_FOUND(1001, "数据不存在"),
    DATA_ALREADY_EXISTS(1002, "数据已存在"),
    DATA_UPDATE_FAILED(1003, "数据更新失败"),
    DATA_DELETE_FAILED(1004, "数据删除失败"),

    BUSINESS_ERROR(2001, "业务处理错误"),
    OPERATION_FAILED(2002, "操作失败"),
    VALIDATION_FAILED(2003, "数据校验失败"),

    USER_NOT_FOUND(3001, "用户不存在"),
    USER_ALREADY_EXISTS(3002, "用户已存在"),
    PASSWORD_ERROR(3003, "密码错误"),
    TOKEN_EXPIRED(3004, "令牌已过期"),
    TOKEN_INVALID(3005, "令牌无效"),

    MISSION_NOT_FOUND(4001, "飞行任务不存在"),
    MISSION_ALREADY_EXISTS(4002, "飞行任务已存在"),
    MISSION_STATUS_ERROR(4003, "飞行任务状态错误"),

    DEVICE_NOT_FOUND(5001, "设备不存在"),
    DEVICE_OFFLINE(5002, "设备离线"),
    DEVICE_CONTROL_FAILED(5003, "设备控制失败"),

    AIRSPACE_CONFLICT(6001, "空域冲突"),
    AIRSPACE_RESTRICTED(6002, "空域受限"),
    FLIGHT_SCHEDULE_CONFLICT(6003, "飞行计划冲突");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
