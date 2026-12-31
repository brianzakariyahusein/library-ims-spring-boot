package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByMember_MemberIdOrderByLoanIdAsc(Long memberId);

    boolean existsByBook_BookId(Long bookId);

    boolean existsByMember_MemberId(Long memberId);

    boolean existsByLibrarian_LibrarianId(Long librarianId);
}
