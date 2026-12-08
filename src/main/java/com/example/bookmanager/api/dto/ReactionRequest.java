package com.example.bookmanager.api.dto;

import com.example.bookmanager.api.domain.BookReaction.ReactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReactionRequest {
    @NotNull(message = "반응 유형은 필수입니다.")
    private ReactionType type;
}