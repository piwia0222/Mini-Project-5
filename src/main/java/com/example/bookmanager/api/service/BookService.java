package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.exception.BookNotFoundException;
import com.example.bookmanager.api.repository.BookRepository;
import com.example.bookmanager.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // ===== 미션 3: 조회 =====

    @Transactional(readOnly = true)
    public List<Book> findAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll();
        }
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword);
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(BookNotFoundException::new);
    }

    // ===== 미션 4: 등록 / 부분 수정 / 삭제 =====

    @Transactional
    public Book create(Book book, String email) {
        User user = userRepository
            .findByEmail(email)
            .orElseThrow(() -> new 
                ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."));
        book.setUser(user);
        return bookRepository.save(book);
    }

    @Transactional
    public Book update(Long id, Book request, String email) {
        Book book = findById(id);
        checkOwner(book, email);

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getContent() != null) {
            book.setContent(request.getContent());
        }
        if (request.getCoverImageUrl() != null) {
            book.setCoverImageUrl(request.getCoverImageUrl());
        }
        return bookRepository.save(book);
    }

    @Transactional
    public void delete(Long id, String email) {
        Book book = findById(id);   // 없는 id면 예외
        checkOwner(book, email);
        bookRepository.delete(book);
    }

    // 현재 로그인한 User가 Book의 작성자인지 체크하는 메서드
    private void checkOwner(Book book, String email) {
        if (book.getUser() == null || !book.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "작성자만 수정·삭제할 수 있습니다.");
        }
    }
}