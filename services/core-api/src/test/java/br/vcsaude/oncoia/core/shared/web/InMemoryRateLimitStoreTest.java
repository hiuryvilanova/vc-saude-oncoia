package br.vcsaude.oncoia.core.shared.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InMemoryRateLimitStoreTest {

    @Test
    void rejectsWhenWindowIsFull() {
        InMemoryRateLimitStore store = new InMemoryRateLimitStore();
        assertTrue(store.tryAcquire("org:actor", 2));
        assertTrue(store.tryAcquire("org:actor", 2));
        assertFalse(store.tryAcquire("org:actor", 2));
        assertTrue(store.tryAcquire("other:actor", 2));
    }
}
