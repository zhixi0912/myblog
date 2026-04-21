package com.blog.commom.util;

import com.blog.entity.User;

/**
 * @author blogpro
 */
public class UserHolder {
    private static final ThreadLocal<User> TOKEN_HOLDER = new ThreadLocal<>();

    public static void setInfoByToken( User user) {
        TOKEN_HOLDER.set( user);
    }

    public static User getInfoByToken() {
        return TOKEN_HOLDER.get();
    }

    public static Long getUserId() {
        User user = TOKEN_HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static void clear() {
        TOKEN_HOLDER.remove();
    }

}
