package com.vdobrev.renewflow.contract;

import com.vdobrev.renewflow.offer.Plan;
import java.math.BigDecimal;
import java.time.LocalDate;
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

    @Transactional
    public Contract replace(Contract previous, Plan plan, LocalDate startDate, LocalDate endDate, BigDecimal price) {
        previous.markReplaced();
        return contracts.save(new Contract(previous.getCustomer(), plan, startDate, endDate, price));
    }
}
