package com.blogjava.service;

import com.blogjava.entity.Admin;
import com.blogjava.exception.CustomerException;
import com.blogjava.mapper.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
  @Resource
  AdminMapper adminMapper;

  public String admin(String name){
    if ("admin".equals(name)){
      return "admin";
    } else  {
      throw new CustomerException("帐号错误！");
    }
  }

  public List<Admin> selectAll(){
    return adminMapper.selectAll();
  }

  public PageInfo<Admin> selectPage(Integer pageNum, Integer pageSize) {
    PageHelper.startPage(pageNum, pageSize);
    List<Admin> list = adminMapper.selectAll();
    return PageInfo.of(list);
  }
}
