package com.example.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Produto;
import com.example.demo.model.Usuario;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByQuantidadeGreaterThanAndAtivoTrue(Integer quantidade);
    List<Produto> findByVendedorAndAtivoTrue(Usuario vendedor);
}