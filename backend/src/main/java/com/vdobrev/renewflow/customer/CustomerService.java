package com.vdobrev.renewflow.customer;

import com.vdobrev.renewflow.common.PageResponse;
import com.vdobrev.renewflow.common.ResourceNotFoundException;
import com.vdobrev.renewflow.contract.ContractService;
import com.vdobrev.renewflow.renewal.RenewalMapper;
import com.vdobrev.renewflow.renewal.RenewalRepository;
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
    private final ContractService contractService;
    private final RenewalRepository renewals;
    private final RenewalMapper renewalMapper;

    CustomerService(
            CustomerRepository customers,
            CustomerMapper mapper,
            ContractService contractService,
            RenewalRepository renewals,
            RenewalMapper renewalMapper) {
        this.customers = customers;
        this.mapper = mapper;
        this.contractService = contractService;
        this.renewals = renewals;
        this.renewalMapper = renewalMapper;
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

    @Transactional(readOnly = true)
    CustomerDetailsResponse details(Long id) {
        var customer = getCustomer(id);
        var renewalHistory = renewals.findByCustomerIdOrderByCreatedAtDesc(id).stream()
                .map(renewalMapper::toSummary)
                .toList();
        return new CustomerDetailsResponse(
                mapper.toSummary(customer), contractService.contractResponsesOf(id), renewalHistory);
    }

    private Page<Customer> searchMatching(CustomerSearch search, PageRequest pageable) {
        return customers.search(search.textPattern(), search.phonePattern(), pageable);
    }
}
