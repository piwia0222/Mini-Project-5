package com.example.bookmanager.api.repository;

import com.example.bookmanager.api.domain.Comment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "user")
    List<Comment> findAllByBook_IdOrderByCreatedAtDescIdDesc(Long bookId);
}
