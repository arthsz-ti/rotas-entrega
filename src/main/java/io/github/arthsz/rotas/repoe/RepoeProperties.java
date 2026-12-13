package io.github.arthsz.rotas.repoe;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Conexão com o Repõe (https://github.com/arthsz-ti/repoe).
 *
 * @param url       endereço base, ex.: http://localhost:8000
 * @param token     token da API (python manage.py drf_create_token demo)
 * @param depositoLat latitude do depósito de onde saem as entregas
 * @param depositoLng longitude do depósito
 */
@ConfigurationProperties(prefix = "rotas.repoe")
public record RepoeProperties(String url, String token, double depositoLat, double depositoLng) {
}
