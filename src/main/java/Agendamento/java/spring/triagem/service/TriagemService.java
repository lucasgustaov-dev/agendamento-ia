package Agendamento.java.spring.triagem.service;

import Agendamento.java.spring.shared.exception.BusinessException;
import Agendamento.java.spring.triagem.dto.ClassificacaoIA;
import Agendamento.java.spring.triagem.dto.TriagemRequest;
import Agendamento.java.spring.triagem.dto.TriagemResponse;
import Agendamento.java.spring.triagem.entity.ClassificacaoTriagem;
import Agendamento.java.spring.triagem.entity.Triagem;
import Agendamento.java.spring.triagem.integration.IAClient;
import Agendamento.java.spring.triagem.repository.TriagemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TriagemService {

    private final TriagemRepository repository;
    private final IAClient iaClient;

    @Transactional
    public TriagemResponse criar(TriagemRequest request) {
        ClassificacaoIA resultadoIA = iaClient.classificar(request.sintomas());

        ClassificacaoTriagem classificacao = converterClassificacao(resultadoIA.classificacao());

        if (classificacao == ClassificacaoTriagem.URGENTE && resultadoIA.especialidade() == null) {
            throw new BusinessException("Classificação urgente exige especialidade sugerida");
        }

        Triagem triagem = Triagem.builder()
                .pacienteNome(request.pacienteNome())
                .pacienteTelefone(request.pacienteTelefone())
                .sintomas(request.sintomas())
                .classificacao(classificacao)
                .especialidadeSugerida(resultadoIA.especialidade())
                .criadoEm(LocalDateTime.now())
                .build();

        Triagem salva = repository.save(triagem);
        return toResponse(salva);
    }

    private ClassificacaoTriagem converterClassificacao(String valor) {
        try {
            return ClassificacaoTriagem.valueOf(valor.toUpperCase());
        } catch (Exception e) {
            throw new BusinessException("Classificação retornada pela IA é inválida: " + valor);
        }
    }

    private TriagemResponse toResponse(Triagem t) {
        return new TriagemResponse(
                t.getId(),
                t.getPacienteNome(),
                t.getSintomas(),
                t.getClassificacao(),
                t.getEspecialidadeSugerida()
        );
    }
}