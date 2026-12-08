package com.example.bookmanager.api.controller;

import com.example.bookmanager.api.dto.ReactionRequest;
import com.example.bookmanager.api.dto.ReactionResponse;
import com.example.bookmanager.api.exception.LoginRequiredException;
import com.example.bookmanager.api.service.ReactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/books/{id}/reaction")
public class ReactionController {

    private final ReactionService reactionService;

    @GetMapping
    public ReactionResponse getReaction(
            @PathVariable("id") Long bookId,
            Principal principal
    ) {
        return reactionService.getReaction(
                bookId,
                principal == null ? null : principal.getName()
        );
    }

    @PutMapping
    public ReactionResponse react(
            @PathVariable("id") Long bookId,
            @Valid @RequestBody ReactionRequest request,
            Principal principal
    ) {
        return reactionService.react(
                bookId,
                authenticatedEmail(principal),
                request.getType()
        );
    }

    @DeleteMapping
    public ReactionResponse cancel(
            @PathVariable("id") Long bookId,
            Principal principal
    ) {
        return reactionService.cancel(
                bookId,
                authenticatedEmail(principal)
        );
    }

    private String authenticatedEmail(Principal principal) {
        if (principal == null || !StringUtils.hasText(principal.getName())) {
            throw new LoginRequiredException();
        }

        return principal.getName();
    }
}