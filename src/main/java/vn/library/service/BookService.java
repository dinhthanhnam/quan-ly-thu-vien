package vn.library.service;

import vn.library.dto.*;
import vn.library.entity.Book;
import vn.library.entity.Loan;
import vn.library.entity.User;
import vn.library.repository.BookRepository;
import vn.library.repository.LoanRepository;
import vn.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    public BookService(BookRepository bookRepository, LoanRepository loanRepository,
                       UserRepository userRepository, CloudinaryService cloudinaryService) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public BookPageResponse list(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page >= 0, size từ 1 đến 100");
        }
        Page<BookResponse> result = bookRepository.findAll(
                PageRequest.of(page, size, Sort.by("id"))).map(this::toBookResponse);
        return new BookPageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    public BookResponse get(Long id) {
        return toBookResponse(bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sách")));
    }

    public BookResponse create(BookRequest request, MultipartFile image) {
        Book book = new Book(request.getTitle(), request.getAuthor(), request.getAvailableCopies());
        if (image != null && !image.isEmpty()) {
            book.setImageUrl(cloudinaryService.uploadImage(image));
        }
        return toBookResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request, MultipartFile image) {
        Book book = findBookForUpdate(id);
        if (image != null && !image.isEmpty()) {
            book.setImageUrl(cloudinaryService.uploadImage(image));
        }
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setAvailableCopies(request.getAvailableCopies());
        return toBookResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = findBookForUpdate(id);
        if (loanRepository.existsByBookId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sách đã có lịch sử mượn, không thể xóa");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public LoanResponse borrow(Long bookId, String username) {
        Book book = findBookForUpdate(bookId);
        User user = findUser(username);
        if (loanRepository.findByUserIdAndBookIdAndReturnedAtIsNull(user.getId(), bookId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bạn đang mượn đầu sách này");
        }
        if (book.getAvailableCopies() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sách đã hết bản cho mượn");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        Loan loan = loanRepository.save(new Loan(user, book, LocalDateTime.now()));
        return toLoanResponse(loan);
    }

    @Transactional
    public LoanResponse returnBook(Long bookId, String username) {
        Book book = findBookForUpdate(bookId);
        User user = findUser(username);
        Loan loan = loanRepository.findByUserIdAndBookIdAndReturnedAtIsNull(user.getId(), bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Bạn không có phiếu đang mượn sách này"));
        loan.setReturnedAt(LocalDateTime.now());
        loanRepository.save(loan);
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        return toLoanResponse(loan);
    }

    private Book findBookForUpdate(Long id) {
        // Khóa hàng sách tới cuối transaction để hai yêu cầu không cùng sửa số bản.
        return bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sách"));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tài khoản không tồn tại"));
    }

    private BookResponse toBookResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(),
                book.getAvailableCopies(), book.getSampleCode(), book.getImageUrl());
    }

    private LoanResponse toLoanResponse(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getUser().getUsername(),
                loan.getBorrowedAt(), loan.getReturnedAt(), loan.getBook().getAvailableCopies());
    }
}
