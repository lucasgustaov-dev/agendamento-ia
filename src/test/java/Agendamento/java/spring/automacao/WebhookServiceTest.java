package Agendamento.java.spring.automacao;

import Agendamento.java.spring.automacao.client.AutomacaoClient;
import Agendamento.java.spring.automacao.dto.MensagemWebhook;
import Agendamento.java.spring.automacao.service.IdempotenciaService;
import Agendamento.java.spring.automacao.service.WebhookService;
import Agendamento.java.spring.triagem.dto.TriagemResponse;
import Agendamento.java.spring.triagem.entity.ClassificacaoTriagem;
import Agendamento.java.spring.triagem.service.TriagemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebhookServiceTest {

    @Mock
    private IdempotenciaService idempotencia;

    @Mock
    private TriagemService triagemService;

    @Mock
    private AutomacaoClient automacaoClient;

    @InjectMocks
    private WebhookService webhookService;

    @Test
    void deveProcessarMensagemNova() {
        MensagemWebhook payload = new MensagemWebhook("Maria", "11988887777", "Dor no peito");
        when(idempotencia.jaProcessado("msg-001")).thenReturn(false);
        when(triagemService.criar(any())).thenReturn(
                new TriagemResponse(1L, "Maria", "Dor no peito", ClassificacaoTriagem.URGENTE, "Cardiologia"));

        webhookService.processar("msg-001", payload);

        verify(triagemService, times(1)).criar(any());
        verify(automacaoClient, times(1)).enviarResposta(any());
        verify(idempotencia, times(1)).marcarProcessado(eq("msg-001"), any());
    }

    @Test
    void naoDeveProcessarMensagemDuplicada() {
        MensagemWebhook payload = new MensagemWebhook("Maria", "11988887777", "Dor no peito");
        when(idempotencia.jaProcessado("msg-001")).thenReturn(true);

        webhookService.processar("msg-001", payload);

        verify(triagemService, never()).criar(any());
        verify(automacaoClient, never()).enviarResposta(any());
    }
}