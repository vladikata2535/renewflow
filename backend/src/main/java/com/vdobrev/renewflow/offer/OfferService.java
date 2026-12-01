package com.vdobrev.renewflow.offer;

import com.vdobrev.renewflow.auth.CurrentUser;
import com.vdobrev.renewflow.common.DateRange;
import com.vdobrev.renewflow.common.PageResponse;
import com.vdobrev.renewflow.common.ResourceNotFoundException;
import com.vdobrev.renewflow.customer.CustomerSegment;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferService {

    private static final Sort BY_ID = Sort.by("id");

    private final OfferRepository offers;
    private final PlanRepository plans;
    private final OfferMapper mapper;
    private final PlanMapper planMapper;
    private final CurrentUser currentUser;
    private final ApplicationEventPublisher events;

    OfferService(
            OfferRepository offers,
            PlanRepository plans,
            OfferMapper mapper,
            PlanMapper planMapper,
            CurrentUser currentUser,
            ApplicationEventPublisher events) {
        this.offers = offers;
        this.plans = plans;
        this.mapper = mapper;
        this.planMapper = planMapper;
        this.currentUser = currentUser;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<Offer> availableFor(CustomerSegment segment, LocalDate today) {
        return offers.findAvailable(today, OfferSegment.applicableTo(segment));
    }

    @Transactional(readOnly = true)
    PageResponse<OfferResponse> list(int page, int size) {
        return PageResponse.from(offers.findAll(PageRequest.of(page, size, BY_ID)), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    List<PlanResponse> plans() {
        return plans.findAll(Sort.by("monthlyPrice")).stream().map(planMapper::toResponse).toList();
    }

    @Transactional
    OfferResponse create(OfferRequest request) {
        DateRange.requireOrdered(request.validFrom(), request.validTo(), "validTo");
        var offer = offers.save(new Offer(plan(request.planId()), request));
        publish(OfferChangedEvent.Type.CREATED, offer);
        return mapper.toResponse(offer);
    }

    @Transactional
    OfferResponse update(Long id, OfferRequest request) {
        DateRange.requireOrdered(request.validFrom(), request.validTo(), "validTo");
        var offer = offer(id);
        offer.apply(plan(request.planId()), request);
        publish(OfferChangedEvent.Type.UPDATED, offer);
        return mapper.toResponse(offer);
    }

    @Transactional
    OfferResponse changeActive(Long id, boolean active) {
        var offer = offer(id);
        offer.changeActive(active);
        publish(active ? OfferChangedEvent.Type.ACTIVATED : OfferChangedEvent.Type.DEACTIVATED, offer);
        return mapper.toResponse(offer);
    }

    private void publish(OfferChangedEvent.Type type, Offer offer) {
        events.publishEvent(new OfferChangedEvent(type, offer.getId(), currentUser.username(), Map.of(
                "name", offer.getName(),
                "planCode", offer.getPlan().getCode(),
                "active", offer.isActive())));
    }

    private Offer offer(Long id) {
        return offers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Offer", id));
    }

    private Plan plan(Long id) {
        return plans.findById(id).orElseThrow(() -> new ResourceNotFoundException("Plan", id));
    }
}
