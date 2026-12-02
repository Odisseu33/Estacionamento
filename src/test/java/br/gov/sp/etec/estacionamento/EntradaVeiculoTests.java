package br.gov.sp.etec.estacionamento;

import br.gov.sp.etec.estacionamento.entity.VeiculoEntity;
import br.gov.sp.etec.estacionamento.model.Veiculo;
import br.gov.sp.etec.estacionamento.repository.VeiculoRepository;
import br.gov.sp.etec.estacionamento.service.VeiculoService;
import br.gov.sp.etec.estacionamento.service.VeiculoService.ResultadoEntrada;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:entradas")
class EntradaVeiculoTests {

    @Autowired VeiculoRepository repository;
    @Autowired VeiculoService service;

    @Test
    void bloqueiaPlacaAntigaAteRegistrarSaida() {
        var anterior = new VeiculoEntity();
        anterior.setPlaca(" abc-1234 ");
        anterior.setHoraEntrada(LocalDateTime.now().minusHours(2));
        anterior.setEstacionado(true);
        repository.save(anterior);
        long total = repository.count();

        assertThat(entrar("ABC1234")).isEqualTo(ResultadoEntrada.JA_ESTACIONADO);
        assertThat(repository.count()).isEqualTo(total);
        assertThat(service.registrarSaida(anterior.getId())).isTrue();
        assertThat(entrar("Abc-1234")).isEqualTo(ResultadoEntrada.REGISTRADA);
        assertThat(repository.count()).isEqualTo(total + 1);
        assertThat(repository.findById(anterior.getId()).orElseThrow().getHoraSaida()).isNotNull();
    }

    @Test
    void apenasUmaEntradaSimultaneaOcupaVaga() throws Exception {
        var inicio = new CyclicBarrier(2);
        Callable<ResultadoEntrada> tentativa = () -> {
            inicio.await(5, TimeUnit.SECONDS);
            return entrar("TST1A23");
        };
        long ocupadas = repository.countByHoraSaidaIsNull();
        try (var executor = Executors.newFixedThreadPool(2)) {
            var resultados = executor.invokeAll(List.of(tentativa, tentativa), 10, TimeUnit.SECONDS);
            assertThat(List.of(resultados.get(0).get(), resultados.get(1).get()))
                    .containsExactlyInAnyOrder(ResultadoEntrada.REGISTRADA, ResultadoEntrada.JA_ESTACIONADO);
        }
        assertThat(repository.countByHoraSaidaIsNull()).isEqualTo(ocupadas + 1);
    }

    private ResultadoEntrada entrar(String placa) {
        var veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        return service.cadastrarVeiculo(veiculo);
    }
}
