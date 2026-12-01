package com.vdobrev.renewflow.renewal;

import com.vdobrev.renewflow.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Renewals")
@RequestMapping("/api/v1/renewals")
class RenewalController {

    private final RenewalService renewalService;

    RenewalController(RenewalService renewalService) {
        this.renewalService = renewalService;
    }

    @PostMapping
    ResponseEntity<RenewalResponse> create(@Valid @RequestBody CreateRenewalRequest request) {
        var renewal = renewalService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/renewals/" + renewal.id())).body(renewal);
    }

    @GetMapping
    PageResponse<RenewalSummaryResponse> list(
            @RequestParam(required = false) @Nullable RenewalStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return renewalService.list(status, page, size);
    }

    @GetMapping("/{id}")
    RenewalResponse get(@PathVariable Long id) {
        return renewalService.get(id);
    }

    @PostMapping("/{id}/document")
    RenewalResponse generateDocument(@PathVariable Long id) {
        return renewalService.generateDocument(id);
    }

    @GetMapping("/{id}/document")
    ResponseEntity<byte[]> document(@PathVariable Long id) {
        var file = renewalService.document(id);
        var disposition = ContentDisposition.inline().filename(file.fileName()).build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(file.content());
    }

    @PostMapping("/{id}/sign")
    RenewalResponse sign(@PathVariable Long id) {
        return renewalService.sign(id);
    }

    @PostMapping("/{id}/cancel")
    RenewalResponse cancel(@PathVariable Long id, @Valid @RequestBody CancelRenewalRequest request) {
        return renewalService.cancel(id, request);
    }
}
