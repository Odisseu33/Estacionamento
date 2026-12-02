package br.gov.sp.etec.estacionamento.repository;

import br.gov.sp.etec.estacionamento.entity.VeiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface VeiculoRepository extends JpaRepository<VeiculoEntity, Long> {

    // A linha é compartilhada inclusive quando o pátio ainda está vazio.
    @Query(value = "select id from controle_entrada where id = 1 for update", nativeQuery = true)
    int bloquearEntradas();

    @Query("""
            select count(v) > 0 from VeiculoEntity v
            where upper(replace(replace(v.placa, '-', ''), ' ', '')) = :placa
              and (:somenteEstacionados = false or v.horaSaida is null)
            """)
    boolean existePlaca(String placa, boolean somenteEstacionados);

    long countByHoraSaidaIsNull();

    List<VeiculoEntity> findByHoraSaidaIsNull();
}
