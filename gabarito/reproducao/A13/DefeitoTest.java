package io.github.franciscopaulinoq.zelaseveriano.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.Role;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DefeitoTest {

  @Test
  void tokenDeAcessoComOutroEmissorEhRecusado() {
    Instant agora = Instant.parse("2026-03-10T15:00:00Z");
    String segredo = "12345678901234567890123456789012";
    AccessTokenValidator validator =
        new AccessTokenValidator(Clock.fixed(agora, ZoneOffset.UTC), segredo);
    String token =
        JWT.create()
            .withIssuer("outro-emissor")
            .withSubject(UUID.randomUUID().toString())
            .withClaim("role", Role.CIDADAO.name())
            .withClaim("tipo", "acesso")
            .withExpiresAt(agora.plus(Duration.ofHours(1)))
            .sign(Algorithm.HMAC256(segredo));

    assertThat(validator.verificar(token)).isEmpty();
  }
}
