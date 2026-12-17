package com.sadhik.pension.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record MemberRequest(
    @NotBlank @Size(max=100) String name,
    @NotNull @Past LocalDate birthDate,
    @NotNull @Min(0) @Max(60) Integer yearsOfService,
    @NotNull @DecimalMin("0.01") @Digits(integer=10, fraction=2) BigDecimal monthlySalary
) {}
