package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.List;

/** Constrói rotas para um problema. Cada rota é a sequência de índices de paradas (1..n). */
public interface Heuristica {

    String nome();

    List<List<Integer>> resolver(Problema problema, MatrizDistancias matriz);
}
