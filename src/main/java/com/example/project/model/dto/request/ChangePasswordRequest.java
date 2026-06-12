package com.example.project.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ChangePasswordRequest {
    @NotBlank(message = "Mật khẩu không được trống")
    @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
    private String currentPassword;
    @NotBlank(message = "Mật khẩu mới không được trống")
    @Size(min = 8, message = "Mật khẩu mới phải có ít nhất 8 ký tự")
    private String newPassword;
    @NotBlank(message = "Mật khẩu xác nhận không được trống")
    @Size(min = 8, message = "Mật khẩu xác nhận phải có ít nhất 8 ký tự")
    private String confirmPassword;
}
