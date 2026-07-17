package com.github._Frederic20.luminrlibrary.books.specifications;

import com.github._Frederic20.luminrlibrary.books.entities.Book;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class BookSpecification {

    public static Specification<Book> hasTitle(String title) {
        return (root, query, cb) -> {
            if (title == null || title.trim().isEmpty()) {
                return null;
            }
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }

    public static Specification<Book> hasIsbn(String isbn) {
        return (root, query, cb) -> {
            if (isbn == null || isbn.trim().isEmpty()) {
                return null;
            }
            return cb.equal(root.get("isbn"), isbn);
        };
    }

    public static Specification<Book> hasCategory(UUID categoryId) {
        return (root, query, cb) -> {
            if (categoryId == null) {
                return null;
            }
            return cb.equal(root.get("category").get("id"), categoryId);
        };
    }

    public static Specification<Book> hasPublisher(UUID publisherId) {
        return (root, query, cb) -> {
            if (publisherId == null) {
                return null;
            }
            return cb.equal(root.get("publisher").get("id"), publisherId);
        };
    }

    public static Specification<Book> hasAuthor(UUID authorId) {
        return (root, query, cb) -> {
            if (authorId == null) {
                return null;
            }
            return cb.equal(root.join("authors").get("id"), authorId);
        };
    }
}
