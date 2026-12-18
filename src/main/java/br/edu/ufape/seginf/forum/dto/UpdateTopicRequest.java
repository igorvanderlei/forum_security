package br.edu.ufape.seginf.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTopicRequest(
        @NotBlank
        @Size(min = 3, max = 120)
        String title,

        @NotBlank
        @Size(min = 10, max = 10000)
        String content
) {
}
