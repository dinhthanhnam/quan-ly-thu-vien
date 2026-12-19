package vn.library.repository;

import vn.library.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByBookId(Long bookId);
    Optional<Loan> findByUserIdAndBookIdAndReturnedAtIsNull(Long userId, Long bookId);
}
