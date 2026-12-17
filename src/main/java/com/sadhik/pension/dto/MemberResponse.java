package com.sadhik.pension.dto;
import com.sadhik.pension.model.Member;
import java.math.BigDecimal;
import java.time.LocalDate;
public record MemberResponse(Long id, String name, LocalDate birthDate, int yearsOfService, BigDecimal monthlySalary) {
    public static MemberResponse from(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getBirthDate(), m.getYearsOfService(), m.getMonthlySalary());
    }
}
