package com.blogjava.service;

import com.blogjava.entity.Account;
import com.blogjava.entity.Notice;
import com.blogjava.exception.CustomerException;
import com.blogjava.mapper.NoticeMapper;
import com.blogjava.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {
  @Resource
  NoticeMapper noticeMapper;

  public void create(Notice notice) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    noticeMapper.insert(notice);
  }


  public void update(Notice notice) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    noticeMapper.updateById(notice);
  }


  public void deleteById(Integer id) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    noticeMapper.deleteById(id);
  }

  public void deleteBatch(List<Notice> list) {
    Account currentUser = TokenUtils.getCurrentUser();
    if ("USER".equals(currentUser.getRole())) {
      throw new CustomerException("500", "您的角色暂无权限该操作");
    }
    for (Notice notice : list) {
      this.deleteById(notice.getId());
    }
  }



  public List<Notice> selectAll(){
    return noticeMapper.selectAll(null);
  }

  public PageInfo<Notice> selectPage(Integer pageNum, Integer pageSize, Notice notice) {
    PageHelper.startPage(pageNum, pageSize);
    List<Notice> list = noticeMapper.selectAll(notice);
    return PageInfo.of(list);
  }



}
