package Agendamento.java.spring.repository;

import Agendamento.java.spring.entity.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("SELECT a FROM Agendamento a WHERE a.profissionalId = :profissionalId " +
            "AND a.status NOT IN ('CANCELADO', 'CONCLUIDO') " +
            "AND a.inicio < :fim AND a.fim > :inicio")
    List<Agendamento> findConflitos(
            @Param("profissionalId") Long profissionalId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}