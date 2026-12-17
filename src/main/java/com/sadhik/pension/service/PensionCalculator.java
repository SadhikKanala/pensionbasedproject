package com.sadhik.pension.service;
import com.sadhik.pension.dto.EstimateResponse;
import com.sadhik.pension.model.Member;
import java.math.*;
import java.time.*;
import org.springframework.stereotype.Component;

@Component
public class PensionCalculator {
    private final Clock clock;
    public PensionCalculator(Clock clock) { this.clock = clock; }
    public EstimateResponse estimate(Member member) {
        int age = Period.between(member.getBirthDate(), LocalDate.now(clock)).getYears();
        // Fictional learning rules; not an actual pension scheme.
        boolean eligible = age >= 60 && member.getYearsOfService() >= 10;
        BigDecimal rate = new BigDecimal("0.015").multiply(BigDecimal.valueOf(member.getYearsOfService()))
            .min(new BigDecimal("0.60"));
        BigDecimal amount = eligible ? member.getMonthlySalary().multiply(rate).setScale(2, RoundingMode.HALF_UP)
            : new BigDecimal("0.00");
        return new EstimateResponse(member.getId(), age, eligible, amount,
            eligible ? "Eligible under demonstration rules" : "Requires age 60+ and at least 10 years of service");
    }
}
