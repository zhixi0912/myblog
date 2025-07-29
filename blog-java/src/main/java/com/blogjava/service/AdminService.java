package com.blogjava.service;

import com.blogjava.exception.CustomerException;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
  public String admin(String name){
    if ("admin".equals(name)){
      return "admin";
    } else  {
      throw new CustomerException("帐号错误！");
    }
  }
}
