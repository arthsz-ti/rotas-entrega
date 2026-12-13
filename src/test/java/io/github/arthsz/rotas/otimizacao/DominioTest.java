package io.github.arthsz.rotas.otimizacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.data.Offset.offset;

import io.github.arthsz.rotas.dominio.Coordenada;
import io.github.arthsz.rotas.dominio.MatrizDistancias;
import io.github.arthsz.rotas.dominio.Parada;
import io.github.arthsz.rotas.dominio.Problema;
import java.util.List;
import org.junit.jupiter.api.Test;

class DominioTest {

    @Test
    void haversineEntreDuasCapitais() {
        Coordenada saoPaulo = new Coordenada(-23.5505, -46.6333);
        Coordenada rio = new Coordenada(-22.9068, -43.1729);
        assertThat(saoPaulo.distanciaKm(rio)).isCloseTo(360.7, offset(1.5));
    }

    @Test
    void matrizAplicaFatorUrbanoESimetria() {
        Coordenada a = new Coordenada(0, 0);
        Problema p = new Problema(a, List.of(new Parada("x", "x", new Coordenada(0, 0.01), 1)), 1, 10);
        MatrizDistancias reta = MatrizDistancias.de(p, 1.0);
        MatrizDistancias urbana = MatrizDistancias.de(p);
        assertThat(urbana.km(0, 1)).isCloseTo(reta.km(0, 1) * 1.3, offset(1e-9));
        assertThat(urbana.km(1, 0)).isEqualTo(urbana.km(0, 1));
        assertThat(urbana.distancia(List.of(1))).isCloseTo(2 * urbana.km(0, 1), offset(1e-9));
    }

    @Test
    void recusaParadaMaiorQueOVeiculo() {
        Coordenada c = new Coordenada(0, 0);
        assertThatThrownBy(() -> new Problema(c, List.of(new Parada("x", "x", c, 50)), 1, 40))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não cabe");
    }

    @Test
    void recusaCoordenadaInvalida() {
        assertThatThrownBy(() -> new Coordenada(91, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
