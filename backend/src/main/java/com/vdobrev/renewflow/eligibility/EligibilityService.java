package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.contract.Contract;
import com.vdobrev.renewflow.contract.ContractMapper;
import com.vdobrev.renewflow.contract.ContractService;
import com.vdobrev.renewflow.contract.ContractStatus;
import com.vdobrev.renewflow.customer.Customer;
import com.vdobrev.renewflow.customer.CustomerService;
import com.vdobrev.renewflow.offer.Offer;
import com.vdobrev.renewflow.offer.OfferMapper;
import com.vdobrev.renewflow.offer.OfferService;
import com.vdobrev.renewflow.renewal.RenewalRepository;
import com.vdobrev.renewflow.renewal.RenewalStatus;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EligibilityService {

    private final CustomerService customerService;
    private final ContractService contractService;
    private final OfferService offerService;
    private final RenewalRepository renewals;
    private final EligibilityEvaluator evaluator;
    private final ContractMapper contractMapper;
    private final OfferMapper offerMapper;
    private final Clock clock;

    EligibilityService(
            CustomerService customerService,
            ContractService contractService,
            OfferService offerService,
            RenewalRepository renewals,
            EligibilityEvaluator evaluator,
            ContractMapper contractMapper,
            OfferMapper offerMapper,
            Clock clock) {
        this.customerService = customerService;
        this.contractService = contractService;
        this.offerService = offerService;
        this.renewals = renewals;
        this.evaluator = evaluator;
        this.contractMapper = contractMapper;
        this.offerMapper = offerMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public EligibilityAssessment assess(Customer customer) {
        var today = LocalDate.now(clock);
        var contractInScope = contractInScope(contractService.contractsOf(customer.getId()));
        var context = new EligibilityContext(
                contractInScope.map(contract -> new ContractTerm(contract.getStatus(), contract.getEndDate()))
                        .orElse(null),
                customer.hasUnpaidBalance(),
                renewals.existsByCustomerIdAndStatusIn(customer.getId(), RenewalStatus.OPEN),
                today);
        var result = evaluator.evaluate(context);
        var offers = result.eligible() ? offerService.availableFor(customer.getSegment(), today) : List.<Offer>of();
        return new EligibilityAssessment(result, contractInScope.orElse(null), offers);
    }

    @Transactional(readOnly = true)
    EligibilityResponse check(Long customerId) {
        var assessment = assess(customerService.getCustomer(customerId));
        return new EligibilityResponse(
                assessment.result().eligible(),
                assessment.result().reasons(),
                assessment.contractInScope().map(contractMapper::toResponse).orElse(null),
                assessment.offers().stream().map(offerMapper::toResponse).toList());
    }

    private static Optional<Contract> contractInScope(List<Contract> contracts) {
        return latestWithStatus(contracts, ContractStatus.ACTIVE)
                .or(() -> latestWithStatus(contracts, ContractStatus.EXPIRED));
    }

    private static Optional<Contract> latestWithStatus(List<Contract> contracts, ContractStatus status) {
        return contracts.stream()
                .filter(contract -> contract.getStatus() == status)
                .max(Comparator.comparing(Contract::getEndDate));
    }
}
