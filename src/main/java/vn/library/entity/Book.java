package vn.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private int availableCopies;

    @Column(length = 2048)
    private String imageUrl;

    // Khóa cố định của sách mẫu, dùng để nhận diện khi khởi động lại.
    @Column(unique = true, length = 50)
    private String sampleCode;

    protected Book() {}

    public Book(String title, String author, int availableCopies) {
        this.title = title;
        this.author = author;
        this.availableCopies = availableCopies;
    }

    public Book(String title, String author, int availableCopies, String sampleCode) {
        this(title, author, availableCopies);
        this.sampleCode = sampleCode;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getAvailableCopies() { return availableCopies; }
    public String getImageUrl() { return imageUrl; }
    public String getSampleCode() { return sampleCode; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
}
