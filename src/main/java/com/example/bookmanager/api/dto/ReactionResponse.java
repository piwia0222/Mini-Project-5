package com.example.bookmanager.api.dto;

import com.example.bookmanager.api.domain.BookReaction.ReactionType;

public record ReactionResponse(
        long likeCount,
        long dislikeCount,
        ReactionType myReaction
) {}