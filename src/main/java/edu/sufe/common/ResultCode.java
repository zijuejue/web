package edu.sufe.common;

/**
 * 响应状态码常量
 */
public class ResultCode {
    // 成功状态码
    public static final Integer SUCCESS = 200;

    // 客户端错误
    public static final Integer BAD_REQUEST = 400;
    public static final Integer UNAUTHORIZED = 401;
    public static final Integer FORBIDDEN = 403;
    public static final Integer NOT_FOUND = 404;

    // 服务器错误
    public static final Integer INTERNAL_SERVER_ERROR = 500;
    public static final Integer SERVICE_UNAVAILABLE = 503;

    // 业务错误码
    public static final Integer USER_EXISTS = 1001;
    public static final Integer USER_NOT_FOUND = 1002;
    public static final Integer PASSWORD_ERROR = 1003;
    public static final Integer PARAM_VALID_ERROR = 1004;
}