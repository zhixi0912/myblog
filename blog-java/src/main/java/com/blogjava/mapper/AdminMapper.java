package com.blogjava.mapper;

import com.blogjava.entity.Admin;

import java.util.List;

public interface AdminMapper {
  List<Admin> selectAll(String admin);
}
