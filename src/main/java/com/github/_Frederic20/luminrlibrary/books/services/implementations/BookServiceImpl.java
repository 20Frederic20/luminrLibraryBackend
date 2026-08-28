package com.github._Frederic20.luminrlibrary.books.services.implementations;

import com.github._Frederic20.luminrlibrary.authors.entities.Author;
import com.github._Frederic20.luminrlibrary.authors.repositories.AuthorRepository;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.CreateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.UpdateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.responses.BookResponse;
import com.github._Frederic20.luminrlibrary.books.entities.Book;
import com.github._Frederic20.luminrlibrary.books.mappers.BookMapper;
import com.github._Frederic20.luminrlibrary.books.repositories.BookRepository;
import com.github._Frederic20.luminrlibrary.books.services.interfaces.BookService;
import com.github._Frederic20.luminrlibrary.books.specifications.BookSpecification;
import com.github._Frederic20.luminrlibrary.categories.entities.Category;
import com.github._Frederic20.luminrlibrary.categories.repositories.CategoryRepository;
import com.github._Frederic20.luminrlibrary.common.exceptions.BadRequestException;
import com.github._Frederic20.luminrlibrary.common.exceptions.ResourceNotFoundException;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.publishers.entities.Publisher;
import com.github._Frederic20.luminrlibrary.publishers.repositories.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final AuthorRepository authorRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<BookResponse> getAllBooks(
            String title,
            String isbn,
            UUID categoryId,
            UUID publisherId,
            UUID authorId,
            PageRequestDTO pageRequest
    ) {
        Pageable pageable = pageRequest.toPageable();

        Specification<Book> spec = Specification.where(null);

        if (title != null) {
            spec = spec.and(BookSpecification.hasTitle(title));
        }
        if (isbn != null) {
            spec = spec.and(BookSpecification.hasIsbn(isbn));
        }
        if (categoryId != null) {
            spec = spec.and(BookSpecification.hasCategory(categoryId));
        }
        if (publisherId != null) {
            spec = spec.and(BookSpecification.hasPublisher(publisherId));
        }
        if (authorId != null) {
            spec = spec.and(BookSpecification.hasAuthor(authorId));
        }

        Page<Book> booksPage = bookRepository.findAll(spec, pageable);
        List<BookResponse> responses = booksPage.getContent().stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponseDTO.of(booksPage, responses);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional
    public BookResponse createBook(CreateBookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BadRequestException("A book with ISBN " + request.getIsbn() + " already exists.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with ID: " + request.getPublisherId()));

        Set<Author> authors = new HashSet<>();
        if (request.getAuthorIds() != null) {
            for (UUID authorId : request.getAuthorIds()) {
                Author author = authorRepository.findById(authorId)
                        .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + authorId));
                authors.add(author);
            }
        }

        Book book = bookMapper.toEntity(request);
        book.setCategory(category);
        book.setPublisher(publisher);
        book.setAuthors(authors);
        book.setAvailableQuantity(request.getQuantity());

        Book saved = bookRepository.save(book);
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse updateBook(UUID id, UpdateBookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with ID: " + request.getPublisherId()));

        Set<Author> authors = new HashSet<>();
        if (request.getAuthorIds() != null) {
            for (UUID authorId : request.getAuthorIds()) {
                Author author = authorRepository.findById(authorId)
                        .orElseThrow(() -> new ResourceNotFoundException("Author not found with ID: " + authorId));
                authors.add(author);
            }
        }

        int oldQuantity = book.getQuantity();
        int oldAvailable = book.getAvailableQuantity();
        int currentlyBorrowed = oldQuantity - oldAvailable;

        if (request.getQuantity() < currentlyBorrowed) {
            throw new BadRequestException("New quantity (" + request.getQuantity() +
                    ") cannot be less than currently borrowed books (" + currentlyBorrowed + ").");
        }

        bookMapper.updateEntity(request, book);
        book.setCategory(category);
        book.setPublisher(publisher);
        book.setAuthors(authors);
        book.setAvailableQuantity(request.getQuantity() - currentlyBorrowed);

        Book saved = bookRepository.save(book);
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeleteBook(UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
        book.setDeletedAt(LocalDateTime.now());
        bookRepository.save(book);
    }
}
