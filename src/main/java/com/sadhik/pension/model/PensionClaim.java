package com.sadhik.pension.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pension_claims", uniqueConstraints = @UniqueConstraint(columnNames = "member_id"))
public class PensionClaim {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyPension;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;
    @Column(nullable = false)
    private Instant submittedAt;
    @Version
    private Long version; // Optimistic locking protects concurrent decisions.
    protected PensionClaim() {}
    public PensionClaim(Member member, BigDecimal monthlyPension) {
        this.member = member; this.monthlyPension = monthlyPension;
        this.status = ClaimStatus.SUBMITTED; this.submittedAt = Instant.now();
    }
    public void decide(ClaimStatus decision) {
        if (status != ClaimStatus.SUBMITTED) throw new IllegalStateException("Claim has already been decided");
        if (decision != ClaimStatus.APPROVED && decision != ClaimStatus.REJECTED)
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        status = decision;
    }
    public Long getId() { return id; }
    public Member getMember() { return member; }
    public BigDecimal getMonthlyPension() { return monthlyPension; }
    public ClaimStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
}
