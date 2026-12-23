package Agendamento.java.spring.triagem.integration;

import Agendamento.java.spring.triagem.dto.ClassificacaoIA;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("prod")
@RequiredArgsConstructor
public class IAClientImpl implements IAClient {

    private final RestClient restClient;

    @Value("${ia.url}")
    private String iaUrl;

    @Override
    public ClassificacaoIA classificar(String sintomas) {
        return restClient.post()
                .uri(iaUrl + "/classificar")
                .body(new TriagemPrompt(sintomas))
                .retrieve()
                .body(ClassificacaoIA.class);
    }

    private record TriagemPrompt(String sintomas) {}
}