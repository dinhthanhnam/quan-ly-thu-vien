package vn.library.controller;

import vn.library.dto.*;
import vn.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public BookPageResponse list(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        return bookService.list(page, size);
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) {
        return bookService.get(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest request) {
        return bookService.create(request, null);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createWithImage(@Valid @RequestPart("book") BookRequest request,
                                        @RequestPart(value = "image", required = false) MultipartFile image) {
        return bookService.create(request, image);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request, null);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookResponse updateWithImage(@PathVariable Long id,
                                        @Valid @RequestPart("book") BookRequest request,
                                        @RequestPart(value = "image", required = false) MultipartFile image) {
        return bookService.update(id, request, image);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    @PostMapping("/borrow")
    public LoanResponse borrow(@Valid @RequestBody BorrowRequest request, Principal principal) {
        return bookService.borrow(request.getBookId(), principal.getName());
    }

    @PostMapping("/return")
    public LoanResponse returnBook(@Valid @RequestBody BorrowRequest request, Principal principal) {
        return bookService.returnBook(request.getBookId(), principal.getName());
    }
}
