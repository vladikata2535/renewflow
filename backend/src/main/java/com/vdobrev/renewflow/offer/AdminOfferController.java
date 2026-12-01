package com.vdobrev.renewflow.offer;

import com.vdobrev.renewflow.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Admin: offers and plans")
@RequestMapping("/api/v1/admin")
class AdminOfferController {

    private final OfferService offerService;

    AdminOfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping("/offers")
    PageResponse<OfferResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return offerService.list(page, size);
    }

    @PostMapping("/offers")
    ResponseEntity<OfferResponse> create(@Valid @RequestBody OfferRequest request) {
        var offer = offerService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/offers/" + offer.id())).body(offer);
    }

    @PutMapping("/offers/{id}")
    OfferResponse update(@PathVariable Long id, @Valid @RequestBody OfferRequest request) {
        return offerService.update(id, request);
    }

    @PatchMapping("/offers/{id}/active")
    OfferResponse changeActive(@PathVariable Long id, @Valid @RequestBody OfferActivationRequest request) {
        return offerService.changeActive(id, request.active());
    }

    @GetMapping("/plans")
    List<PlanResponse> plans() {
        return offerService.plans();
    }
}
