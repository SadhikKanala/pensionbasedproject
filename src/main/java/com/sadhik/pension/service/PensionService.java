package com.sadhik.pension.service;
import com.sadhik.pension.dto.*;
import com.sadhik.pension.model.*;
import com.sadhik.pension.repository.*;
import com.sadhik.pension.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sadhik.pension.auth.AccountService;
import java.time.*;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PensionService {
    private final MemberRepository members;
    private final ClaimRepository claims;
    private final PensionCalculator calculator;
    private final Clock clock;
    private final AccountService accounts;
    public PensionService(MemberRepository members, ClaimRepository claims, PensionCalculator calculator, Clock clock, AccountService accounts) {
        this.accounts = accounts;
        this.members = members; this.claims = claims; this.calculator = calculator; this.clock = clock;
    }
    public List<MemberResponse> listMembers() {
        return members.findByOwnerOrderByIdAsc(accounts.current()).stream().map(MemberResponse::from).toList();
    }
    public MemberResponse getMember(long id) { return MemberResponse.from(findMember(id)); }
    @Transactional
    public MemberResponse createMember(MemberRequest r) {
        int age = Period.between(r.birthDate(), LocalDate.now(clock)).getYears();
        if (age < 18 || age > 120 || r.yearsOfService() > age - 18)
            throw new IllegalArgumentException("Age or service years invalid; service begins no earlier than age 18");
        return MemberResponse.from(members.save(new Member(accounts.current(), r.name().trim(), r.birthDate(), r.yearsOfService(), r.monthlySalary())));
    }
    public EstimateResponse estimate(long id) { return calculator.estimate(findMember(id)); }
    public List<ClaimResponse> listClaims() { return claims.findAllWithMember(accounts.current()).stream().map(ClaimResponse::from).toList(); }
    @Transactional
    public ClaimResponse submitClaim(ClaimRequest request) {
        Member member = findMember(request.memberId());
        EstimateResponse estimate = calculator.estimate(member);
        if (!estimate.eligible()) throw new IllegalArgumentException(estimate.reason());
        if (claims.existsByMember_Id(member.getId())) throw new ConflictException("A claim already exists for this member");
        return ClaimResponse.from(claims.saveAndFlush(new PensionClaim(member, estimate.monthlyPension())));
    }
    @Transactional
    public ClaimResponse decide(long id, DecisionRequest request) {
        PensionClaim claim = claims.findByIdAndMember_Owner(id, accounts.current()).orElseThrow(() -> new NotFoundException("Claim not found: " + id));
        claim.decide(request.status());
        // Hibernate dirty checking writes the managed entity on flush/commit.
        claims.flush();
        return ClaimResponse.from(claim);
    }
    private Member findMember(long id) {
        return members.findByIdAndOwner(id, accounts.current()).orElseThrow(() -> new NotFoundException("Member not found: " + id));
    }
}
