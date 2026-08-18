package br.vcsaude.oncoia.core.assessment;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping("/patients/{patientId}/risk-assessments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse request(
            @PathVariable UUID patientId,
            @RequestParam(required = false) String modelKey) {
        return assessmentService.request(patientId, modelKey);
    }

    @GetMapping("/patients/{patientId}/risk-assessments")
    public List<AssessmentResponse> list(@PathVariable UUID patientId) {
        return assessmentService.list(patientId);
    }

    @GetMapping("/risk-assessments/{id}")
    public AssessmentResponse get(@PathVariable UUID id) {
        return assessmentService.get(id);
    }

    @PostMapping("/risk-assessments/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse review(@PathVariable UUID id, @Valid @RequestBody ReviewRequest request) {
        return assessmentService.review(id, request);
    }
}
