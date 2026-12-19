package vn.library.dto;

import jakarta.validation.constraints.*;

public record BookRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String author,
        @NotNull @Min(0) @Max(1000000) Integer availableCopies) {}
