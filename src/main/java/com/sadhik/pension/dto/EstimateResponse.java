package com.sadhik.pension.dto;
import java.math.BigDecimal;
public record EstimateResponse(Long memberId, int age, boolean eligible, BigDecimal monthlyPension, String reason) {}
