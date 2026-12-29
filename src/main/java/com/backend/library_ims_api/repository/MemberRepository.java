package com.backend.library_ims_api.repository;

import com.backend.library_ims_api.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
}