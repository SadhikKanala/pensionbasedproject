package com.sadhik.pension.repository;

import com.sadhik.pension.auth.Account;
import com.sadhik.pension.model.Member;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByOwnerOrderByIdAsc(Account owner);
    Optional<Member> findByIdAndOwner(Long id, Account owner);
}
