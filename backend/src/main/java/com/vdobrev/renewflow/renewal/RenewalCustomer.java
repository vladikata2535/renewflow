package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.customer.CustomerSegment;

public record RenewalCustomer(
        Long id,
        String customerNumber,
        String fullName,
        String phoneNumber,
        String email,
        CustomerSegment segment) {
}
