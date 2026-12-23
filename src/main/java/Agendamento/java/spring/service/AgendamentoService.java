package Agendamento.java.spring.service;

import Agendamento.java.spring.dto.AgendamentoRequest;
import Agendamento.java.spring.dto.AgendamentoResponse;
import Agendamento.java.spring.entity.Agendamento;
import Agendamento.java.spring.entity.StatusAgendamento;
import Agendamento.java.spring.mapper.AgendamentoMapper;
import Agendamento.java.spring.repository.AgendamentoRepository;
import Agendamento.java.spring.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final AgendamentoMapper mapper;

    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest request) {
        validarIntervalo(request);

        var conflitos = repository.findConflitos(
                request.profissionalId(), request.inicio(), request.fim());

        if (!conflitos.isEmpty()) {
            throw new BusinessException("Horário indisponível para este profissional");
        }

        Agendamento salvo = repository.save(mapper.toEntity(request));
        return mapper.toResponse(salvo);
    }

    public AgendamentoResponse buscar(Long id) {
        return mapper.toResponse(buscarOuFalhar(id));
    }

    @Transactional
    public AgendamentoResponse confirmar(Long id) {
        Agendamento a = buscarOuFalhar(id);
        if (a.getStatus() != StatusAgendamento.AGUARDANDO_CONFIRMACAO) {
            throw new BusinessException("Somente agendamentos aguardando confirmação podem ser confirmados");
        }
        a.setStatus(StatusAgendamento.CONFIRMADO);
        return mapper.toResponse(a);
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento a = buscarOuFalhar(id);
        if (a.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new BusinessException("Agendamento concluído não pode ser cancelado");
        }
        a.setStatus(StatusAgendamento.CANCELADO);
        return mapper.toResponse(a);
    }

    private Agendamento buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Agendamento não encontrado"));
    }

    private void validarIntervalo(AgendamentoRequest req) {
        if (!req.fim().isAfter(req.inicio())) {
            throw new BusinessException("Fim deve ser depois do início");
        }
    }
}