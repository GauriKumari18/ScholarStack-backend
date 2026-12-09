package com.gaurikumari.marketplace.dto.Request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateBidRequest {

    @NotNull(message = "Project id is required")
    private Long projectId;

    @NotNull(message = "Proposed amount is required")
    @Positive(message = "Proposed amount must be positive")
    @Digits(integer = 10, fraction = 2, message = "Proposed amount allows up to 10 digits and 2 decimals")
    private BigDecimal proposedAmount;

    @NotBlank(message = "Proposal is required")
    private String proposal;

    @NotNull(message = "Estimated days is required")
    @Positive(message = "Estimated days must be positive")
    private Integer estimatedDays;

    // No freelancerId: the bidder is always the logged-in freelancer

}