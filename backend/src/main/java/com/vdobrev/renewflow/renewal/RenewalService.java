package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.auth.CurrentUser;
import com.vdobrev.renewflow.common.BusinessException;
import com.vdobrev.renewflow.common.ErrorCode;
import com.vdobrev.renewflow.common.PageResponse;
import com.vdobrev.renewflow.common.ResourceNotFoundException;
import com.vdobrev.renewflow.contract.ContractService;
import com.vdobrev.renewflow.customer.CustomerService;
import com.vdobrev.renewflow.document.ContractDocumentService;
import com.vdobrev.renewflow.document.ContractNumberGenerator;
import com.vdobrev.renewflow.eligibility.EligibilityService;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RenewalService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final RenewalRepository renewals;
    private final CustomerService customerService;
    private final ContractService contractService;
    private final EligibilityService eligibilityService;
    private final CurrentUser currentUser;
    private final ContractNumberGenerator contractNumbers;
    private final ContractDocumentService documents;
    private final RenewalMapper mapper;
    private final Clock clock;

    RenewalService(
            RenewalRepository renewals,
            CustomerService customerService,
            ContractService contractService,
            EligibilityService eligibilityService,
            CurrentUser currentUser,
            ContractNumberGenerator contractNumbers,
            ContractDocumentService documents,
            RenewalMapper mapper,
            Clock clock) {
        this.renewals = renewals;
        this.customerService = customerService;
        this.contractService = contractService;
        this.eligibilityService = eligibilityService;
        this.currentUser = currentUser;
        this.contractNumbers = contractNumbers;
        this.documents = documents;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Transactional
    public RenewalResponse create(CreateRenewalRequest request) {
        var customer = customerService.getCustomer(request.customerId());
        var assessment = eligibilityService.assess(customer);
        if (!assessment.result().eligible()) {
            throw new NotEligibleException(assessment.result().reasons());
        }
        var offer = assessment.availableOffer(request.offerId())
                .orElseThrow(() -> new BusinessException(ErrorCode.OFFER_NOT_AVAILABLE,
                        "Offer " + request.offerId() + " is not available for this customer"));
        var previousContract = assessment.contractInScope().orElseThrow();
        var renewal = renewals.save(RenewalRequest.draft(
                customer, previousContract, offer, currentUser.user(), clock.instant()));
        return mapper.toResponse(renewal);
    }

    @Transactional(readOnly = true)
    public RenewalResponse get(Long id) {
        return mapper.toResponse(load(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<RenewalSummaryResponse> list(@Nullable RenewalStatus status, int page, int size) {
        var pageable = PageRequest.of(page, size, NEWEST_FIRST);
        var result = status == null ? renewals.findAllWithSummary(pageable) : renewals.findByStatus(status, pageable);
        return PageResponse.from(result, mapper::toSummary);
    }

    @Transactional
    public RenewalResponse generateDocument(Long id) {
        var renewal = load(id);
        RenewalTransitions.require(renewal.getStatus(), RenewalStatus.PENDING_SIGNATURE);
        var contractNumber = renewal.getContractNumber() != null
                ? renewal.getContractNumber()
                : contractNumbers.next();
        var document = RenewalDocuments.describe(renewal, contractNumber, LocalDate.now(clock));
        var documentPath = documents.generate(document);
        renewal.markDocumentGenerated(contractNumber, documentPath, clock.instant());
        return mapper.toResponse(renewal);
    }

    @Transactional(readOnly = true)
    public DocumentFile document(Long id) {
        var renewal = load(id);
        if (renewal.getDocumentPath() == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Renewal " + id + " has no generated contract document");
        }
        return new DocumentFile(renewal.getContractNumber() + ".pdf", documents.read(renewal.getDocumentPath()));
    }

    @Transactional
    public RenewalResponse sign(Long id) {
        var renewal = load(id);
        RenewalTransitions.require(renewal.getStatus(), RenewalStatus.SIGNED);
        var offer = renewal.getOffer();
        var previous = renewal.getPreviousContract();
        var term = RenewalTerm.following(previous.getEndDate(), offer.getDurationMonths(), LocalDate.now(clock));
        var newContract = contractService.replace(
                previous, offer.getPlan(), term.startDate(), term.endDate(), offer.getEffectiveMonthlyPrice());
        renewal.markSigned(newContract, clock.instant());
        return mapper.toResponse(renewal);
    }

    @Transactional
    public RenewalResponse cancel(Long id, CancelRenewalRequest request) {
        var renewal = load(id);
        RenewalTransitions.require(renewal.getStatus(), RenewalStatus.CANCELLED);
        renewal.cancel(request.reason().strip(), clock.instant());
        return mapper.toResponse(renewal);
    }

    private RenewalRequest load(Long id) {
        return renewals.findDetailed(id).orElseThrow(() -> new ResourceNotFoundException("Renewal", id));
    }
}
