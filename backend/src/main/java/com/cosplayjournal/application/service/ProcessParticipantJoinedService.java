package com.cosplayjournal.application.service;

import com.cosplayjournal.application.port.in.ProcessParticipantJoinedCommand;
import com.cosplayjournal.application.port.in.ProcessParticipantJoinedUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ProcessParticipantJoinedService implements ProcessParticipantJoinedUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessParticipantJoinedService.class);
    private final Map<ActivityKey, ProcessParticipantJoinedCommand> processedActivityStore = new ConcurrentHashMap<>();

    /**
     * Clave de idempotencia. Es un record y no una cadena concatenada para que
     * ("a:b", "c") y ("a", "b:c") no se consideren la misma actividad.
     */
    private record ActivityKey(String participationId, String userId) {
    }

    @Override
    public void processParticipantJoined(ProcessParticipantJoinedCommand command) {
        ActivityKey key = new ActivityKey(command.participationId(), command.userId());

        // putIfAbsent es atómico: si llegan dos mensajes iguales a la vez solo uno se procesa.
        if (processedActivityStore.putIfAbsent(key, command) != null) {
            log.info("Acción asíncrona ignorada por idempotencia (ya procesada previamente): {}", key);
            return;
        }

        log.info("Procesando actividad asíncrona -> Usuario '{}' se unió a la participación '{}' con rol '{}'",
                command.userId(), command.participationId(), command.role());
    }

    public boolean isProcessed(String participationId, String userId) {
        return processedActivityStore.containsKey(new ActivityKey(participationId, userId));
    }
}
