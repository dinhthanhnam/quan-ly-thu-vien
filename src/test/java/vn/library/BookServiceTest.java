package vn.library;

import vn.library.dto.LoanResponse;
import vn.library.dto.BookRequest;
import vn.library.entity.Book;
import vn.library.entity.Loan;
import vn.library.entity.Role;
import vn.library.entity.User;
import vn.library.repository.BookRepository;
import vn.library.repository.LoanRepository;
import vn.library.repository.UserRepository;
import vn.library.service.BookService;
import vn.library.service.CloudinaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookServiceTest {
    private BookRepository books;
    private LoanRepository loans;
    private UserRepository users;
    private BookService service;
    private CloudinaryService cloudinary;
    private Book book;
    private User user;

    @BeforeEach
    void setUp() {
        books = mock(BookRepository.class);
        loans = mock(LoanRepository.class);
        users = mock(UserRepository.class);
        cloudinary = mock(CloudinaryService.class);
        service = new BookService(books, loans, users, cloudinary);
        book = new Book("Java", "An", 2);
        user = new User("user", "hash", Role.USER);
        ReflectionTestUtils.setField(book, "id", 1L);
        ReflectionTestUtils.setField(user, "id", 2L);
        when(books.findByIdForUpdate(1L)).thenReturn(Optional.of(book));
        when(users.findByUsername("user")).thenReturn(Optional.of(user));
        when(loans.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createWithImageStoresCloudinaryUrl() {
        var image = new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1});
        String url = "https://res.cloudinary.com/demo/image/upload/cover.jpg";
        when(cloudinary.uploadImage(image)).thenReturn(url);
        when(books.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(new BookRequest("Java", "An", 2), image);
        assertEquals(url, response.getImageUrl());
        verify(books).save(argThat(saved -> url.equals(saved.getImageUrl())));
    }

    @Test
    void updateWithoutImageKeepsExistingUrl() {
        String url = "https://res.cloudinary.com/demo/image/upload/old.jpg";
        book.setImageUrl(url);
        when(books.save(book)).thenReturn(book);

        var response = service.update(1L, new BookRequest("Java mới", "An", 3), null);
        assertEquals(url, response.getImageUrl());
        assertEquals("Java mới", response.getTitle());
        verifyNoInteractions(cloudinary);
    }

    @Test
    void updateWithImageReplacesUrl() {
        book.setImageUrl("https://res.cloudinary.com/demo/image/upload/old.jpg");
        var image = new MockMultipartFile("image", "new.jpg", "image/jpeg", new byte[]{1});
        String url = "https://res.cloudinary.com/demo/image/upload/new.jpg";
        when(cloudinary.uploadImage(image)).thenReturn(url);
        when(books.save(book)).thenReturn(book);

        var response = service.update(1L, new BookRequest("Java mới", "An", 3), image);
        assertEquals(url, response.getImageUrl());
    }

    @Test
    void failedUploadDoesNotSaveBook() {
        var image = new MockMultipartFile("image", "cover.jpg", "image/jpeg", new byte[]{1});
        when(cloudinary.uploadImage(image)).thenThrow(
                new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Không thể tải ảnh lên Cloudinary"));
        assertThrows(ResponseStatusException.class,
                () -> service.create(new BookRequest("Java", "An", 2), image));
        verify(books, never()).save(any());
    }

    @Test
    void borrowDecreasesStockAndCreatesLoan() {
        when(loans.findByUserIdAndBookIdAndReturnedAtIsNull(2L, 1L)).thenReturn(Optional.empty());
        LoanResponse response = service.borrow(1L, "user");
        assertEquals(1, book.getAvailableCopies());
        assertEquals("user", response.getUsername());
        assertNull(response.getReturnedAt());
        verify(loans).save(any(Loan.class));
    }

    @Test
    void returnIncreasesStockOnlyOnce() {
        Loan loan = new Loan(user, book, java.time.LocalDateTime.now());
        when(loans.findByUserIdAndBookIdAndReturnedAtIsNull(2L, 1L))
                .thenReturn(Optional.of(loan), Optional.empty());
        assertNotNull(service.returnBook(1L, "user").getReturnedAt());
        assertEquals(3, book.getAvailableCopies());
        var error = assertThrows(ResponseStatusException.class, () -> service.returnBook(1L, "user"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(3, book.getAvailableCopies());
        verify(loans, times(1)).save(loan);
    }

    @Test
    void duplicateBorrowDoesNotChangeStock() {
        when(loans.findByUserIdAndBookIdAndReturnedAtIsNull(2L, 1L))
                .thenReturn(Optional.of(new Loan(user, book, java.time.LocalDateTime.now())));
        var error = assertThrows(ResponseStatusException.class, () -> service.borrow(1L, "user"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(2, book.getAvailableCopies());
        verify(loans, never()).save(any());
    }

    @Test
    void outOfStockDoesNotCreateLoan() {
        book.setAvailableCopies(0);
        when(loans.findByUserIdAndBookIdAndReturnedAtIsNull(2L, 1L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.borrow(1L, "user"));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(0, book.getAvailableCopies());
        verify(loans, never()).save(any());
    }

    @Test
    void bookWithHistoryCannotBeDeleted() {
        when(loans.existsByBookId(1L)).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> service.delete(1L));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(books, never()).delete(any());
    }
}
