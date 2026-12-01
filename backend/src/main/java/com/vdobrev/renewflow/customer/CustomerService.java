package com.vdobrev.renewflow.customer;

import com.vdobrev.renewflow.common.PageResponse;
import com.vdobrev.renewflow.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private static final Sort BY_NAME = Sort.by("lastName", "firstName", "id");

    private final CustomerRepository customers;
    private final CustomerMapper mapper;

    CustomerService(CustomerRepository customers, CustomerMapper mapper) {
        this.customers = customers;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerSummaryResponse> search(String query, int page, int size) {
        var pageable = PageRequest.of(page, size, BY_NAME);
        var result = query == null || query.isBlank()
                ? customers.findAll(pageable)
                : searchMatching(CustomerSearch.of(query), pageable);
        return PageResponse.from(result, mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public Customer getCustomer(Long id) {
        return customers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private Page<Customer> searchMatching(CustomerSearch search, PageRequest pageable) {
        return customers.search(search.textPattern(), search.phonePattern(), pageable);
    }
}
