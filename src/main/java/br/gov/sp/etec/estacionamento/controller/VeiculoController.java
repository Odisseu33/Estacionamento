package br.gov.sp.etec.estacionamento.controller;

import br.gov.sp.etec.estacionamento.entity.VeiculoEntity;
import br.gov.sp.etec.estacionamento.model.Veiculo;
import br.gov.sp.etec.estacionamento.service.VeiculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/veiculos")
public class VeiculoController {

    @Autowired
    private VeiculoService service;

    @Value("${estacionamento.vagas:50}")
    private int totalVagas;


    @GetMapping
    public String listarVeiculos(Model model) {
        model.addAttribute("veiculos", service.listaVeiculosEstacionados());
        return "veiculos";
    }

    @PostMapping("/cadastrar")
    public String cadastrar(Veiculo veiculo, RedirectAttributes redirect) {
        var resultado = service.cadastrarVeiculo(veiculo);
        if (resultado == VeiculoService.ResultadoEntrada.REGISTRADA) {
            return "redirect:/painel";
        }
        redirect.addFlashAttribute("veiculo", veiculo);
        if (resultado == VeiculoService.ResultadoEntrada.LOTADO) {
            return "redirect:/veiculos/registrar-entrada?lotado=true";
        }
        String erro = resultado == VeiculoService.ResultadoEntrada.JA_ESTACIONADO
                ? "Este veículo já está estacionado. Registre a saída antes de uma nova entrada."
                : "Informe uma placa de até 7 caracteres, sem contar o hífen.";
        redirect.addFlashAttribute("erroEntrada", erro);
        return "redirect:/veiculos/registrar-entrada";
    }

    @GetMapping("/registrar-entrada")
    public String registrarEntrada(@ModelAttribute Veiculo veiculo, Model model) {
        model.addAttribute("vagasDisponiveis",
                Math.max(0, totalVagas - service.listaVeiculosEstacionados().size()));
        return "registrar-entrada";
    }

    @GetMapping("/saida")
    public String registrarSaida(Model model) {
        List<VeiculoEntity> veiculos = service.listaVeiculosEstacionados();
        model.addAttribute("veiculos", veiculos);
        return "registrar-saida";
    }

    @GetMapping("/saida/{id}")
    public String getVeiculo(@PathVariable Long id, Model model) {
        List<VeiculoEntity> veiculos = service.listaVeiculosEstacionados();
        model.addAttribute("veiculos", veiculos);
        var selecionado = veiculos.stream().filter(v -> v.getId().equals(id)).findFirst();
        if (selecionado.isEmpty()) {
            return "redirect:/veiculos/saida?indisponivel";
        }
        model.addAttribute("veiculo", selecionado.get());
        return "registrar-saida";
    }

    @PostMapping("/saida/{id}")
    public String efetuarSaida(@PathVariable Long id) {
        if (!service.registrarSaida(id)) {
            return "redirect:/veiculos/saida?indisponivel";
        }
        return "redirect:/painel";
    }
}
