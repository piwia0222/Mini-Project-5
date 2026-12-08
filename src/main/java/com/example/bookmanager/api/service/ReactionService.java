package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.BookReaction;
import com.example.bookmanager.api.domain.BookReaction.ReactionType;
import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.dto.ReactionResponse;
import com.example.bookmanager.api.exception.BookNotFoundException;
import com.example.bookmanager.api.exception.InvalidReactionException;
import com.example.bookmanager.api.exception.LoginRequiredException;
import com.example.bookmanager.api.repository.BookRepository;
import com.example.bookmanager.api.repository.ReactionRepository;
import com.example.bookmanager.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ReactionResponse getReaction(Long bookId, String email) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(BookNotFoundException::new);

        ReactionType myReaction = null;
        if (email != null && !email.isBlank()) {
            myReaction = userRepository.findByEmail(email)
                    .flatMap(user -> reactionRepository.findByBookAndUser(book, user))
                    .map(BookReaction::getType)
                    .orElse(null);
        }

        return new ReactionResponse(
                reactionRepository.countByBookAndType(book, ReactionType.LIKE),
                reactionRepository.countByBookAndType(book, ReactionType.DISLIKE),
                myReaction
        );
    }

    @Transactional
    public ReactionResponse react(Long bookId, String email, ReactionType type) {
        if (type == null) {
            throw new InvalidReactionException();
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(LoginRequiredException::new);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(BookNotFoundException::new);

        BookReaction reaction = reactionRepository.findByBookAndUser(book, user)
                .orElseGet(() -> {
                    BookReaction newReaction = new BookReaction();
                    newReaction.setBook(book);
                    newReaction.setUser(user);
                    return newReaction;
                });

        reaction.setType(type);
        reactionRepository.saveAndFlush(reaction);

        return new ReactionResponse(
                reactionRepository.countByBookAndType(book, ReactionType.LIKE),
                reactionRepository.countByBookAndType(book, ReactionType.DISLIKE),
                reaction.getType()
        );
    }

    @Transactional
    public ReactionResponse cancel(Long bookId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(LoginRequiredException::new);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(BookNotFoundException::new);

        reactionRepository.findByBookAndUser(book, user)
                .ifPresent(reactionRepository::delete);

        reactionRepository.flush();

        return new ReactionResponse(
                reactionRepository.countByBookAndType(book, ReactionType.LIKE),
                reactionRepository.countByBookAndType(book, ReactionType.DISLIKE),
                null
        );
    }
}