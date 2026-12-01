package com.vdobrev.renewflow.contract;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContractService {

    private final ContractRepository contracts;
    private final ContractMapper mapper;

    ContractService(ContractRepository contracts, ContractMapper mapper) {
        this.contracts = contracts;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<Contract> contractsOf(Long customerId) {
        return contracts.findByCustomerIdOrderByStartDateDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> contractResponsesOf(Long customerId) {
        return contractsOf(customerId).stream().map(mapper::toResponse).toList();
    }
}
