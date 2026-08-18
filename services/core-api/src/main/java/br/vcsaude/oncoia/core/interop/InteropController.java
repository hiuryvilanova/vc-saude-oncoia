package br.vcsaude.oncoia.core.interop;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.vcsaude.oncoia.core.patient.PatientService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class InteropController {

    private final ImportService importService;
    private final PatientService patientService;

    public InteropController(ImportService importService, PatientService patientService) {
        this.importService = importService;
        this.patientService = patientService;
    }

    @PostMapping("/imports")
    @ResponseStatus(HttpStatus.CREATED)
    public ImportJobResponse create(@Valid @RequestBody ImportRequest request) {
        return importService.importPayload(request);
    }

    @GetMapping("/patients/{id}/fhir")
    public Map<String, Object> exportFhir(@PathVariable UUID id) {
        return patientService.exportFhir(id);
    }

    @GetMapping("/dicomweb/status")
    public Map<String, Object> dicomweb() {
        return Map.of(
                "enabled", false,
                "relationalPersistence", false,
                "message", "DICOM não é persistido no banco relacional. DICOMweb permanece preparado, sem objetos de imagem neste demo.");
    }
}
