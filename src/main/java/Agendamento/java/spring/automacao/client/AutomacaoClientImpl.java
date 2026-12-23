package Agendamento.java.spring.automacao.client;

import Agendamento.java.spring.automacao.dto.RespostaAutomacao;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("prod")
@RequiredArgsConstructor
public class AutomacaoClientImpl implements AutomacaoClient {

    private final RestClient restClient;

    @Value("${n8n.webhook-url}")
    private String webhookUrl;

    @Override
    public void enviarResposta(RespostaAutomacao resposta) {
        restClient.post()
                .uri(webhookUrl + "/resposta-triagem")
                .body(resposta)
                .retrieve()
                .toBodilessEntity();
    }
}