package com.github._Frederic20.luminrlibrary.borrows.repositories;

import com.github._Frederic20.luminrlibrary.borrows.entities.Borrow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BorrowRepository extends JpaRepository<Borrow, UUID>, JpaSpecificationExecutor<Borrow> {
    Page<Borrow> findByUserId(UUID userId, Pageable pageable);
}
