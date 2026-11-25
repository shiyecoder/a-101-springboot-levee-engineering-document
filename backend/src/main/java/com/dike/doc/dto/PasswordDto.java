package com.dike.doc.dto;

import lombok.Data;

/**
 * 修改密码请求数据传输对象
 * 用于接收用户修改密码时提交的旧密码和新密码
 */
@Data
public class PasswordDto {

    /** 旧密码（用于验证用户身份） */
    private String oldPassword;

    /** 新密码 */
    private String newPassword;
}
