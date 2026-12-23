package Agendamento.java.spring.automacao.client;

import Agendamento.java.spring.automacao.dto.RespostaAutomacao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
public class FakeAutomacaoClient implements AutomacaoClient {

    @Override
    public void enviarResposta(RespostaAutomacao resposta) {
        log.info("[FAKE-N8N] Enviaria para {}: {} (classificação: {})",
                resposta.telefone(), resposta.mensagem(), resposta.classificacao());
    }
}