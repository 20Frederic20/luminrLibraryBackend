package com.github._Frederic20.luminrlibrary.borrows.entities;

import com.github._Frederic20.luminrlibrary.books.entities.Book;
import com.github._Frederic20.luminrlibrary.common.entities.BaseEntity;
import com.github._Frederic20.luminrlibrary.borrows.enums.BorrowStatus;
import com.github._Frederic20.luminrlibrary.users.entities.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrows")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Borrow extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "borrow_date", nullable = false)
    private LocalDateTime borrowDate;

    @Column(name = "expected_return_date", nullable = false)
    private LocalDateTime expectedReturnDate;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BorrowStatus status;
}
