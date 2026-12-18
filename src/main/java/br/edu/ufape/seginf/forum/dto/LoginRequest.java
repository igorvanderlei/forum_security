package br.edu.ufape.seginf.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank
        @Size(min = 3, max = 40)
        @Pattern(regexp = "[A-Za-z0-9_]+")
        String username,

        @NotBlank
        @Size(min = 8, max = 100)
        String password
) {
}
