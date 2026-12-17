package com.sadhik.pension.dto;
import com.sadhik.pension.model.ClaimStatus;
import jakarta.validation.constraints.NotNull;
public record DecisionRequest(@NotNull ClaimStatus status) {}
