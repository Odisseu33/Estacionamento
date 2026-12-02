package br.gov.sp.etec.estacionamento;

import br.gov.sp.etec.estacionamento.config.DadosIniciais;
import br.gov.sp.etec.estacionamento.entity.UsuarioEntity;
import br.gov.sp.etec.estacionamento.repository.UsuarioRepository;
import br.gov.sp.etec.estacionamento.repository.VeiculoRepository;
import br.gov.sp.etec.estacionamento.service.VeiculoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:estacionamento-teste")
class EstacionamentoApplicationTests {

    @Autowired DadosIniciais dados;
    @Autowired UsuarioRepository usuarios;
    @Autowired VeiculoRepository veiculos;
    @Autowired VeiculoService movimentacao;
    @Autowired PasswordEncoder encoder;

    @Test
    void segundaInicializacaoPreservaSaidasEContasExistentes() {
        var admin = usuarios.findByEmail("Admin");
        assertThat(encoder.matches("Admin", admin.getSenhaHash())).isTrue();
        assertThat(veiculos.count()).isEqualTo(5);
        var estacionados = veiculos.findByHoraSaidaIsNull();
        assertThat(estacionados).hasSize(3);
        var id = estacionados.getFirst().getId();
        assertThat(movimentacao.registrarSaida(id)).isTrue();

        var antigo = new UsuarioEntity();
        antigo.setEmail("conta@example.invalid");
        antigo.setSenha("senha-anterior");
        usuarios.save(antigo);
        dados.run();

        assertThat(usuarios.count()).isEqualTo(2);
        assertThat(usuarios.findByEmail("Admin").getSenhaHash()).isEqualTo(admin.getSenhaHash());
        var migrado = usuarios.findByEmail("conta@example.invalid");
        assertThat(migrado.getSenha()).isNull();
        assertThat(encoder.matches("senha-anterior", migrado.getSenhaHash())).isTrue();
        assertThat(veiculos.count()).isEqualTo(5);
        assertThat(veiculos.countByHoraSaidaIsNull()).isEqualTo(2);
        assertThat(veiculos.findById(id).orElseThrow().getHoraSaida()).isNotNull();
    }
}
