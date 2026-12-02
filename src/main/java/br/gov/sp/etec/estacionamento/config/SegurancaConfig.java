package br.gov.sp.etec.estacionamento.config;

import br.gov.sp.etec.estacionamento.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SegurancaConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    UserDetailsService usuarios(UsuarioRepository repository) {
        return login -> {
            var conta = repository.findByEmail(login);
            if (conta == null || conta.getSenhaHash() == null) {
                throw new UsernameNotFoundException("Usuário não encontrado");
            }
            return User.withUsername(conta.getEmail()).password(conta.getSenhaHash())
                    .roles("USUARIO").build();
        };
    }

    @Bean
    SecurityFilterChain seguranca(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(acesso -> acesso
                        .requestMatchers("/", "/cadastrar", "/cadastro", "/efetuar-cadastro",
                                "/efetuar_cadastro", "/login/erro", "/estacionamento.css", "/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/").loginProcessingUrl("/autenticar")
                        .usernameParameter("email").passwordParameter("senha")
                        .defaultSuccessUrl("/painel", true).failureUrl("/login/erro").permitAll())
                .logout(logout -> logout.logoutUrl("/sair").logoutSuccessUrl("/"))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frames -> frames.sameOrigin()))
                .build();
    }
}
