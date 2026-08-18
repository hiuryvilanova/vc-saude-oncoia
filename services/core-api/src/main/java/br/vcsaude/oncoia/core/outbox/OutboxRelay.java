package br.vcsaude.oncoia.core.outbox;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@EnableScheduling
@ConditionalOnProperty(name = "oncoia.outbox.relay", havingValue = "true")
public class OutboxRelay {

    private static final Logger LOG = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventRepository repository;

    public OutboxRelay(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedDelayString = "${oncoia.outbox.relay-delay-ms:5000}")
    @Transactional
    public void publishPending() {
        List<OutboxEventEntity> pending = repository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc();
        for (OutboxEventEntity event : pending) {
            LOG.info("outbox_relay eventType={} aggregateId={} correlationId={}",
                    event.getEventType(), event.getAggregateId(), event.getCorrelationId());
            event.markPublished(Instant.now());
        }
    }
}
