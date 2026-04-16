package com.blog.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 管理员表 前端控制器
 * </p>
 *
 * @author 知兮
 * @since 2024-03-07
 */
@RestController
@RequestMapping("/administrator")
@CrossOrigin( origins="*")
@Tag(name = "管理员表", description = "管理员表接口")
public class AdministratorController {
//    @Operation(summary = "管理员登录")
//    @PostMapping("/login")
//    public Administrator getAdministrator(Administrator administrator){
//        return administrator;
//    }
}
