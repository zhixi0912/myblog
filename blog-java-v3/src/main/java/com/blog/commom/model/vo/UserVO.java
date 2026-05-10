package com.blog.commom.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String genderName;
    private String phone;
    private String email;
    private String intro;
    private Integer status;
    private String statusName;
    private LocalDateTime lastLoginTime;
    private String lastLoginIp;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

