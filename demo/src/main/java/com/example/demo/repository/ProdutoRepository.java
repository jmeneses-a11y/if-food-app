package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Produto;
import com.example.demo.model.Usuario;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    // Lista apenas os produtos que ainda têm estoque maior que 0
    List<Produto> findByQuantidadeGreaterThan(Integer quantidade);

    // Lista os produtos de um vendedor específico
    List<Produto> findByVendedor(Usuario vendedor);
}