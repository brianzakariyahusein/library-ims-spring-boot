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
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.BookRepository;
import com.backend.library_ims_api.repository.LibrarianRepository;
import com.backend.library_ims_api.repository.LoanRepository;
import com.backend.library_ims_api.repository.MemberRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private static final int DEFAULT_LOAN_DAYS = 7;

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final LibrarianRepository librarianRepository;

    public LoanService(LoanRepository loanRepository,
                       MemberRepository memberRepository,
                       BookRepository bookRepository,
                       LibrarianRepository librarianRepository) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.librarianRepository = librarianRepository;
    }

    @Transactional
    public LoanResponse create(LoanRequest request, Long librarianId) {
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member tidak ditemukan dengan id: " + request.memberId()));
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Buku tidak ditemukan dengan id: " + request.bookId()));
        Librarian librarian = librarianRepository.findById(librarianId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Librarian tidak ditemukan dengan id: " + librarianId));

        LocalDate loanDate = request.loanDate() == null ? LocalDate.now() : request.loanDate();
        LocalDate dueDate = request.dueDate() == null ? loanDate.plusDays(DEFAULT_LOAN_DAYS) : request.dueDate();

        if (dueDate.isBefore(loanDate)) {
            throw new BadRequestException("Tanggal jatuh tempo tidak boleh sebelum tanggal peminjaman");
        }

        if (book.getStock() == null || book.getStock() <= 0) {
            throw new ConflictException("Stok buku \"" + book.getTitle() + "\" tidak tersedia");
        }

        book.setStock(book.getStock() - 1);

        Loan loan = new Loan();
        loan.setMember(member);
        loan.setLibrarian(librarian);
        loan.setBook(book);
        loan.setLoanDate(loanDate);
        loan.setDueDate(dueDate);
        loan.setStatus(LoanStatus.ACTIVE);

        return toResponse(loanRepository.save(loan), LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findAll() {
        LocalDate today = LocalDate.now();
        return loanRepository.findAll(Sort.by(Sort.Direction.ASC, "loanId"))
                .stream()
                .map(loan -> toResponse(loan, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public LoanResponse findById(Long loanId) {
        return toResponse(getLoan(loanId), LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findByMemberId(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member tidak ditemukan dengan id: " + memberId);
        }

        LocalDate today = LocalDate.now();
        return loanRepository.findByMember_MemberIdOrderByLoanIdAsc(memberId)
                .stream()
                .map(loan -> toResponse(loan, today))
                .toList();
    }

    private Loan getLoan(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Peminjaman tidak ditemukan dengan id: " + loanId));
    }

    private LoanResponse toResponse(Loan loan, LocalDate today) {
        LoanStatus status = loan.getStatus();
        if (status == LoanStatus.ACTIVE && loan.getDueDate().isBefore(today)) {
            status = LoanStatus.OVERDUE;
        }

        return new LoanResponse(
                loan.getLoanId(),
                loan.getMember().getMemberId(),
                loan.getMember().getMemberName(),
                loan.getBook().getBookId(),
                loan.getBook().getTitle(),
                loan.getLibrarian().getLibrarianId(),
                loan.getLibrarian().getLibrarianName(),
                loan.getLoanDate(),
                loan.getDueDate(),
                status
        );
    }
}
