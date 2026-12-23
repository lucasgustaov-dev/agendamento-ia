package Agendamento.java.spring.automacao.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class IdempotenciaService {

    private final Map<String, Instant> chaves = new ConcurrentHashMap<>();

    public boolean jaProcessado(String chave) {
        limparExpiradas();
        return chaves.containsKey(chave);
    }

    public void marcarProcessado(String chave, Duration ttl) {
        chaves.put(chave, Instant.now().plus(ttl));
    }

    private void limparExpiradas() {
        Instant agora = Instant.now();
        chaves.entrySet().removeIf(e -> e.getValue().isBefore(agora));
    }
}