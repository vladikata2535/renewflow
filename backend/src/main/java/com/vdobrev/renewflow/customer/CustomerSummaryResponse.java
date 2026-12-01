package com.vdobrev.renewflow.customer;

public record CustomerSummaryResponse(
        Long id,
        String customerNumber,
        String firstName,
        String lastName,
        String phoneNumber,
        String email,
        CustomerSegment segment,
        boolean hasUnpaidBalance) {
}
