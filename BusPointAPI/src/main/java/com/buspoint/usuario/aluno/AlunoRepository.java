package com.buspoint.usuario.aluno;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByMatricula(Integer valor);

    boolean existsByMatriculaAndIdUsuarioNot(Integer valor, Long idUsuario);

    boolean existsByMatriculaAndIdUsuarioNot(String matricula, Long id);

}
