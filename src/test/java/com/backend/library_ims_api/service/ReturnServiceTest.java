package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.ReturnRequest;
import com.backend.library_ims_api.dto.ReturnResponse;
import com.backend.library_ims_api.entity.Book;
import com.backend.library_ims_api.entity.Loan;
import com.backend.library_ims_api.entity.LoanStatus;
import com.backend.library_ims_api.entity.Member;
import com.backend.library_ims_api.entity.Return;
import com.backend.library_ims_api.exception.BadRequestException;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.LoanRepository;
import com.backend.library_ims_api.repository.ReturnRepository;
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

class ReturnServiceTest {

    private final ReturnRepository returnRepository = mock(ReturnRepository.class);
    private final LoanRepository loanRepository = mock(LoanRepository.class);
    private final ReturnService returnService = new ReturnService(returnRepository, loanRepository);

    @Test
    void createReturnChargesFinePerLateDayAndRestoresStock() {
        Loan loan = activeLoan(10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8), 2);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(returnRepository.existsByLoan_LoanId(10L)).thenReturn(false);
        when(returnRepository.save(any(Return.class))).thenAnswer(invocation -> {
            Return returnRecord = invocation.getArgument(0);
            returnRecord.setReturnId(5L);
            return returnRecord;
        });

        ReturnResponse response = returnService.create(
                new ReturnRequest(10L, LocalDate.of(2026, 1, 11), "Good"));

        assertThat(response.returnId()).isEqualTo(5L);
        assertThat(response.loanId()).isEqualTo(10L);
        assertThat(response.memberName()).isEqualTo("Budi Santoso");
        assertThat(response.bookTitle()).isEqualTo("Clean Code");
        assertThat(response.returnDate()).isEqualTo(LocalDate.of(2026, 1, 11));
        assertThat(response.bookCondition()).isEqualTo("Good");
        assertThat(response.fine()).isEqualByComparingTo("3000.00");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getBook().getStock()).isEqualTo(3);
    }

    @Test
    void createReturnOnTimeHasZeroFine() {
        Loan loan = activeLoan(10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8), 2);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(returnRepository.existsByLoan_LoanId(10L)).thenReturn(false);
        when(returnRepository.save(any(Return.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReturnResponse response = returnService.create(
                new ReturnRequest(10L, LocalDate.of(2026, 1, 8), "Good"));

        assertThat(response.fine()).isEqualByComparingTo("0.00");
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(loan.getBook().getStock()).isEqualTo(3);
    }

    @Test
    void createReturnRejectsLoanThatWasAlreadyReturned() {
        Loan loan = activeLoan(10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8), 2);
        loan.setStatus(LoanStatus.RETURNED);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> returnService.create(new ReturnRequest(10L, null, "Good")))
                .isInstanceOf(ConflictException.class);

        assertThat(loan.getBook().getStock()).isEqualTo(2);
        verify(returnRepository, never()).save(any(Return.class));
    }

    @Test
    void createReturnRejectsReturnDateBeforeLoanDate() {
        Loan loan = activeLoan(10L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8), 2);
        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(returnRepository.existsByLoan_LoanId(10L)).thenReturn(false);

        assertThatThrownBy(() -> returnService.create(
                new ReturnRequest(10L, LocalDate.of(2025, 12, 31), "Good")))
                .isInstanceOf(BadRequestException.class);

        verify(returnRepository, never()).save(any(Return.class));
    }

    @Test
    void createReturnRejectsUnknownLoan() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> returnService.create(new ReturnRequest(99L, null, "Good")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Loan activeLoan(Long loanId, LocalDate loanDate, LocalDate dueDate, int stock) {
        Member member = new Member();
        member.setMemberId(1L);
        member.setMemberName("Budi Santoso");

        Book book = new Book();
        book.setBookId(2L);
        book.setTitle("Clean Code");
        book.setStock(stock);

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setMember(member);
        loan.setBook(book);
        loan.setLoanDate(loanDate);
        loan.setDueDate(dueDate);
        loan.setStatus(LoanStatus.ACTIVE);
        return loan;
    }
}
