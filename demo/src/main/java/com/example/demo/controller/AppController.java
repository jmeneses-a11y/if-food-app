package com.example.demo.controller;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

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

    @GetMapping("/")
    public String index(Model model, HttpSession session, @RequestParam(required = false) String erro) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        model.addAttribute("usuario", logado);
        model.addAttribute("erro", erro);
        model.addAttribute("produtos", produtoRepo.findByQuantidadeGreaterThanAndAtivoTrue(0));
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(Model model, HttpSession session, @RequestParam(required = false) String erro) {
        if (session.getAttribute("usuarioLogado") != null) {
            return "redirect:/";
        }
        model.addAttribute("erro", erro);
        return "login";
    }

    @GetMapping("/minha-loja")
    public String minhaLoja(Model model, HttpSession session, @RequestParam(required = false) String erro) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null) {
            return "redirect:/login";
        }
        if (!"VENDEDOR".equals(logado.getTipo())) {
            return "redirect:/?erro=Apenas+vendedores+podem+acessar+a+lojinha";
        }
        model.addAttribute("usuario", logado);
        model.addAttribute("erro", erro);
        model.addAttribute("meusProdutos", produtoRepo.findByVendedorAndAtivoTrue(logado));
        return "vendedor";
    }

    @PostMapping("/cadastrar-usuario")
    public String cadastrarUsuario(Usuario usuario, HttpSession session) {
        String email = usuario.getEmailInstitucional() != null ? usuario.getEmailInstitucional().trim().toLowerCase() : "";

        if (!email.contains("@") || (!email.contains("if") && !email.endsWith(".edu.br"))) {
            return "redirect:/login?erro=Use+um+email+institucional+valido+do+IF";
        }

        usuario.setEmailInstitucional(email);
        if (usuario.getTelefone() != null) {
            usuario.setTelefone(usuario.getTelefone().replaceAll("\\D", ""));
        }
        usuarioRepo.save(usuario);
        session.setAttribute("usuarioLogado", usuario);

        if ("VENDEDOR".equals(usuario.getTipo())) {
            return "redirect:/minha-loja";
        }
        return "redirect:/";
    }

    @PostMapping("/login")
    public String login(@RequestParam String loginInput, @RequestParam String senha, HttpSession session) {
        String valor = loginInput.trim().toLowerCase();
        Usuario usuario = usuarioRepo.findByEmailInstitucionalAndSenha(valor, senha);
        if (usuario == null) {
            usuario = usuarioRepo.findByMatriculaAndSenha(loginInput.trim(), senha);
        }
        if (usuario != null) {
            session.setAttribute("usuarioLogado", usuario);
            if ("VENDEDOR".equals(usuario.getTipo())) {
                return "redirect:/minha-loja";
            }
            return "redirect:/";
        }
        return "redirect:/login?erro=Email+institucional+ou+senha+invalidos";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @PostMapping("/cadastrar-produto")
    public String cadastrarProduto(Produto produto,
                                   @RequestParam("arquivoFoto") MultipartFile arquivoFoto,
                                   HttpSession session) throws IOException {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado != null && "VENDEDOR".equals(logado.getTipo())) {
            if (arquivoFoto != null && !arquivoFoto.isEmpty()) {
                String tipoArquivo = arquivoFoto.getContentType();
                String base64 = Base64.getEncoder().encodeToString(arquivoFoto.getBytes());
                produto.setFotoBase64("data:" + tipoArquivo + ";base64," + base64);
            }
            produto.setAtivo(true);
            produto.setVendedor(logado);
            produtoRepo.save(produto);
        }
        return "redirect:/minha-loja";
    }

    @PostMapping("/atualizar-estoque/{id}")
    public String atualizarEstoque(@PathVariable Long id, @RequestParam Integer novaQuantidade, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Produto produto = produtoRepo.findById(id).orElse(null);
        if (logado != null && produto != null && produto.getVendedor().getId().equals(logado.getId())) {
            produto.setQuantidade(novaQuantidade);
            produtoRepo.save(produto);
        }
        return "redirect:/minha-loja";
    }

    @PostMapping("/excluir-produto/{id}")
    public String excluirProduto(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Produto produto = produtoRepo.findById(id).orElse(null);
        if (logado != null && produto != null && produto.getVendedor().getId().equals(logado.getId())) {
            produto.setAtivo(false);
            produto.setQuantidade(0);
            produtoRepo.save(produto);
        }
        return "redirect:/minha-loja";
    }

    @PostMapping("/reservar/{produtoId}")
    public String reservar(@PathVariable Long produtoId,
                           @RequestParam Integer quantidade,
                           @RequestParam String horarioRetirada,
                           @RequestParam String formaPagamento,
                           @RequestParam(required = false) String precisaTroco,
                           @RequestParam(required = false) String valorTroco,
                           @RequestParam(required = false) String confirmouPix,
                           @RequestParam(value = "comprovantePix", required = false) MultipartFile comprovantePix,
                           HttpSession session) throws IOException {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Produto produto = produtoRepo.findById(produtoId).orElse(null);

        if (logado == null || produto == null || !produto.isAtivo() || quantidade == null || quantidade <= 0 || produto.getQuantidade() < quantidade) {
            return "redirect:/?erro=Nao+foi+possivel+realizar+a+reserva.+Verifique+o+estoque.";
        }

        String comprovanteBase64 = null;
        if ("PIX".equals(formaPagamento)) {
            if (confirmouPix == null) {
                return "redirect:/?erro=Para+reservar+via+PIX,+efetue+o+pagamento+e+marque+a+confirmacao.";
            }
            if (comprovantePix == null || comprovantePix.isEmpty()) {
                return "redirect:/?erro=Para+reservar+via+PIX,+anexe+a+foto+do+comprovante.";
            }
            String tipoArquivo = comprovantePix.getContentType();
            if (tipoArquivo == null || !tipoArquivo.startsWith("image/")) {
                return "redirect:/?erro=Envie+uma+imagem+valida+para+o+comprovante+do+PIX.";
            }
            String base64 = Base64.getEncoder().encodeToString(comprovantePix.getBytes());
            comprovanteBase64 = "data:" + tipoArquivo + ";base64," + base64;
        }

        produto.setQuantidade(produto.getQuantidade() - quantidade);
        produtoRepo.save(produto);

        Pedido pedido = new Pedido();
        pedido.setComprador(logado);
        pedido.setProduto(produto);
        pedido.setQuantidade(quantidade);
        pedido.setHorarioRetirada(horarioRetirada);
        pedido.setFormaPagamento(formaPagamento);
        pedido.setComprovantePixBase64(comprovanteBase64);

        if ("DINHEIRO".equals(formaPagamento)) {
            if ("SIM".equals(precisaTroco) && valorTroco != null && !valorTroco.trim().isEmpty()) {
                pedido.setDetalheTroco("Troco para R$ " + valorTroco.trim());
            } else {
                pedido.setDetalheTroco("Nao precisa de troco");
            }
        } else {
            pedido.setDetalheTroco("Pago antecipado via PIX");
        }

        pedido.setStatus("RESERVADO");
        pedidoRepo.save(pedido);

        return "redirect:/meus-pedidos";
    }

    @GetMapping("/meus-pedidos")
    public String meusPedidos(Model model, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        if (logado == null) return "redirect:/login";

        List<Pedido> compras = pedidoRepo.findByComprador(logado);
        List<Pedido> vendas = pedidoRepo.findByProdutoVendedor(logado);

        double totalFaturado = 0.0;
        int totalItensVendidos = 0;
        for (Pedido v : vendas) {
            if ("ENTREGUE".equals(v.getStatus())) {
                totalFaturado += v.getQuantidade() * v.getProduto().getPreco();
                totalItensVendidos += v.getQuantidade();
            }
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("compras", compras);
        model.addAttribute("vendas", vendas);
        model.addAttribute("totalFaturado", totalFaturado);
        model.addAttribute("totalItensVendidos", totalItensVendidos);
        return "pedidos";
    }

    @PostMapping("/pedido/pronto/{id}")
    public String pedidoPronto(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Pedido pedido = pedidoRepo.findById(id).orElse(null);

        if (logado != null && pedido != null && pedido.getProduto().getVendedor().getId().equals(logado.getId())) {
            pedido.setStatus("PRONTO");
            pedidoRepo.save(pedido);
        }
        return "redirect:/meus-pedidos";
    }

    @PostMapping("/pedido/entregar/{id}")
    public String entregarPedido(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Pedido pedido = pedidoRepo.findById(id).orElse(null);

        if (logado != null && pedido != null && pedido.getProduto().getVendedor().getId().equals(logado.getId())) {
            pedido.setStatus("ENTREGUE");
            pedidoRepo.save(pedido);
        }
        return "redirect:/meus-pedidos";
    }

    @PostMapping("/pedido/cancelar/{id}")
    public String cancelarPedido(@PathVariable Long id, HttpSession session) {
        Usuario logado = (Usuario) session.getAttribute("usuarioLogado");
        Pedido pedido = pedidoRepo.findById(id).orElse(null);

        if (logado != null && pedido != null && ("RESERVADO".equals(pedido.getStatus()) || "PRONTO".equals(pedido.getStatus()))) {
            boolean ehComprador = pedido.getComprador().getId().equals(logado.getId());
            boolean ehVendedor = pedido.getProduto().getVendedor().getId().equals(logado.getId());

            if (ehComprador || ehVendedor) {
                pedido.setStatus("CANCELADO");
                pedidoRepo.save(pedido);

                Produto produto = pedido.getProduto();
                produto.setQuantidade(produto.getQuantidade() + pedido.getQuantidade());
                produtoRepo.save(produto);
            }
        }
        return "redirect:/meus-pedidos";
    }
}