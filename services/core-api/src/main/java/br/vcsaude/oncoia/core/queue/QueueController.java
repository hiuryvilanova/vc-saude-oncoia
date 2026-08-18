package br.vcsaude.oncoia.core.queue;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/queues")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping
    public List<QueueResponse> list() {
        return queueService.list();
    }

    @GetMapping("/{id}/entries")
    public List<QueueEntryResponse> entries(@PathVariable UUID id) {
        return queueService.entries(id);
    }
}
