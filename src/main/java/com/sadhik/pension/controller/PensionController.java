package com.sadhik.pension.controller;
import com.sadhik.pension.dto.*;
import com.sadhik.pension.service.PensionService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.net.URI;

@RestController
@RequestMapping("/api")
public class PensionController {
    private final PensionService service;
    public PensionController(PensionService service) { this.service = service; }
    @GetMapping("/members")
    public List<MemberResponse> members() { return service.listMembers(); }
    @GetMapping("/members/{id}")
    public MemberResponse member(@PathVariable long id) { return service.getMember(id); }
    @PostMapping("/members")
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        MemberResponse result = service.createMember(request);
        return ResponseEntity.created(URI.create("/api/members/" + result.id())).body(result);
    }
    @GetMapping("/members/{id}/estimate")
    public EstimateResponse estimate(@PathVariable long id) { return service.estimate(id); }
    @GetMapping("/claims")
    public List<ClaimResponse> claims() { return service.listClaims(); }
    @PostMapping("/claims")
    public ResponseEntity<ClaimResponse> claim(@Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submitClaim(request));
    }
    @PatchMapping("/claims/{id}/decision")
    public ClaimResponse decide(@PathVariable long id, @Valid @RequestBody DecisionRequest request) {
        return service.decide(id, request);
    }
}
