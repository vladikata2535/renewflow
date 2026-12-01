package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.contract.ContractMapper;
import com.vdobrev.renewflow.offer.OfferMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {ContractMapper.class, OfferMapper.class}, imports = RenewalTransitions.class)
public interface RenewalMapper {

    @Mapping(target = "createdByUsername", source = "createdBy.username")
    @Mapping(target = "createdByName", source = "createdBy.fullName")
    @Mapping(target = "documentAvailable", expression = "java(renewal.getDocumentPath() != null)")
    @Mapping(target = "allowedActions", expression = "java(RenewalTransitions.allowedActions(renewal.getStatus()))")
    RenewalResponse toResponse(RenewalRequest renewal);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerNumber", source = "customer.customerNumber")
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "offerName", source = "offer.name")
    @Mapping(target = "createdByName", source = "createdBy.fullName")
    RenewalSummaryResponse toSummary(RenewalRequest renewal);
}
