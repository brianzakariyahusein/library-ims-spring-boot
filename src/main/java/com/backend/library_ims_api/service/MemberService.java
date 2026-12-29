package com.backend.library_ims_api.service;

import com.backend.library_ims_api.dto.MemberRequest;
import com.backend.library_ims_api.dto.MemberResponse;
import com.backend.library_ims_api.entity.Member;
import com.backend.library_ims_api.exception.ConflictException;
import com.backend.library_ims_api.exception.ResourceNotFoundException;
import com.backend.library_ims_api.repository.LoanRepository;
import com.backend.library_ims_api.repository.MemberRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public MemberService(MemberRepository memberRepository, LoanRepository loanRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        String email = normalizeEmail(request.email());

        if (memberRepository.existsByEmail(email)) {
            throw new ConflictException("Member dengan email " + email + " sudah terdaftar");
        }

        Member member = new Member();
        member.setMemberName(request.memberName().trim());
        member.setEmail(email);
        member.setPhone(normalizeNullable(request.phone()));
        member.setAddress(normalizeNullable(request.address()));
        member.setRegistrationDate(
                request.registrationDate() == null ? LocalDate.now() : request.registrationDate());

        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> findAll() {
        return memberRepository.findAll(Sort.by(Sort.Direction.ASC, "memberId"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse findById(Long memberId) {
        return toResponse(getMember(memberId));
    }

    @Transactional
    public MemberResponse update(Long memberId, MemberRequest request) {
        Member member = getMember(memberId);
        String email = normalizeEmail(request.email());

        memberRepository.findByEmail(email)
                .filter(existing -> !existing.getMemberId().equals(memberId))
                .ifPresent(existing -> {
                    throw new ConflictException("Member dengan email " + email + " sudah terdaftar");
                });

        member.setMemberName(request.memberName().trim());
        member.setEmail(email);
        member.setPhone(normalizeNullable(request.phone()));
        member.setAddress(normalizeNullable(request.address()));

        if (request.registrationDate() != null) {
            member.setRegistrationDate(request.registrationDate());
        }

        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public void delete(Long memberId) {
        Member member = getMember(memberId);

        if (loanRepository.existsByMember_MemberId(memberId)) {
            throw new ConflictException("Member tidak dapat dihapus karena memiliki riwayat peminjaman");
        }

        memberRepository.delete(member);
    }

    private Member getMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member tidak ditemukan dengan id: " + memberId));
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getMemberId(),
                member.getMemberName(),
                member.getEmail(),
                member.getPhone(),
                member.getAddress(),
                member.getRegistrationDate()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
