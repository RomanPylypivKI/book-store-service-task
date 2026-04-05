package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.model.BookItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookItemMapper {

    @Mapping(source = "book.name", target = "bookName")
    BookItemDTO mapToDTO(BookItem bookItem);
    @Mapping(source = "bookName", target = "book.name")
    BookItem mapToEntity(BookItemDTO bookItemDTO);


}
