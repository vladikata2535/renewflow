package com.vdobrev.renewflow.eligibility;

import com.vdobrev.renewflow.contract.Contract;
import com.vdobrev.renewflow.offer.Offer;
import java.util.List;
import java.util.Optional;
import org.springframework.lang.Nullable;

public record EligibilityAssessment(EligibilityResult result, @Nullable Contract renewableContract, List<Offer> offers) {

    public EligibilityAssessment {
        offers = List.copyOf(offers);
    }

    public Optional<Contract> contractInScope() {
        return Optional.ofNullable(renewableContract);
    }

    public Optional<Offer> availableOffer(Long offerId) {
        return offers.stream().filter(offer -> offer.getId().equals(offerId)).findFirst();
    }
}
