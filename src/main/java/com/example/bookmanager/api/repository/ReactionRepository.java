package com.example.bookmanager.api.repository;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.BookReaction;
import com.example.bookmanager.api.domain.BookReaction.ReactionType;
import com.example.bookmanager.api.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReactionRepository
        extends JpaRepository<BookReaction, Long> {

    Optional<BookReaction> findByBookAndUser(Book book, User user);

    long countByBookAndType(Book book, ReactionType type);
}