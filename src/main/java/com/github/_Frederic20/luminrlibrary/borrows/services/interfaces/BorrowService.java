package com.github._Frederic20.luminrlibrary.borrows.services.interfaces;

import com.github._Frederic20.luminrlibrary.borrows.dtos.requests.BorrowBookRequest;
import com.github._Frederic20.luminrlibrary.borrows.dtos.responses.BorrowResponse;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;

import java.util.UUID;

public interface BorrowService {

    /**
     * Registers a borrow for the requester himself, or on behalf of
     * {@code request.userId} when the requester is an ADMIN or a MANAGER.
     *
     * @param requesterEmail email of the authenticated caller
     */
    BorrowResponse borrowBook(String requesterEmail, BorrowBookRequest request);
    BorrowResponse returnBook(String email, UUID borrowId);
    PageResponseDTO<BorrowResponse> getMyBorrows(String email, PageRequestDTO pageRequest);
    PageResponseDTO<BorrowResponse> getAllBorrows(PageRequestDTO pageRequest);
}
