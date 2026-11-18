package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Busca o aluno pela matrícula e senha na hora de fazer login
    Usuario findByMatriculaAndSenha(String matricula, String senha);
}