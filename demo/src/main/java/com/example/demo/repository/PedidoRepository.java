package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Pedido;
import com.example.demo.model.Usuario;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    // Lista os pedidos feitos por um aluno comprador
    List<Pedido> findByComprador(Usuario comprador);

    // Lista os pedidos recebidos por um aluno vendedor
    List<Pedido> findByProdutoVendedor(Usuario vendedor);
}