package com.blogjava.service;

import cn.hutool.core.util.StrUtil;
import com.blogjava.entity.Account;
import com.blogjava.entity.Admin;
import com.blogjava.entity.User;
import com.blogjava.exception.CustomerException;
import com.blogjava.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import utils.TokenUtils;

import java.util.List;

@Service
public class UserService {
  @Resource
  UserMapper userMapper;

  public void create(User user) {
    User dbUser = userMapper.selectByUsername(user.getUsername());
    if (dbUser != null) {
      throw new CustomerException("帐号重复！");
    }
    if (StrUtil.isBlank(user.getPassword())) {
      user.setPassword("123456");
    }
    user.setRole("USER");
    userMapper.insert(user);
  }


  public void update(User user) {
    userMapper.updateById(user);
  }


  public void deleteById(Integer id) {
    userMapper.deleteById(id);
  }

  public void deleteBatch(List<User> list) {
    for (User user : list) {
      this.deleteById(user.getId());
    }
  }

  public User selectById(String id) {
    return userMapper.selectById(id);
  }

  public List<User> selectAll(){
    return userMapper.selectAll(null);
  }

  public PageInfo<User> selectPage(Integer pageNum, Integer pageSize, User user) {
    PageHelper.startPage(pageNum, pageSize);
    List<User> list = userMapper.selectAll(user);
    return PageInfo.of(list);
  }


  public User login(Account account) {
    User dbUser = userMapper.selectByUsername(account.getUsername());
    if (dbUser == null) {
      throw new CustomerException("帐号不存在");
    }
    if (!dbUser.getPassword().equals(account.getPassword())) {
      throw new CustomerException("帐号或密码错误");
    }
    // 创建TOKEN
    String token = TokenUtils.createToken(dbUser.getId() + "-" + "USER", dbUser.getPassword());
    dbUser.setToken(token);
    return dbUser;
  }

  public void register(User user) {
    this.create(user);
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
    //开始更新密码
    User user = userMapper.selectById(currentUser.getId().toString());
    user.setPassword(account.getNewPassword());
    userMapper.updateById(user);
  }

}
