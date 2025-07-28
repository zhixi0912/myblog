package com.blogjava.mapper;

import com.blogjava.entity.User;
import java.util.List;
public interface UserMapper {
  @Select("SELECT * FROM user")
  List<User> list();
}
