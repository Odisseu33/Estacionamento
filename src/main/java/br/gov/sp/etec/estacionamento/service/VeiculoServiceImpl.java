package br.gov.sp.etec.estacionamento.service;

import br.gov.sp.etec.estacionamento.entity.VeiculoEntity;
import br.gov.sp.etec.estacionamento.model.Veiculo;
import br.gov.sp.etec.estacionamento.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

@Service
public class VeiculoServiceImpl implements VeiculoService {

    @Autowired
    private VeiculoRepository repository;

    @Value("${estacionamento.vagas:50}")
    private int totalVagas;

    @Override
    @Transactional
    public ResultadoEntrada cadastrarVeiculo(Veiculo veiculo) {
        String placa = veiculo.getPlaca() == null ? ""
                : veiculo.getPlaca().replace(" ", "").replace("-", "").toUpperCase(Locale.ROOT);
        if (placa.isBlank() || placa.length() > 7) {
            return ResultadoEntrada.PLACA_INVALIDA;
        }

        repository.bloquearEntradas();
        if (repository.existePlaca(placa, true)) {
            return ResultadoEntrada.JA_ESTACIONADO;
        }
        if (repository.countByHoraSaidaIsNull() >= totalVagas) {
            return ResultadoEntrada.LOTADO;
        }

        var entrada = toEntity(veiculo);
        entrada.setPlaca(placa);
        repository.save(entrada);
        return ResultadoEntrada.REGISTRADA;
    }

    @Override
    public List<VeiculoEntity> listaVeiculos() {
        return repository.findAll();
    }

    @Override
    public List<VeiculoEntity> listaVeiculosEstacionados() {
        return repository.findByHoraSaidaIsNull();
    }

    @Override
    public VeiculoEntity buscaVeiculoPorId(Long id) {
        return repository.findById(id).orElseThrow();
    }

    @Override
    public boolean registrarSaida(Long id) {
        Optional<VeiculoEntity> encontrado = repository.findById(id);

        if (encontrado.isEmpty()) {
            return false;
        }

        VeiculoEntity entity = encontrado.get();

        if (entity.getHoraSaida() != null) {
            return false;
        }

        entity.setHoraSaida(LocalDateTime.now());
        entity.setEstacionado(false);
        repository.save(entity);
        return true;
    }

    @Override
    public boolean deletarVeiculo(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }

    @Override
    public VeiculoEntity atualizarVeiculo(VeiculoEntity veiculo) {
        return repository.save(veiculo);
    }

    private VeiculoEntity toEntity(Veiculo veiculo) {
        VeiculoEntity entity = new VeiculoEntity();
        entity.setModelo(veiculo.getModelo());
        entity.setCor(veiculo.getCor());
        entity.setObservacao(veiculo.getObservacao());
        entity.setHoraEntrada(LocalDateTime.now());
        entity.setEstacionado(true);
        return entity;
    }
}
