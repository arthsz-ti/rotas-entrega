package io.github.arthsz.rotas.repoe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.arthsz.rotas.api.Dtos.OtimizacaoRequest;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ClienteRepoeTest {

    private MockRestServiceServer servidor;
    private ClienteRepoe cliente;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = new ClienteRepoe(builder,
                new RepoeProperties("http://repoe.local", "abc123", -23.18, -46.89));
    }

    @Test
    void converteEntregasEmRequisicao() {
        servidor.expect(requestTo("http://repoe.local/api/entregas/?data=2026-12-14&status=pendente"))
                .andExpect(header("Authorization", "Token abc123"))
                .andRespond(withSuccess("""
                        [{"id": 7, "cliente": "Ana", "endereco": "Rua A, 10", "latitude": -23.19,
                          "longitude": -46.88, "peso_kg": 4.5, "status": "pendente"},
                         {"id": 8, "cliente": "Beto", "endereco": "Rua B, 20", "latitude": -23.17,
                          "longitude": -46.90, "peso_kg": null, "status": "pendente"}]
                        """, MediaType.APPLICATION_JSON));

        OtimizacaoRequest req = cliente.requisicaoDoDia(LocalDate.of(2026, 12, 14), 2, 100);

        assertThat(req.paradas()).hasSize(2);
        assertThat(req.paradas().get(0).id()).isEqualTo("#7");
        assertThat(req.paradas().get(0).nome()).isEqualTo("Ana · Rua A, 10");
        assertThat(req.paradas().get(1).pesoOuZero()).isZero();
        assertThat(req.deposito().lat()).isEqualTo(-23.18);
        servidor.verify();
    }

    @Test
    void falhaDoRepoeViraExcecaoClara() {
        servidor.expect(requestTo("http://repoe.local/api/entregas/?data=2026-12-14&status=pendente"))
                .andRespond(withServerError());
        assertThatThrownBy(() -> cliente.entregasPendentes(LocalDate.of(2026, 12, 14)))
                .isInstanceOf(RepoeIndisponivelException.class)
                .hasMessageContaining("repoe.local");
    }
}
