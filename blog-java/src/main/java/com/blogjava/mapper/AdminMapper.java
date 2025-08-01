package com.blogjava.mapper;

import com.blogjava.entity.Admin;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AdminMapper {
  List<Admin> selectAll(Admin admin);

  void insert(Admin admin);

  @Select("select * from `admin` where username = #{username}")
  Admin selectByUsername(String username);

  void updateById(Admin admin);
}
