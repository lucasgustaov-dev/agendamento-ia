package Agendamento.java.spring.automacao.client;

import Agendamento.java.spring.automacao.dto.RespostaAutomacao;

public interface AutomacaoClient {
    void enviarResposta(RespostaAutomacao resposta);
}