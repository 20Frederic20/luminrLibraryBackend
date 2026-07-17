package com.github._Frederic20.luminrlibrary.borrows.services.interfaces;

import com.github._Frederic20.luminrlibrary.borrows.dtos.responses.BorrowResponse;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;

import java.util.UUID;

public interface BorrowService {
    BorrowResponse borrowBook(String email, UUID bookId);
    BorrowResponse returnBook(String email, UUID borrowId);
    PageResponseDTO<BorrowResponse> getMyBorrows(String email, PageRequestDTO pageRequest);
    PageResponseDTO<BorrowResponse> getAllBorrows(PageRequestDTO pageRequest);
}
