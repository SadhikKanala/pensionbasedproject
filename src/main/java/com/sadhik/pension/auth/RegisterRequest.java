package com.sadhik.pension.auth;

import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank @Size(max = 100) String fullName,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Size(min = 12, max = 72) String password
) {
    @Override public String toString() { return "RegisterRequest[redacted]"; }
}
