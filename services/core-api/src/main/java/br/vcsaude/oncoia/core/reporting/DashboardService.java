package br.vcsaude.oncoia.core.reporting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.vcsaude.oncoia.core.assessment.AssessmentService;
import br.vcsaude.oncoia.core.knowledge.KnowledgeService;
import br.vcsaude.oncoia.core.modelgov.ModelGovernanceService;
import br.vcsaude.oncoia.core.patient.PatientService;
import br.vcsaude.oncoia.core.queue.QueueService;
import br.vcsaude.oncoia.core.rag.RagService;

@Service
public class DashboardService {

    private static final String DISCLAIMER =
            "Ambiente de pesquisa e apoio à decisão. Contagens operacionais do laboratório sintético — não são evidência clínica.";

    private final PatientService patients;
    private final AssessmentService assessments;
    private final QueueService queues;
    private final KnowledgeService knowledge;
    private final RagService rag;
    private final ModelGovernanceService models;

    public DashboardService(
            PatientService patients,
            AssessmentService assessments,
            QueueService queues,
            KnowledgeService knowledge,
            RagService rag,
            ModelGovernanceService models) {
        this.patients = patients;
        this.assessments = assessments;
        this.queues = queues;
        this.knowledge = knowledge;
        this.rag = rag;
        this.models = models;
    }

    @Transactional(readOnly = true)
    public DashboardResponse snapshot() {
        return new DashboardResponse(
                true,
                DISCLAIMER,
                patients.countCurrentOrganization(),
                assessments.countPendingReview(),
                queues.countEntries(),
                knowledge.countDocuments(),
                rag.countSessions(),
                models.defaultDemoModelLabel());
    }
}
