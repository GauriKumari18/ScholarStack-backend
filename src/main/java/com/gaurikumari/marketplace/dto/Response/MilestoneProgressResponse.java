package com.gaurikumari.marketplace.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneProgressResponse {

    private long totalMilestones;

    private long approvedMilestones;

    private double progressPercentage;

}