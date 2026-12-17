package com.sadhik.pension.dto;
import com.sadhik.pension.model.*;
import java.math.BigDecimal;
import java.time.Instant;
public record ClaimResponse(Long id, Long memberId, String memberName, BigDecimal monthlyPension,
                            ClaimStatus status, Instant submittedAt) {
    public static ClaimResponse from(PensionClaim c) {
        return new ClaimResponse(c.getId(), c.getMember().getId(), c.getMember().getName(),
            c.getMonthlyPension(), c.getStatus(), c.getSubmittedAt());
    }
}
