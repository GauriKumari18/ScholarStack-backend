package com.gaurikumari.marketplace.dto.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubmitWorkRequest {

    @NotBlank(message = "Description of the delivered work is required")
    @Size(max = 3000, message = "Description must be at most 3000 characters")
    private String description;

    @Size(max = 3000, message = "Delivery notes must be at most 3000 characters")
    private String deliveryNotes;

    // File attachments come in a later phase

}