package py.una.crm.inquiry;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import py.una.crm.inquiry.dto.CreateInquiryRequest;
import py.una.crm.inquiry.dto.InquiryResponse;
import py.una.crm.inquiry.dto.UpdateInquiryStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @propertyAccess.isAssignedTo(#request.propertyId(), authentication.name)")
    public ResponseEntity<InquiryResponse> create(@Valid @RequestBody CreateInquiryRequest request) {
        InquiryResponse created = inquiryService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<InquiryResponse> findAll(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return admin
                ? inquiryService.findAll()
                : inquiryService.findAllVisibleToAgent(authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @inquiryAccess.canAccess(#id, authentication.name)")
    public InquiryResponse findById(@PathVariable UUID id) {
        return inquiryService.findById(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or @inquiryAccess.canAccess(#id, authentication.name)")
    public InquiryResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInquiryStatusRequest request) {
        return inquiryService.updateStatus(id, request);
    }
}
