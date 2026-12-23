package Agendamento.java.spring.automacao.controller;

import Agendamento.java.spring.automacao.dto.MensagemWebhook;
import Agendamento.java.spring.automacao.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/mensagem")
    public ResponseEntity<Void> receber(
            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
            @RequestBody MensagemWebhook payload) {

        webhookService.processar(idempotencyKey, payload);
        return ResponseEntity.ok().build();
    }
}