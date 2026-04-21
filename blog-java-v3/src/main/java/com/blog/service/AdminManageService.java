package com.blog.service;

import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.AdminCreateDTO;
import com.blog.commom.model.dto.AdminEditDTO;
import com.blog.commom.model.dto.AdminPasswordResetDTO;
import com.blog.commom.model.dto.AdminQueryDTO;
import com.blog.commom.model.vo.AdminVO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public interface AdminManageService {
    PageInfo<AdminVO, ?> listAdmin(AdminQueryDTO queryDTO);

    void resetAdminPassword(Long adminId, Long superAdminId);

    void editAdminBySuper(AdminEditDTO dto);

    AdminVO getAdminById(Long adminId);

    void editSelfInfo(AdminEditDTO dto);

    void changeSelfPassword(Long adminId, @NotBlank(message = "原密码不能为空", groups = AdminPasswordResetDTO.SelfReset.class) String oldPassword, @NotBlank(message = "新密码不能为空") @Size(min = 6, max = 18, message = "密码长度需在6-18位") @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,18}$", message = "密码需包含字母和数字") String newPassword);

    void addAdmin(AdminCreateDTO dto, Long superAdminId);

    /**
     * 批量删除普通管理员
     * @param adminIds 管理员ID列表
     */
    void deleteAdmins(List<Long> adminIds);
}
