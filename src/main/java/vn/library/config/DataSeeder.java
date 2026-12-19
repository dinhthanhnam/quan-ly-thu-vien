package vn.library.config;

import vn.library.entity.Book;
import vn.library.entity.Role;
import vn.library.entity.User;
import vn.library.repository.BookRepository;
import vn.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, BookRepository bookRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUser("admin", "Admin123!", Role.ADMIN);
        seedUser("user", "User123!", Role.USER);
        seedBook("JAVA_BASIC", "Java căn bản", "Nguyễn Văn An", 5);
        seedBook("SPRING_BASIC", "Spring Boot thực hành", "Trần Minh", 3);
        seedBook("SQL_BASIC", "SQL nhập môn", "Lê Thanh", 4);
    }

    private void seedUser(String username, String password, Role role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            userRepository.save(new User(username, passwordEncoder.encode(password), role));
        }
    }

    private void seedBook(String code, String title, String author, int copies) {
        if (!bookRepository.existsBySampleCode(code)) {
            bookRepository.save(new Book(title, author, copies, code));
        }
    }
}
