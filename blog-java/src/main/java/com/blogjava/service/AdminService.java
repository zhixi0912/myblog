package com.blogjava.service;

import cn.hutool.core.util.StrUtil;
import com.blogjava.entity.Account;
import com.blogjava.entity.Admin;
import com.blogjava.exception.CustomerException;
import com.blogjava.mapper.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.blogjava.utils.TokenUtils;

import java.util.List;

@Service
public class AdminService {
  @Resource
  AdminMapper adminMapper;

  public void create(Admin admin) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    Admin dbAdmin = adminMapper.selectByUsername(admin.getUsername());
    if (dbAdmin != null) {
      throw new CustomerException("帐号重复！");
    }
    if (StrUtil.isBlank(admin.getPassword())) {
      admin.setPassword("123456");
    }
//    admin.setRole("ADMIN");
    adminMapper.insert(admin);
  }


  public void update(Admin admin) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    adminMapper.updateById(admin);
  }


  public void deleteById(Integer id) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    adminMapper.deleteById(id);
  }

  public void deleteBatch(List<Admin> list) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    for (Admin admin : list) {
      this.deleteById(admin.getId());
    }
  }

  public Admin selectById(String id) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    return adminMapper.selectById(id);
  }

  public List<Admin> selectAll(){
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    return adminMapper.selectAll(null);
  }

  public PageInfo<Admin> selectPage(Integer pageNum, Integer pageSize, Admin admin) {
//    Account currentUser = TokenUtils.getCurrentUser();
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    // 开启分布查询
    PageHelper.startPage(pageNum, pageSize);
    List<Admin> list = adminMapper.selectAll(admin);
    return PageInfo.of(list);
  }


  public Admin login(Account account) {
    Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
    if (dbAdmin == null) {
      throw new CustomerException("帐号不存在");
    }
    if (!dbAdmin.getPassword().equals(account.getPassword())) {
      throw new CustomerException("帐号或密码错误");
    }
    // 创建TOKEN
    String token = TokenUtils.createToken(dbAdmin.getId() + "-" + "ADMIN", dbAdmin.getPassword());
    dbAdmin.setToken(token);
    return dbAdmin;
  }


  public void updatePassword(Account account) {
    // 先判断新密码和确认密码是否一致
    if (!account.getNewPassword().equals(account.getNew2Password())) {
      throw new CustomerException("500", "您两次输入的密码不一致");
    }

    // 校检一下原密码是否正确
    Account currentUser = TokenUtils.getCurrentUser();
    if (!account.getPassword().equals(currentUser.getPassword())) {
      throw new CustomerException("500", "原密码输入错误");
    }
//    System.out.println(currentUser.getId());
    //开始更新密码
    Admin admin = adminMapper.selectById(currentUser.getId().toString());
    admin.setPassword(account.getNewPassword());
    adminMapper.updateById(admin);
  }
}
