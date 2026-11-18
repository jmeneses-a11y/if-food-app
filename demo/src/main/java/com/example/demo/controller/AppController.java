package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Pedido;
import com.example.demo.model.Produto;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.ProdutoRepository;
import com.example.demo.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AppController {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private ProdutoRepository produtoRepo;

    @Autowired
    private PedidoRepository pedidoRepo;

    // 1. PÁGINA INICIAL (VITRINE DE PRODUTOS DO IF)
    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("usuario", logado);
        model.addAttribute("produtos", produtoRepo.findByQuantidadeGreaterThan(0));
        return "index";
    }

    // 2. CADASTRO DE ALUNO (COMPRADOR OU VENDEDOR)
    @PostMapping("/cadastrar-usuario")
    public String cadastrarUsuario(Usuario usuario, HttpSession session) {
        usuarioRepo.save(usuario);
        session.setAttribute("usuarioLogado", usuario);
        return "redirect:/";
    }

    // 3. LOGIN E LOGOUT
    @PostMapping("/login")
    public String login(@RequestParam String matricula, @RequestParam String senha, HttpSession session) {
        Usuario usuario = usuarioRepo.findByMatriculaAndSenha(matricula, senha);
        if (usuario != null) {
            session.setAttribute("usuarioLogado", usuario);
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // 4. VENDEDOR CADASTRA NOVO PRODUTO
    @PostMapping("/cadastrar-produto")
    public String cadastrarProduto(Produto produto, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado != null && "VENDEDOR".equals(logado.getTipo())) {
            produto.setVendedor(logado);
            produtoRepo.save(produto);
        }
        return "redirect:/";
    }

    // 5. COMPRADOR RESERVA PRODUTO PARA O INTERVALO
    @PostMapping("/reservar/{produtoId}")
    public String reservar(@PathVariable Long produtoId,
                           @RequestParam Integer quantidade,
                           @RequestParam String horarioRetirada,
                           HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Produto produto = produtoRepo.findById(produtoId).orElse(null);

        if (logado != null && produto != null && produto.getQuantidade() >= quantidade) {
            // Desconta do estoque
            produto.setQuantidade(produto.getQuantidade() - quantidade);
            produtoRepo.save(produto);

            // Cria o pedido de reserva
            Pedido pedido = new Pedido();
            pedido.setComprador(logado);
            pedido.setProduto(produto);
            pedido.setQuantidade(quantidade);
            pedido.setHorarioRetirada(horarioRetirada);
            pedidoRepo.save(pedido);
        }
        return "redirect:/meus-pedidos";
    }

    // 6. TELA DE PEDIDOS (TANTO DO COMPRADOR QUANTO DO VENDEDOR)
    @GetMapping("/meus-pedidos")
    public String meusPedidos(Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null) return "redirect:/";

        model.addAttribute("usuario", logado);
        model.addAttribute("compras", pedidoRepo.findByComprador(logado));
        model.addAttribute("vendas", pedidoRepo.findByProdutoVendedor(logado));
        return "pedidos";
    }
}