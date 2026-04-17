package com.blog.service;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.AdminEditDTO;
import com.blog.commom.model.dto.AdminPasswordResetDTO;
import com.blog.commom.model.dto.AdminQueryDTO;
import com.blog.commom.model.vo.AdminVO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public interface AdminManageService {
    PageInfo<AdminVO, ?> listAdmin(AdminQueryDTO queryDTO);

    void resetAdminPassword(Long adminId, @NotBlank(message = "新密码不能为空") @Size(min = 6, max = 18, message = "密码长度需在6-18位") @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,18}$", message = "密码需包含字母和数字") String newPassword, Long superAdminId);

    void editAdminBySuper(AdminEditDTO dto);

    AdminVO getAdminById(Long adminId);

    void editSelfInfo(AdminEditDTO dto);

    void changeSelfPassword(Long adminId, @NotBlank(message = "原密码不能为空", groups = AdminPasswordResetDTO.SelfReset.class) String oldPassword, @NotBlank(message = "新密码不能为空") @Size(min = 6, max = 18, message = "密码长度需在6-18位") @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,18}$", message = "密码需包含字母和数字") String newPassword);

}
