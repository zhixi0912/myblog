package com.blog.service.impl;

import com.blog.entity.Administrator;
import com.blog.mapper.AdministratorMapper;
import com.blog.service.AdministratorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 管理员表 服务实现类
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
@Service
public class AdministratorServiceImpl extends ServiceImpl<AdministratorMapper, Administrator> implements AdministratorService {

}
