package com.github._Frederic20.luminrlibrary.borrows.mappers;

import com.github._Frederic20.luminrlibrary.books.mappers.BookMapper;
import com.github._Frederic20.luminrlibrary.borrows.entities.Borrow;
import com.github._Frederic20.luminrlibrary.borrows.dtos.responses.BorrowResponse;
import com.github._Frederic20.luminrlibrary.users.mappers.UserMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {UserMapper.class, BookMapper.class})
public interface BorrowMapper {
    BorrowResponse toResponse(Borrow borrow);
}
