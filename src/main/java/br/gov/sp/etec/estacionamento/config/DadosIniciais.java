package br.gov.sp.etec.estacionamento.config;

import br.gov.sp.etec.estacionamento.entity.UsuarioEntity;
import br.gov.sp.etec.estacionamento.entity.VeiculoEntity;
import br.gov.sp.etec.estacionamento.repository.UsuarioRepository;
import br.gov.sp.etec.estacionamento.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final VeiculoRepository veiculos;
    private final PasswordEncoder encoder;
    private final int capacidade;
    private final String senhaInicial;

    public DadosIniciais(UsuarioRepository usuarios, VeiculoRepository veiculos,
                         PasswordEncoder encoder, @Value("${estacionamento.vagas:50}") int capacidade,
                         @Value("${ADMIN_PASSWORD:Admin}") String senhaInicial) {
        this.usuarios = usuarios;
        this.veiculos = veiculos;
        this.encoder = encoder;
        this.capacidade = capacidade;
        this.senhaInicial = senhaInicial;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (UsuarioEntity usuario : usuarios.findBySenhaIsNotNull()) {
            usuario.setSenhaHash(encoder.encode(usuario.getSenha()));
            usuario.setSenha(null);
        }
        if (usuarios.findByEmail("Admin") == null) {
            var admin = new UsuarioEntity();
            admin.setNome("Administrador");
            admin.setEmail("Admin");
            admin.setSenhaHash(encoder.encode(senhaInicial));
            usuarios.save(admin);
        }

        veiculos.bloquearEntradas();
        var agora = LocalDateTime.now().withNano(0);
        adicionar("ETC1A01", "Chevrolet Onix", "Prata", agora.minusMinutes(85), null);
        adicionar("ETC2B02", "Fiat Argo", "Branco", agora.minusMinutes(40), null);
        adicionar("ETC3C03", "Honda Fit", "Azul", agora.minusMinutes(15), null);
        adicionar("ETC4D04", "Toyota Corolla", "Cinza", agora.minusHours(4), agora.minusHours(2));
        adicionar("ETC5E05", "Volkswagen Gol", "Preto", agora.minusDays(1), agora.minusDays(1).plusHours(3));
    }

    private void adicionar(String placa, String modelo, String cor, LocalDateTime entrada, LocalDateTime saida) {
        if (veiculos.existePlaca(placa, false)
                || (saida == null && veiculos.countByHoraSaidaIsNull() >= capacidade)) {
            return;
        }
        var veiculo = new VeiculoEntity();
        veiculo.setPlaca(placa);
        veiculo.setModelo(modelo);
        veiculo.setCor(cor);
        veiculo.setHoraEntrada(entrada);
        veiculo.setHoraSaida(saida);
        veiculo.setEstacionado(saida == null);
        veiculos.save(veiculo);
    }
}
