package Agendamento.java.spring.triagem.controller;

import Agendamento.java.spring.triagem.dto.TriagemRequest;
import Agendamento.java.spring.triagem.dto.TriagemResponse;
import Agendamento.java.spring.triagem.service.TriagemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/triagens")
@RequiredArgsConstructor
public class TriagemController {

    private final TriagemService service;

    @PostMapping
    public ResponseEntity<TriagemResponse> criar(@RequestBody @Valid TriagemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }
}