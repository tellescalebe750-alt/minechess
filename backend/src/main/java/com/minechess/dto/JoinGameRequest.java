package com.minechess.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinGameRequest(
        @NotBlank String shareCode
) {
}
