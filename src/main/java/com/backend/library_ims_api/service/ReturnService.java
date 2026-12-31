package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.ReturnRequest;
import com.backend.library_ims_api.dto.ReturnResponse;
import com.backend.library_ims_api.entity.Book;
import com.backend.library_ims_api.entity.Loan;
import com.backend.library_ims_api.entity.LoanStatus;
import com.backend.library_ims_api.entity.Return;
import com.backend.library_ims_api.exception.BadRequestException;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.LoanRepository;
import com.backend.library_ims_api.repository.ReturnRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReturnService {

    private static final BigDecimal FINE_PER_DAY = new BigDecimal("1000.00");

    private final ReturnRepository returnRepository;
    private final LoanRepository loanRepository;

    public ReturnService(ReturnRepository returnRepository, LoanRepository loanRepository) {
        this.returnRepository = returnRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public ReturnResponse create(ReturnRequest request) {
        Loan loan = loanRepository.findById(request.loanId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Peminjaman tidak ditemukan dengan id: " + request.loanId()));

        if (loan.getStatus() == LoanStatus.RETURNED || returnRepository.existsByLoan_LoanId(loan.getLoanId())) {
            throw new ConflictException("Peminjaman dengan id: " + loan.getLoanId() + " sudah dikembalikan");
        }

        LocalDate returnDate = request.returnDate() == null ? LocalDate.now() : request.returnDate();
        if (returnDate.isBefore(loan.getLoanDate())) {
            throw new BadRequestException("Tanggal pengembalian tidak boleh sebelum tanggal peminjaman");
        }

        long lateDays = returnDate.isAfter(loan.getDueDate())
                ? ChronoUnit.DAYS.between(loan.getDueDate(), returnDate)
                : 0L;
        BigDecimal fine = FINE_PER_DAY.multiply(BigDecimal.valueOf(lateDays));

        Return returnRecord = new Return();
        returnRecord.setLoan(loan);
        returnRecord.setReturnDate(returnDate);
        returnRecord.setBookCondition(request.bookCondition().trim());
        returnRecord.setFine(fine);

        loan.setStatus(LoanStatus.RETURNED);
        Book book = loan.getBook();
        book.setStock(book.getStock() + 1);

        return toResponse(returnRepository.save(returnRecord));
    }

    @Transactional(readOnly = true)
    public List<ReturnResponse> findAll() {
        return returnRepository.findAll(Sort.by(Sort.Direction.ASC, "returnId"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReturnResponse findById(Long returnId) {
        Return returnRecord = returnRepository.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pengembalian tidak ditemukan dengan id: " + returnId));
        return toResponse(returnRecord);
    }

    private ReturnResponse toResponse(Return returnRecord) {
        Loan loan = returnRecord.getLoan();
        return new ReturnResponse(
                returnRecord.getReturnId(),
                loan.getLoanId(),
                loan.getMember().getMemberId(),
                loan.getMember().getMemberName(),
                loan.getBook().getBookId(),
                loan.getBook().getTitle(),
                returnRecord.getReturnDate(),
                returnRecord.getBookCondition(),
                returnRecord.getFine()
        );
    }
}
