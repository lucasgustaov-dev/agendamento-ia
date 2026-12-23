package Agendamento.java.spring.triagem.repository;

import Agendamento.java.spring.triagem.entity.Triagem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TriagemRepository extends JpaRepository<Triagem, Long> {
}
