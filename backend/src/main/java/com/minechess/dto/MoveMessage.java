package com.minechess.dto;

public record MoveMessage(
        String from,
        String to,
        String promotion
) {
}
