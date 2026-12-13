package io.github.arthsz.rotas.otimizacao;

import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.List;

/** Decorador: roda uma heurística construtiva e depois aplica 2-opt em cada rota. */
public final class ComMelhoria2Opt implements Heuristica {

    private final Heuristica base;

    public ComMelhoria2Opt(Heuristica base) {
        this.base = base;
    }

    @Override
    public String nome() {
        return base.nome() + " + 2-opt";
    }

    @Override
    public List<List<Integer>> resolver(Problema problema, MatrizDistancias matriz) {
        return DoisOpt.melhorarTodas(base.resolver(problema, matriz), matriz);
    }
}
