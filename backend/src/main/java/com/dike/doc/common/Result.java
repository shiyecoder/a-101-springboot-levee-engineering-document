package com.dike.doc.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用响应结果封装类
 *
 * <p>该类用于统一封装后端接口返回给前端的数据格式，确保所有API接口返回的JSON结构一致。</p>
 * <p>标准响应格式如下：</p>
 * <pre>
 * {
 *     "code": 200,         // 响应状态码：200表示成功，500表示失败
 *     "message": "操作成功", // 响应消息，描述操作结果
 *     "data": {}            // 响应数据，泛型类型，可以是任意对象
 * }
 * </pre>
 *
 * @param <T> 响应数据的泛型类型
 * @author dike
 * @version 1.0
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 响应状态码：200-成功，500-失败 */
    private Integer code;

    /** 响应消息，用于描述操作结果 */
    private String message;

    /** 响应数据，泛型类型，可承载任意类型的业务数据 */
    private T data;

    /**
     * 无参构造方法
     */
    public Result() {
    }

    /**
     * 全参构造方法
     *
     * @param code    响应状态码
     * @param message 响应消息
     * @param data    响应数据
     */
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 返回成功结果（无数据）
     *
     * @param <T> 泛型类型
     * @return 成功的响应结果，code=200，message="操作成功"
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 返回成功结果（携带数据）
     *
     * @param data 响应数据
     * @param <T>  泛型类型
     * @return 成功的响应结果，code=200，message="操作成功"，并携带数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 返回成功结果（自定义消息和携带数据）
     *
     * @param message 自定义成功消息
     * @param data    响应数据
     * @param <T>     泛型类型
     * @return 成功的响应结果，code=200，包含自定义消息和数据
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 返回失败结果（仅携带错误消息）
     *
     * @param message 错误消息
     * @param <T>     泛型类型
     * @return 失败的响应结果，code=500
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 返回失败结果（自定义状态码和错误消息）
     *
     * @param code    自定义错误状态码
     * @param message 错误消息
     * @param <T>     泛型类型
     * @return 失败的响应结果，包含自定义状态码
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
