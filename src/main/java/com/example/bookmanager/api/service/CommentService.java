package com.example.bookmanager.api.service;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.domain.Comment;
import com.example.bookmanager.api.domain.User;
import com.example.bookmanager.api.dto.CommentResponse;
import com.example.bookmanager.api.exception.BookNotFoundException;
import com.example.bookmanager.api.repository.BookRepository;
import com.example.bookmanager.api.repository.CommentRepository;
import com.example.bookmanager.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CommentService {

    private final BookRepository bookRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentService(
            BookRepository bookRepository,
            CommentRepository commentRepository,
            UserRepository userRepository
    ) {
        this.bookRepository = bookRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> findAll(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new BookNotFoundException();
        }
        return commentRepository.findAllByBook_IdOrderByCreatedAtDescIdDesc(bookId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CommentResponse create(Long bookId, String writerEmail, String content) {
        User writer = userRepository.findByEmail(writerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "로그인 정보를 확인할 수 없습니다."));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(BookNotFoundException::new);

        Comment comment = new Comment();
        comment.setBook(book);
        comment.setUser(writer);
        comment.setContent(content);

        return toResponse(commentRepository.saveAndFlush(comment));
    }

    @Transactional
    public CommentResponse update(Long commentId, String writerEmail, String content) {
        Comment comment = findOwnedComment(commentId, writerEmail);
        comment.setContent(content);
        return toResponse(comment);
    }

    @Transactional
    public void delete(Long commentId, String writerEmail) {
        commentRepository.delete(findOwnedComment(commentId, writerEmail));
    }

    private Comment findOwnedComment(Long commentId, String writerEmail) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "해당 댓글을 찾을 수 없습니다."));
        if (!comment.getUser().getEmail().equals(writerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "댓글 작성자만 수정·삭제할 수 있습니다.");
        }
        return comment;
    }

    private CommentResponse toResponse(Comment comment) {
        User writer = comment.getUser();
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                new CommentResponse.Writer(writer.getId(), writer.getNickname()),
                comment.getCreatedAt());
    }
}
