package com.example.bookmanager.api.controller;

import com.example.bookmanager.api.domain.Book;
import com.example.bookmanager.api.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> findAll(@RequestParam(name = "keyword", required = false) String keyword) {
        return bookService.findAll(keyword);
    }

    @GetMapping("/{id}")
    public Book findById(@PathVariable("id") Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody BookRequest request, Principal principal) {
        if (request.coverImageUrl() != null && !request.coverImageUrl().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "표지 저장 기능이 아직 연결되지 않았습니다.");
        }
        return bookService.create(request.toBook(), principal.getName());
    }

    @PatchMapping("/{id}")
    public Book update(@PathVariable("id") Long id, @RequestBody BookRequest request, Principal principal) {
        if (request.coverImageUrl() != null && !request.coverImageUrl().startsWith("data:image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "표지는 이미지 Data URL이어야 합니다.");
        }
        if (request.title() != null && !StringUtils.hasText(request.title())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제목은 비워둘 수 없습니다.");
        }
        if (request.content() != null && !StringUtils.hasText(request.content())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "내용은 비워둘 수 없습니다.");
        }
        return bookService.update(id, request.toBook(), principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, Principal principal) {
        bookService.delete(id, principal.getName());
    }

    public record BookRequest(
            @NotBlank(message = "제목은 비워둘 수 없습니다.") String title,
            String author,
            @NotBlank(message = "내용은 비워둘 수 없습니다.") String content,
            String coverImageUrl
    ) {
        private Book toBook() {
            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setContent(content);
            book.setCoverImageUrl(coverImageUrl);
            return book;
        }
    }
}
