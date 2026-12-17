package com.sadhik.pension.dto;
import jakarta.validation.constraints.*;
public record ClaimRequest(@NotNull @Positive Long memberId) {}
