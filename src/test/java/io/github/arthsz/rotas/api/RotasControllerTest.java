package io.github.arthsz.rotas.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RotasControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Test
    void otimizaOExemplo() throws Exception {
        String corpo = json.writeValueAsString(Exemplo.gerar(25, 3, 120, 7));
        mvc.perform(post("/api/rotas/otimizar").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comparacao", hasSize(4)))
                .andExpect(jsonPath("$.comparacao[0].diferencaParaMelhor").value(0.0))
                .andExpect(jsonPath("$.rotas[0].paradas[0].ordem").value(1))
                .andExpect(jsonPath("$.distanciaKm").isNumber());
    }

    @Test
    void exemploRespeitaParametros() throws Exception {
        mvc.perform(get("/api/rotas/exemplo").param("paradas", "8").param("veiculos", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paradas", hasSize(8)))
                .andExpect(jsonPath("$.veiculos").value(2));
    }

    @Test
    void validaCamposObrigatorios() throws Exception {
        String corpo = """
                {"deposito": {"lat": -23.18}, "paradas": [], "veiculos": 0, "capacidadeKg": 10}
                """;
        mvc.perform(post("/api/rotas/otimizar").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("veiculos")))
                .andExpect(jsonPath("$.detail", containsString("deposito.lng")));
    }

    @Test
    void paradaQueNaoCabeNoVeiculoDevolve422() throws Exception {
        String corpo = """
                {"deposito": {"lat": -23.18, "lng": -46.89}, "veiculos": 1, "capacidadeKg": 10,
                 "paradas": [{"id": "A", "lat": -23.19, "lng": -46.88, "pesoKg": 50}]}
                """;
        mvc.perform(post("/api/rotas/otimizar").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("não cabe")));
    }

    @Test
    void avisaQuandoAFrotaNaoComportaACarga() throws Exception {
        String corpo = json.writeValueAsString(Exemplo.gerar(20, 1, 40, 3));
        mvc.perform(post("/api/rotas/otimizar").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avisos[0]", containsString("capacidade da frota")));
    }

    @Test
    void paginaDoMapaEDocumentacao() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/rotas/otimizar']").exists());
    }
}
