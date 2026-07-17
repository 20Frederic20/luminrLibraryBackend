package com.github._Frederic20.luminrlibrary.authors.services.implementations;

import com.github._Frederic20.luminrlibrary.authors.dtos.requests.AuthorRequest;
import com.github._Frederic20.luminrlibrary.authors.dtos.responses.AuthorResponse;
import com.github._Frederic20.luminrlibrary.authors.entities.Author;
import com.github._Frederic20.luminrlibrary.authors.mappers.AuthorMapper;
import com.github._Frederic20.luminrlibrary.authors.repositories.AuthorRepository;
import com.github._Frederic20.luminrlibrary.authors.services.interfaces.AuthorService;
import com.github._Frederic20.luminrlibrary.common.exceptions.ResourceNotFoundException;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AuthorResponse> getAllAuthors(PageRequestDTO pageRequest) {
        Pageable pageable = pageRequest.toPageable();
        Page<Author> authorsPage = authorRepository.findAll(pageable);
        List<AuthorResponse> list = authorsPage.getContent().stream()
                .map(authorMapper::toResponse)
                .collect(Collectors.toList());
        return PageResponseDTO.of(authorsPage, list);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorResponse getAuthorById(UUID id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + id));
        return authorMapper.toResponse(author);
    }

    @Override
    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = authorMapper.toEntity(request);
        Author saved = authorRepository.save(author);
        return authorMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AuthorResponse updateAuthor(UUID id, AuthorRequest request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + id));
        authorMapper.updateEntity(request, author);
        Author saved = authorRepository.save(author);
        return authorMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeleteAuthor(UUID id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + id));
        author.setDeletedAt(LocalDateTime.now());
        authorRepository.save(author);
    }
}
