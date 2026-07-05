package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 忘记密码-发送验证码请求
 */
@Data
public class SendCodeRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;
}
