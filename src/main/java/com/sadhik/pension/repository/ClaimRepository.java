package com.sadhik.pension.repository;

import com.sadhik.pension.auth.Account;
import com.sadhik.pension.model.PensionClaim;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface ClaimRepository extends JpaRepository<PensionClaim, Long> {
    boolean existsByMember_Id(Long memberId);
    Optional<PensionClaim> findByIdAndMember_Owner(Long id, Account owner);

    @Query("select c from PensionClaim c join fetch c.member m where m.owner = ?1 order by c.id desc")
    List<PensionClaim> findAllWithMember(Account owner);
}
