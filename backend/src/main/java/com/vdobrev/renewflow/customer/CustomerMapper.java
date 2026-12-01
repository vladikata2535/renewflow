package com.vdobrev.renewflow.customer;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CustomerMapper {

    @Mapping(target = "hasUnpaidBalance", expression = "java(customer.hasUnpaidBalance())")
    CustomerSummaryResponse toSummary(Customer customer);
}
