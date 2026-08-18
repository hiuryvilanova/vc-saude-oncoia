package br.vcsaude.oncoia.core.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class IdsTest {

    @Test
    void generatesRfc9562Version7() {
        UUID first = Ids.v7();
        UUID second = Ids.v7();
        assertEquals(7, first.version());
        assertEquals(2, first.variant());
        assertNotEquals(first, second);
    }
}
