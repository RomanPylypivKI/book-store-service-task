package com.epam.rd.autocode.spring.project.model.enums;

import lombok.Getter;

@Getter
public enum Permission {
    BOOK_WRITE("book:write"),
    BOOK_DELETE("book:delete"),
    BOOK_UPDATE("book:update"),
    BOOK_READ("book:read"),
    USER_WRITE("user:write"),
    USER_READ("user:read"),
    USER_UPDATE("user:update"),
    USER_DELETE("user:delete"),
    ORDER_WRITE("order:write"),
    ORDER_READ("order:read"),
    ORDER_UPDATE("order:update"),
    ORDER_DELETE("order:delete");



    private final String permission;

    Permission(String permission){
        this.permission = permission;
    }


}
