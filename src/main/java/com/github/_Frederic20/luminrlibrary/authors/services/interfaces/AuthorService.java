package com.github._Frederic20.luminrlibrary.authors.services.interfaces;

import com.github._Frederic20.luminrlibrary.authors.dtos.requests.AuthorRequest;
import com.github._Frederic20.luminrlibrary.authors.dtos.responses.AuthorResponse;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;

import java.util.UUID;

public interface AuthorService {
    PageResponseDTO<AuthorResponse> getAllAuthors(PageRequestDTO pageRequest);
    AuthorResponse getAuthorById(UUID id);
    AuthorResponse createAuthor(AuthorRequest request);
    AuthorResponse updateAuthor(UUID id, AuthorRequest request);
    void softDeleteAuthor(UUID id);
}
