package com.vdobrev.renewflow.offer;

import com.vdobrev.renewflow.customer.CustomerSegment;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferService {

    private final OfferRepository offers;

    OfferService(OfferRepository offers) {
        this.offers = offers;
    }

    @Transactional(readOnly = true)
    public List<Offer> availableFor(CustomerSegment segment, LocalDate today) {
        return offers.findAvailable(today, OfferSegment.applicableTo(segment));
    }
}
