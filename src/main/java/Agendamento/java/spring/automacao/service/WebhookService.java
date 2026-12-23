package Agendamento.java.spring.automacao.service;

import Agendamento.java.spring.automacao.client.AutomacaoClient;
import Agendamento.java.spring.automacao.dto.MensagemWebhook;
import Agendamento.java.spring.automacao.dto.RespostaAutomacao;
import Agendamento.java.spring.triagem.dto.TriagemRequest;
import Agendamento.java.spring.triagem.dto.TriagemResponse;
import Agendamento.java.spring.triagem.service.TriagemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final IdempotenciaService idempotencia;
    private final TriagemService triagemService;
    private final AutomacaoClient automacaoClient;

    public void processar(String idempotencyKey, MensagemWebhook payload) {
        if (idempotencia.jaProcessado(idempotencyKey)) {
            return; // já processado: não duplica
        }

        TriagemResponse triagem = triagemService.criar(new TriagemRequest(
                payload.pacienteNome(),
                payload.pacienteTelefone(),
                payload.sintomas()
        ));

        automacaoClient.enviarResposta(new RespostaAutomacao(
                payload.pacienteTelefone(),
                "Sua triagem foi classificada como " + triagem.classificacao(),
                triagem.classificacao().name()
        ));

        idempotencia.marcarProcessado(idempotencyKey, Duration.ofHours(24));
    }
}