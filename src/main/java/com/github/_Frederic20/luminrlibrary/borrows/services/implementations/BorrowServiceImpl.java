package com.github._Frederic20.luminrlibrary.borrows.services.implementations;

import com.github._Frederic20.luminrlibrary.books.entities.Book;
import com.github._Frederic20.luminrlibrary.books.repositories.BookRepository;
import com.github._Frederic20.luminrlibrary.borrows.dtos.requests.BorrowBookRequest;
import com.github._Frederic20.luminrlibrary.borrows.dtos.responses.BorrowResponse;
import com.github._Frederic20.luminrlibrary.borrows.entities.Borrow;
import com.github._Frederic20.luminrlibrary.borrows.enums.BorrowStatus;
import com.github._Frederic20.luminrlibrary.borrows.mappers.BorrowMapper;
import com.github._Frederic20.luminrlibrary.borrows.repositories.BorrowRepository;
import com.github._Frederic20.luminrlibrary.borrows.services.interfaces.BorrowService;
import com.github._Frederic20.luminrlibrary.common.exceptions.BadRequestException;
import com.github._Frederic20.luminrlibrary.common.exceptions.ForbiddenException;
import com.github._Frederic20.luminrlibrary.common.exceptions.ResourceNotFoundException;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.roles.entities.Role;
import com.github._Frederic20.luminrlibrary.users.entities.User;
import com.github._Frederic20.luminrlibrary.users.repositories.UserRepository;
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
public class BorrowServiceImpl implements BorrowService {

    /** A book must be returned three weeks after the exact moment it was borrowed. */
    private static final int BORROW_DURATION_WEEKS = 3;

    private final BorrowRepository borrowRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BorrowMapper borrowMapper;

    @Override
    @Transactional
    public BorrowResponse borrowBook(String requesterEmail, BorrowBookRequest request) {
        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + requesterEmail));

        // The borrower is the requester himself, unless a privileged user lends on behalf of someone else
        User user = resolveBorrower(requester, request.getUserId());

        if (!user.isActive()) {
            throw new BadRequestException("User account is inactive");
        }

        UUID bookId = request.getBookId();
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        if (book.getAvailableQuantity() <= 0) {
            throw new BadRequestException("Livre indisponible: No available copies remaining.");
        }

        // Decrement stock
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookRepository.save(book);

        // Single timestamp so the due date is exactly three weeks after the borrow date
        LocalDateTime borrowedAt = LocalDateTime.now();

        Borrow borrow = Borrow.builder()
                .user(user)
                .book(book)
                .borrowDate(borrowedAt)
                .expectedReturnDate(borrowedAt.plusWeeks(BORROW_DURATION_WEEKS))
                .status(BorrowStatus.BORROWED)
                .build();

        Borrow saved = borrowRepository.save(borrow);
        return borrowMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BorrowResponse returnBook(String email, UUID borrowId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        Borrow borrow = borrowRepository.findById(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with ID: " + borrowId));

        if (borrow.getStatus() == BorrowStatus.RETURNED) {
            throw new BadRequestException("Livre déjà retourné");
        }

        // Only allow owner, MANAGER, or ADMIN to return a book
        boolean isOwner = borrow.getUser().getId().equals(user.getId());

        if (!isOwner && !hasPrivilegedRole(user)) {
            throw new ForbiddenException("You are not authorized to return this book");
        }

        Book book = borrow.getBook();
        // Increment stock
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookRepository.save(book);

        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setReturnedAt(LocalDateTime.now());
        Borrow saved = borrowRepository.save(borrow);

        return borrowMapper.toResponse(saved);
    }

    /**
     * Returns the user the borrow must be registered for.
     * A null {@code targetUserId} (or the requester's own id) means a self service borrow.
     * Lending on behalf of another member is restricted to MANAGER and ADMIN.
     */
    private User resolveBorrower(User requester, UUID targetUserId) {
        if (targetUserId == null || targetUserId.equals(requester.getId())) {
            return requester;
        }

        if (!hasPrivilegedRole(requester)) {
            throw new ForbiddenException("You are not authorized to borrow a book on behalf of another user");
        }

        return userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + targetUserId));
    }

    private boolean hasPrivilegedRole(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(role -> role.equalsIgnoreCase("MANAGER") || role.equalsIgnoreCase("ADMIN"));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<BorrowResponse> getMyBorrows(String email, PageRequestDTO pageRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        Pageable pageable = pageRequest.toPageable();
        Page<Borrow> borrowsPage = borrowRepository.findByUserId(user.getId(), pageable);
        List<BorrowResponse> list = borrowsPage.getContent().stream()
                .map(borrowMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponseDTO.of(borrowsPage, list);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<BorrowResponse> getAllBorrows(PageRequestDTO pageRequest) {
        Pageable pageable = pageRequest.toPageable();
        Page<Borrow> borrowsPage = borrowRepository.findAll(pageable);
        List<BorrowResponse> list = borrowsPage.getContent().stream()
                .map(borrowMapper::toResponse)
                .collect(Collectors.toList());

        return PageResponseDTO.of(borrowsPage, list);
    }
}
