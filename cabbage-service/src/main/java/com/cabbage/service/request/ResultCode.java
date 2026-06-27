package com.cabbage.service.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "ResultCode")
public enum ResultCode {

    SUCCESS(0, "操作成功"),
    NOT_FOUND(1, "数据不存在"),
    PARAM_ERROR(-1, "参数错误"),
    UNAUTHORIZED(-2, "未授权"),
    FORBIDDEN(-3, "无权限"),
    LOGIN(-5, "未登录"),
    INTERNAL_ERROR(-500, "服务器内部错误");

    private final int code;
    private final String message;
}
