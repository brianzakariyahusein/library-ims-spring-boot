package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Return;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRepository extends JpaRepository<Return, Long> {

    boolean existsByLoan_LoanId(Long loanId);
}