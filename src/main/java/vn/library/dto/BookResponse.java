package vn.library.dto;

public record BookResponse(Long id, String title, String author, int availableCopies, String sampleCode) {}
