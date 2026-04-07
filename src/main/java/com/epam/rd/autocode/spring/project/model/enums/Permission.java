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
    CLIENT_WRITE("client:write"),
    CLIENT_READ("client:read"),
    CLIENT_UPDATE("client:update"),
    CLIENT_DELETE("client:delete"),
    EMPLOYEE_WRITE("employee:write"),
    EMPLOYEE_READ("employee:read"),
    EMPLOYEE_UPDATE("employee:update"),
    EMPLOYEE_DELETE("employee:delete");



    private final String permission;

    Permission(String permission){
        this.permission = permission;
    }


}
