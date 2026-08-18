package br.vcsaude.oncoia.core.research;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/research")
public class ResearchController {

    private final ResearchService researchService;

    public ResearchController(ResearchService researchService) {
        this.researchService = researchService;
    }

    @GetMapping("/gate")
    public ResearchResponses.GateResponse gate() {
        return researchService.gate();
    }

    @GetMapping("/protocols")
    public List<ResearchResponses.ProtocolResponse> protocols() {
        return researchService.listProtocols();
    }

    @PostMapping("/protocols")
    @ResponseStatus(HttpStatus.CREATED)
    public ResearchResponses.ProtocolResponse create(@Valid @RequestBody CreateProtocolRequest request) {
        return researchService.createProtocol(request);
    }

    @GetMapping("/protocols/{id}")
    public ResearchResponses.ProtocolResponse protocol(@PathVariable UUID id) {
        return researchService.getProtocol(id);
    }

    @PostMapping("/protocols/{id}/cohorts")
    @ResponseStatus(HttpStatus.CREATED)
    public ResearchResponses.CohortResponse cohort(
            @PathVariable UUID id, @RequestBody(required = false) CreateCohortRequest request) {
        return researchService.createCohort(id, request == null ? new CreateCohortRequest(null, null, null) : request);
    }

    @PostMapping("/cohorts/{id}/freeze")
    public ResearchResponses.CohortResponse freeze(@PathVariable UUID id) {
        return researchService.freeze(id);
    }

    @GetMapping("/cohorts/{id}/quality")
    public ResearchResponses.QualityResponse quality(@PathVariable UUID id) {
        return researchService.quality(id);
    }

    @GetMapping("/cohorts/{id}/equity")
    public ResearchResponses.EquityResponse equity(@PathVariable UUID id) {
        return researchService.equity(id);
    }

    @GetMapping("/cohorts/{id}/temporal")
    public ResearchResponses.TemporalResponse temporal(@PathVariable UUID id) {
        return researchService.temporal(id);
    }

    @GetMapping("/cohorts/{id}/external")
    public ResearchResponses.ExternalResponse external(@PathVariable UUID id) {
        return researchService.external(id);
    }

    @PostMapping("/cohorts/{id}/silent-evaluations")
    @ResponseStatus(HttpStatus.CREATED)
    public ResearchResponses.SilentRunResponse silent(
            @PathVariable UUID id, @RequestBody(required = false) SilentEvaluationRequest request) {
        return researchService.runSilent(id, request == null ? new SilentEvaluationRequest(null) : request);
    }

    @GetMapping("/silent-evaluations/{id}")
    public ResearchResponses.SilentRunResponse silentRun(@PathVariable UUID id) {
        return researchService.getSilent(id);
    }
}
