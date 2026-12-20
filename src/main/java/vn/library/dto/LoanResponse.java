package vn.library.dto;

import java.time.LocalDateTime;

public class LoanResponse {
    private Long id;
    private Long bookId;
    private String username;
    private LocalDateTime borrowedAt;
    private LocalDateTime returnedAt;
    private int availableCopies;

    public LoanResponse() {
    }

    public LoanResponse(Long id, Long bookId, String username,
                        LocalDateTime borrowedAt, LocalDateTime returnedAt, int availableCopies) {
        this.id = id;
        this.bookId = bookId;
        this.username = username;
        this.borrowedAt = borrowedAt;
        this.returnedAt = returnedAt;
        this.availableCopies = availableCopies;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getBorrowedAt() {
        return borrowedAt;
    }

    public void setBorrowedAt(LocalDateTime borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }
}
