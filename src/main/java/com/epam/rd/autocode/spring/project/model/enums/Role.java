package com.epam.rd.autocode.spring.project.model.enums;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public enum Role {
    ADMIN(Set.of(Permission.BOOK_UPDATE, Permission.BOOK_WRITE, Permission.BOOK_READ, Permission.BOOK_DELETE,
            Permission.USER_READ, Permission.USER_WRITE, Permission.USER_UPDATE, Permission.USER_DELETE,
            Permission.ORDER_READ, Permission.ORDER_WRITE, Permission.ORDER_UPDATE, Permission.ORDER_DELETE)),
    EMPLOYEE(Set.of(Permission.BOOK_READ, Permission.ORDER_READ, Permission.USER_READ, Permission.USER_UPDATE,
            Permission.ORDER_UPDATE, Permission.ORDER_DELETE, Permission.ORDER_WRITE)),
    CLIENT(Set.of(Permission.BOOK_READ, Permission.ORDER_READ, Permission.ORDER_WRITE)),
    NO_ACTIVE(Set.of(Permission.NO_PERMISSION));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions){
        this.permissions = permissions;
    }

    public List<SimpleGrantedAuthority> getAuthorities(){
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission.getPermission())));
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }

}
