package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.model.BookItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookItemMapper {

    @Mapping(source = "book.name", target = "bookName")
    @Mapping(source = "book.id", target = "bookId")
    @Mapping(source = "book.price", target = "price")
    BookItemDTO mapToDTO(BookItem bookItem);

    @Mapping(source = "bookName", target = "book.name")
    @Mapping(source = "bookId", target = "book.id")
    @Mapping(source = "price", target = "book.price")
    BookItem mapToEntity(BookItemDTO bookItemDTO);


}
