package com.epam.rd.autocode.spring.project.model.enums;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public enum Role {
    ADMIN(Set.of(Permission.BOOK_UPDATE, Permission.BOOK_WRITE, Permission.BOOK_READ, Permission.BOOK_DELETE,
            Permission.CLIENT_READ, Permission.CLIENT_WRITE, Permission.CLIENT_UPDATE, Permission.CLIENT_DELETE,
            Permission.EMPLOYEE_READ, Permission.EMPLOYEE_WRITE, Permission.EMPLOYEE_UPDATE, Permission.EMPLOYEE_DELETE,
            Permission.ORDER_READ, Permission.ORDER_WRITE, Permission.ORDER_UPDATE, Permission.ORDER_DELETE)),
    EMPLOYEE(Set.of(Permission.BOOK_READ, Permission.ORDER_READ, Permission.CLIENT_READ, Permission.ORDER_UPDATE,
            Permission.ORDER_DELETE, Permission.ORDER_WRITE)),
    CLIENT(Set.of(Permission.BOOK_READ, Permission.ORDER_READ, Permission.ORDER_WRITE, Permission.EMPLOYEE_READ));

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
