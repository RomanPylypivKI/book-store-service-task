package com.epam.rd.autocode.spring.project.model.enums;

import lombok.Getter;

@Getter
public enum Permission {
    BOOK_WRITE("book:write"),
    BOOK_DELETE("book:delete"),
    BOOK_UPDATE("book:update"),
    BOOK_READ("book:read"),
    ORDER_WRITE("order:write"),
    ORDER_READ("order:read"),
    ORDER_UPDATE("order:update"),
    ORDER_DELETE("order:delete"),
    USER_WRITE("user:write"),
    USER_READ("user:read"),
    USER_UPDATE("user:update"),
    USER_DELETE("user:delete"),
    NO_PERMISSION("no_permission");



    private final String permission;

    Permission(String permission){
        this.permission = permission;
    }


}
