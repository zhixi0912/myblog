package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.commom.enumerate.AdminTypeEnum;
import com.blog.commom.exception.BusinessException;
import com.blog.commom.model.PageInfo;
import com.blog.commom.model.dto.AdminCreateDTO;
import com.blog.commom.model.dto.AdminEditDTO;
import com.blog.commom.model.dto.AdminQueryDTO;
import com.blog.commom.model.vo.AdminVO;
import com.blog.commom.util.PasswordUtil;
import com.blog.entity.Admin;
import com.blog.mapper.AdministratorMapper;
import com.blog.service.AdminManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminManageServiceImpl implements AdminManageService {

    @Autowired
    private AdministratorMapper administratorMapper;

//    @Autowired
//    private PasswordUtil PasswordUtil; // 自定义密码加密工具

    // 超级管理员：查询管理员列表
    @Override
    public PageInfo<AdminVO, ?> listAdmin(AdminQueryDTO queryDTO) {
        // 分页查询（MyBatis-Plus示例）
        Page<Admin> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getId() != null, Admin::getId, queryDTO.getId())
                .like(StringUtils.isNotBlank(queryDTO.getUsername()), Admin::getUsername, queryDTO.getUsername())
                .eq(queryDTO.getAdminType() != null, Admin::getAdminType, queryDTO.getAdminType())
                .eq(queryDTO.getStatus() != null, Admin::getStatus, queryDTO.getStatus())
                .orderByDesc(Admin::getCreateTime);

        String keywords = queryDTO.getKeywords();
        if (StringUtils.isNotBlank(keywords)) {
            wrapper.and(w -> w
                    .like(Admin::getUsername, keywords)
                    .or()
                    .like(Admin::getNickname, keywords)
                    .or()
                    .like(Admin::getPhone, keywords)
                    .or()
                    .like(Admin::getEmail, keywords)
                    .or()
                    .like(Admin::getIntro, keywords)
            );
        }

        Page<Admin> adminPage = administratorMapper.selectPage(page, wrapper);
        // 转换为VO（过滤密码等敏感字段）
        List<AdminVO> voList = adminPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageInfo<>(voList, adminPage.getTotal(), queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    // 超级管理员：重置普通管理员密码
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetAdminPassword(Long adminId, Long superAdminId) {
        // 1. 查询被重置管理员
        Admin admin = administratorMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        // 2. 校验：不能重置超级管理员密码
        if (AdminTypeEnum.SUPER_ADMIN.getCode().equals(admin.getAdminType())) {
            throw new BusinessException("不可重置超级管理员密码");
        }
        // 3. 密码加密：默认重置为 123456
        String encodedPwd = PasswordUtil.encode("123456");

        // 4. 更新密码
        Admin updateAdmin = new Admin();
        updateAdmin.setId(adminId);
        updateAdmin.setPassword(encodedPwd);
        administratorMapper.updateById(updateAdmin);

        log.info("超级管理员{}重置普通管理员{}密码为 123456", superAdminId, adminId);
    }


    // 超级管理员：编辑普通管理员信息
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editAdminBySuper(AdminEditDTO dto) {
        Admin admin = administratorMapper.selectById(dto.getId());
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        // 校验：不能修改超级管理员信息
        if (AdminTypeEnum.SUPER_ADMIN.getCode().equals(admin.getAdminType())) {
            throw new BusinessException("不可修改超级管理员信息");
        }
        // 组装更新字段（仅允许超级管理员修改的字段）
        Admin updateAdmin = new Admin();
        updateAdmin.setId(dto.getId());
        updateAdmin.setNickname(dto.getNickname());
        updateAdmin.setAvatar(dto.getAvatar());
        updateAdmin.setPhone(dto.getPhone());
        updateAdmin.setEmail(dto.getEmail());
        updateAdmin.setIntro(dto.getIntro());
        updateAdmin.setStatus(dto.getStatus());
        // 禁止将普通管理员改为超级管理员
        if (dto.getAdminType() != null && AdminTypeEnum.SUPER_ADMIN.getCode().equals(dto.getAdminType())) {
            throw new BusinessException("不可将普通管理员改为超级管理员");
        }
        updateAdmin.setAdminType(dto.getAdminType());
        administratorMapper.updateById(updateAdmin);
    }

    // 普通管理员：编辑自己的信息
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSelfInfo(AdminEditDTO dto) {
        Admin updateAdmin = new Admin();
        updateAdmin.setId(dto.getId());
        // 普通管理员仅可修改自己的非权限字段
        updateAdmin.setNickname(dto.getNickname());
        updateAdmin.setAvatar(dto.getAvatar());
        updateAdmin.setPhone(dto.getPhone());
        updateAdmin.setEmail(dto.getEmail());
        updateAdmin.setIntro(dto.getIntro());
        administratorMapper.updateById(updateAdmin);
    }

    // 普通管理员：修改自己的密码
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeSelfPassword(Long adminId, String oldPassword, String newPassword) {
        Admin admin = administratorMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        // 校验原密码
        if (!PasswordUtil.matches(oldPassword, admin.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        // 加密新密码并更新
        String encodedPwd = PasswordUtil.encode(newPassword);
        Admin updateAdmin = new Admin();
        updateAdmin.setId(adminId);
        updateAdmin.setPassword(encodedPwd);
//        updateAdmin.setPasswordResetTime(new Date());
//        updateAdmin.setPasswordResetBy(adminId); // 自己重置自己
        administratorMapper.updateById(updateAdmin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAdmin(AdminCreateDTO dto, Long superAdminId) {
        // 1. 校验用户名是否已存在 (防止唯一索引报错)
        LambdaQueryWrapper<Admin> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Admin::getUsername, dto.getUsername());
        if (administratorMapper.selectCount(checkWrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 组装实体对象
        Admin admin = new Admin();
        admin.setUsername(dto.getUsername());

        // 3. 密码加密：默认初始密码为 123456
        String encodedPwd = PasswordUtil.encode("123456");
        admin.setPassword(encodedPwd);

        // 4. 填充基本信息
        admin.setNickname(dto.getNickname());
        admin.setAvatar(dto.getAvatar());
        admin.setPhone(dto.getPhone());
        admin.setEmail(dto.getEmail());
        admin.setIntro(dto.getIntro());
        Date now = new Date();
        admin.setCreateTime(now);
        // 5. 设置强制默认值 (防止前端绕过)
        // 强制设为普通管理员
        admin.setAdminType(AdminTypeEnum.NORMAL_ADMIN.getCode());
        // 强制设为启用状态
        admin.setStatus(1);

        // 6. 插入数据库
        administratorMapper.insert(admin);

//        log.info("超级管理员{}创建了新普通管理员{}", dto.getUsername());
    }

    // 通用方法：查询管理员信息（过滤敏感字段）
    @Override
    public AdminVO getAdminById(Long adminId) {
        Admin admin = administratorMapper.selectById(adminId);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }
        return convertToVO(admin);
    }

    // 工具方法：Admin转VO（过滤密码）
    private AdminVO convertToVO(Admin admin) {
        AdminVO vo = new AdminVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setNickname(admin.getNickname());
        vo.setAvatar(admin.getAvatar());
        vo.setPhone(admin.getPhone());
        vo.setEmail(admin.getEmail());
        vo.setIntro(admin.getIntro());
        vo.setAdminType(admin.getAdminType());
        vo.setAdminTypeName(AdminTypeEnum.getDescByCode(admin.getAdminType()));
        vo.setStatus(admin.getStatus());
        vo.setLastLoginTime(admin.getLastLoginTime());
        vo.setCreateTime(admin.getCreateTime());
        return vo;
    }

    // 超级管理员：批量删除普通管理员
    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务，保证要么全删成功，要么全不删
    public void deleteAdmins(List<Long> adminIds) {
        for (Long adminId : adminIds) {
            // 1. 校验管理员是否存在
            Admin admin = administratorMapper.selectById(adminId);
            if (admin == null) {
                throw new BusinessException("管理员ID " + adminId + " 不存在");
            }

            // 2. 核心校验：禁止删除超级管理员
            if (AdminTypeEnum.SUPER_ADMIN.getCode().equals(admin.getAdminType())) {
                throw new BusinessException("不可删除超级管理员账号");
            }

            // 3. 执行删除
            administratorMapper.deleteById(adminId);
            log.info("已删除普通管理员，ID: {}", adminId);
        }
    }
}
