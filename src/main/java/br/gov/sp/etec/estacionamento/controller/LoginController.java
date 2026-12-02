package br.gov.sp.etec.estacionamento.controller;

import br.gov.sp.etec.estacionamento.model.Usuario;
import br.gov.sp.etec.estacionamento.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    @Autowired
    private UsuarioService service;

    @GetMapping("/")
    public String index() {
        return "login";
    }

    @GetMapping("/cadastrar")
    public String cadastrar() {
        return "cadastrar";
    }

    @GetMapping("/cadastro")
    public String cadastroAlias() {
        return "cadastrar";
    }

    @PostMapping("/efetuar-cadastro")
    public String efetuarCadastro(Usuario usuario, Model model) {
        if (service.buscaUsuarioPorEmail(usuario.getEmail()) != null) {
            model.addAttribute("erro", "Já existe um usuário cadastrado com este e-mail.");
            return "cadastrar";
        }

        service.cadastrarUsuario(usuario);
        return "cadastro-sucess";
    }

    @PostMapping("/efetuar_cadastro")
    public String efetuarCadastroAlias(Usuario usuario, Model model) {
        return efetuarCadastro(usuario, model);
    }

    @GetMapping("/login/erro")
    public String erroLogin() {
        return "erro";
    }
}
