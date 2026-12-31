package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.LoanRequest;
import com.backend.library_ims_api.dto.LoanResponse;
import com.backend.library_ims_api.entity.Book;
import com.backend.library_ims_api.entity.Librarian;
import com.backend.library_ims_api.entity.Loan;
import com.backend.library_ims_api.entity.LoanStatus;
import com.backend.library_ims_api.entity.Member;
import com.backend.library_ims_api.exception.BadRequestException;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.repository.BookRepository;
import com.backend.library_ims_api.repository.LibrarianRepository;
import com.backend.library_ims_api.repository.LoanRepository;
import com.backend.library_ims_api.repository.MemberRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoanServiceTest {

    private final LoanRepository loanRepository = mock(LoanRepository.class);
    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final BookRepository bookRepository = mock(BookRepository.class);
    private final LibrarianRepository librarianRepository = mock(LibrarianRepository.class);
    private final LoanService loanService = new LoanService(
            loanRepository, memberRepository, bookRepository, librarianRepository);

    @Test
    void createLoanDecrementsStockAndDefaultsDueDate() {
        Member member = member(1L, "Budi Santoso");
        Book book = book(2L, "Clean Code", 3);
        Librarian librarian = librarian(7L, "Administrator");
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(librarianRepository.findById(7L)).thenReturn(Optional.of(librarian));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setLoanId(10L);
            return loan;
        });

        LocalDate loanDate = LocalDate.of(2026, 12, 29);
        LoanResponse response = loanService.create(new LoanRequest(1L, 2L, loanDate, null), 7L);

        assertThat(response.loanId()).isEqualTo(10L);
        assertThat(response.memberName()).isEqualTo("Budi Santoso");
        assertThat(response.bookTitle()).isEqualTo("Clean Code");
        assertThat(response.librarianId()).isEqualTo(7L);
        assertThat(response.loanDate()).isEqualTo(loanDate);
        assertThat(response.dueDate()).isEqualTo(loanDate.plusDays(7));
        assertThat(response.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(book.getStock()).isEqualTo(2);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void createLoanRejectsWhenStockIsEmpty() {
        Member member = member(1L, "Budi Santoso");
        Book book = book(2L, "Clean Code", 0);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(librarianRepository.findById(7L)).thenReturn(Optional.of(librarian(7L, "Administrator")));

        assertThatThrownBy(() -> loanService.create(new LoanRequest(1L, 2L, null, null), 7L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Stok buku");

        assertThat(book.getStock()).isZero();
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void createLoanRejectsDueDateBeforeLoanDate() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member(1L, "Budi Santoso")));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book(2L, "Clean Code", 2)));
        when(librarianRepository.findById(7L)).thenReturn(Optional.of(librarian(7L, "Administrator")));

        LocalDate loanDate = LocalDate.of(2026, 12, 29);
        assertThatThrownBy(() -> loanService.create(
                new LoanRequest(1L, 2L, loanDate, loanDate.minusDays(1)), 7L))
                .isInstanceOf(BadRequestException.class);

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void findByIdReportsActiveLoanAsOverdueAfterDueDate() {
        Loan loan = new Loan();
        loan.setLoanId(10L);
        loan.setMember(member(1L, "Budi Santoso"));
        loan.setBook(book(2L, "Clean Code", 2));
        loan.setLibrarian(librarian(7L, "Administrator"));
        loan.setLoanDate(LocalDate.now().minusDays(10));
        loan.setDueDate(LocalDate.now().minusDays(3));
        loan.setStatus(LoanStatus.ACTIVE);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThat(loanService.findById(10L).status()).isEqualTo(LoanStatus.OVERDUE);
    }

    private Member member(Long id, String name) {
        Member member = new Member();
        member.setMemberId(id);
        member.setMemberName(name);
        return member;
    }

    private Book book(Long id, String title, int stock) {
        Book book = new Book();
        book.setBookId(id);
        book.setTitle(title);
        book.setStock(stock);
        return book;
    }

    private Librarian librarian(Long id, String name) {
        Librarian librarian = new Librarian();
        librarian.setLibrarianId(id);
        librarian.setLibrarianName(name);
        return librarian;
    }
}
