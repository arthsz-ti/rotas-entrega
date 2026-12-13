# 🚚 Rotas de Entrega

**API em Java que decide a ordem de entrega de cada veículo, respeitando a capacidade da frota, e compara quatro heurísticas de roteamento.**

[![CI](https://github.com/arthsz-ti/rotas-entrega/actions/workflows/ci.yml/badge.svg)](https://github.com/arthsz-ti/rotas-entrega/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/java-21-E76F00)
![Spring Boot](https://img.shields.io/badge/spring%20boot-3.5-6DB33F)
![Licença](https://img.shields.io/badge/licen%C3%A7a-MIT-green)

<p align="center"><img src="docs/mapa-exemplo.png" alt="Mapa com as rotas calculadas" width="900"></p>

Quem faz entrega local decide a ordem "no olho" e divide os pedidos entre os carros pela
intuição. Rota ruim custa combustível, hora extra e cliente esperando. Este projeto resolve
o **problema de roteamento de veículos com capacidade (CVRP)**: sair do depósito, visitar
cada entrega uma única vez, voltar, e não passar do peso que cada veículo aguenta.

Ele se integra ao [**Repõe**](https://github.com/arthsz-ti/repoe) (controle de estoque em Django):
com um clique, busca as entregas pendentes do dia pela API do Repõe e devolve as rotas no mapa.

## O que tem aqui

- **Quatro heurísticas**, executadas lado a lado para comparação:
  | Método | Ideia | Complexidade |
  |---|---|---|
  | Vizinho mais próximo | vai sempre para a entrega mais perto que ainda cabe no veículo | O(n²) |
  | Economias (Clarke-Wright) | começa com uma rota por entrega e junta as que mais economizam km | O(n² log n) |
  | + 2-opt | busca local que desfaz cruzamentos invertendo trechos da rota | por iteração O(n²) |
- **Vários veículos e capacidade** em kg, com aviso quando a frota não comporta a carga
- **Distância haversine** com fator de sinuosidade urbana (1,3) para estimar o trajeto pelas ruas
- **API REST documentada** com OpenAPI/Swagger e erros no padrão Problem Details (RFC 9457)
- **Integração com o Repõe** via `RestClient`, com token e tratamento de indisponibilidade (HTTP 502)
- **Mapa interativo** com Leaflet, servido pela própria aplicação
- **26 testes** (JUnit 5, AssertJ, MockMvc, MockRestServiceServer) e CI com build da imagem Docker

## Resultado real

Com as 15 entregas de demonstração do Repõe, 2 veículos de 120 kg:

| Método | Distância | Diferença |
|---|---|---|
| **Economias (Clarke-Wright)** | **37,5 km** | melhor |
| Economias + 2-opt | 37,5 km | 0% |
| Vizinho mais próximo + 2-opt | 44,8 km | +19% |
| Vizinho mais próximo | 47,6 km | +27% |

A diferença entre "ir no mais perto" e uma heurística bem escolhida passa de 10 km por dia
só nesse exemplo.

## Rodando

```bash
git clone https://github.com/arthsz-ti/rotas-entrega.git
cd rotas-entrega
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

- Mapa: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

### Junto com o Repõe (Docker Compose)

```bash
docker compose up --build -d
docker compose exec repoe python manage.py carregar_demo
docker compose exec repoe python manage.py drf_create_token demo     # copie o token
REPOE_TOKEN=<token> docker compose up -d rotas
```

Abra http://localhost:8080 e clique em **Entregas do Repõe**.

| Variável | Padrão | Uso |
|---|---|---|
| `REPOE_URL` | `http://localhost:8000` | endereço do Repõe |
| `REPOE_TOKEN` | vazio | token da API do Repõe |
| `DEPOSITO_LAT`, `DEPOSITO_LNG` | centro do exemplo | de onde os veículos saem |
| `PORT` | `8080` | porta HTTP |

## API

| Método | Rota | O que faz |
|---|---|---|
| POST | `/api/rotas/otimizar` | calcula as rotas e a comparação entre métodos |
| GET | `/api/rotas/exemplo?paradas=25&veiculos=3&capacidadeKg=120` | gera entregas fictícias |
| GET | `/api/rotas/repoe?data=2026-12-14&veiculos=2` | busca no Repõe e otimiza |

```bash
curl -s localhost:8080/api/rotas/exemplo?paradas=10 \
  | curl -s -X POST localhost:8080/api/rotas/otimizar -H "Content-Type: application/json" -d @-
```

```json
{
  "metodo": "Vizinho mais próximo + 2-opt",
  "distanciaKm": 20.2,
  "rotas": [
    { "veiculo": 1, "distanciaKm": 20.2, "cargaKg": 69.5, "ocupacao": 0.58,
      "paradas": [ { "ordem": 1, "id": "E08", "nome": "Hugo", "pesoKg": 3.6, "kmDesdeAnterior": 0.64 }, "..." ] }
  ],
  "comparacao": [ { "metodo": "Vizinho mais próximo + 2-opt", "distanciaKm": 20.2, "rotas": 1, "diferencaParaMelhor": 0.0 }, "..." ],
  "avisos": []
}
```

## Estrutura

```
src/main/java/io/github/arthsz/rotas/
├── dominio/        Coordenada (haversine), Parada, Problema, MatrizDistancias
├── otimizacao/     VizinhoMaisProximo, EconomiasClarkeWright, DoisOpt, Otimizador
├── api/            controller, DTOs com Bean Validation, tratamento de erros
└── repoe/          cliente HTTP da API do Repõe
src/main/resources/static/index.html   mapa (Leaflet)
```

As heurísticas implementam a mesma interface (`Heuristica`), e o 2-opt é um decorador
(`ComMelhoria2Opt`) que pode ser aplicado sobre qualquer uma delas.

## Testes

```bash
./mvnw verify
```

Além dos testes de API, os algoritmos são verificados por propriedades: toda entrega é
visitada exatamente uma vez, nenhuma rota passa da capacidade, o 2-opt nunca piora uma rota
e desfaz o cruzamento clássico do quadrado.

## Próximos passos

- [ ] Janelas de horário por entrega (VRPTW)
- [ ] Busca local entre rotas (relocate e swap)
- [ ] Distâncias reais pelas ruas com OSRM

> Clientes, endereços e coordenadas são fictícios.

---

Feito por [Arthur Saraiva](https://github.com/arthsz-ti) · Licença MIT
