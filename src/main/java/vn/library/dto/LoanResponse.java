package vn.library.dto;

import java.time.LocalDateTime;

public record LoanResponse(Long id, Long bookId, String username,
                           LocalDateTime borrowedAt, LocalDateTime returnedAt, int availableCopies) {}
