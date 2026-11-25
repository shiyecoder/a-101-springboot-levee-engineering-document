package com.dike.doc.dto;

import lombok.Data;

/**
 * 登录请求数据传输对象
 * 用于接收前端登录表单提交的用户名和密码
 */
@Data
public class LoginDto {

    /** 用户名 */
    private String username;

    /** 密码（明文，后端进行加密比对） */
    private String password;
}
