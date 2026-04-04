package com.epam.rd.autocode.spring.project.service.mappers;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {

    BookDTO mapToDTO(Book book);
    Book mapToEntity(BookDTO bookDTO);

}
