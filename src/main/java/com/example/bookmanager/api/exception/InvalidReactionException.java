package com.example.bookmanager.api.exception;

public class InvalidReactionException extends RuntimeException {

    public InvalidReactionException() {
        super("반응 유형은 좋아요 또는 싫어요여야 합니다.");
    }
}