package com.cosplayjournal.application;

import com.cosplayjournal.application.port.in.ProcessParticipantJoinedCommand;
import com.cosplayjournal.application.service.ProcessParticipantJoinedService;
import com.cosplayjournal.domain.model.participation.ParticipantRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ProcessParticipantJoinedServiceTest {

    private final ProcessParticipantJoinedService service = new ProcessParticipantJoinedService();

    private static ProcessParticipantJoinedCommand command(String participationId, String userId) {
        return new ProcessParticipantJoinedCommand("evt-1", participationId, userId, ParticipantRole.MEMBER, Instant.now());
    }

    @Test
    @DisplayName("Una actividad no está procesada hasta que llega su mensaje")
    void notProcessedBeforeMessage() {
        assertFalse(service.isProcessed("part-1", "user-1"));
    }

    @Test
    @DisplayName("Procesar un mensaje marca la actividad como procesada")
    void processMarksActivity() {
        service.processParticipantJoined(command("part-1", "user-1"));

        assertTrue(service.isProcessed("part-1", "user-1"));
    }

    @Test
    @DisplayName("Un mensaje repetido se ignora sin error")
    void duplicateMessageIsIgnored() {
        service.processParticipantJoined(command("part-1", "user-1"));

        assertDoesNotThrow(() -> service.processParticipantJoined(command("part-1", "user-1")));
        assertTrue(service.isProcessed("part-1", "user-1"));
    }

    @Test
    @DisplayName("Usuarios y participaciones distintos se procesan por separado")
    void differentUsersAndParticipationsAreIndependent() {
        service.processParticipantJoined(command("part-1", "user-1"));

        assertFalse(service.isProcessed("part-1", "user-2"));
        assertFalse(service.isProcessed("part-2", "user-1"));
    }

    @Test
    @DisplayName("Identificadores con ':' no colisionan entre sí")
    void idsContainingSeparatorDoNotCollide() {
        service.processParticipantJoined(command("a:b", "c"));

        assertTrue(service.isProcessed("a:b", "c"));
        assertFalse(service.isProcessed("a", "b:c"));
    }
}
