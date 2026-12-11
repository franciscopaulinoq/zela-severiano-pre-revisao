package io.github.franciscopaulinoq.zelaseveriano.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;

class DefeitoTest {

  @Test
  void falhaDeLoginNaoRegistraSenhaEmNenhumNivel() {
    String senhaSecreta = "credencial-sigilosa-123";
    Logger logger = (Logger) LoggerFactory.getLogger(LoginAuditService.class);
    Level nivelOriginal = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);

    try {
      LoginAuditService service = new LoginAuditService(new ObjectMapper());
      var tentativa =
          service.interpretar(
              "{\"cpf\":\"52998224725\",\"senha\":\"" + senhaSecreta + "\"}");
      service.registrarFalha(tentativa, "autenticacao");

      assertThat(appender.list)
          .noneMatch(evento -> evento.getFormattedMessage().contains(senhaSecreta));
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(nivelOriginal);
      appender.stop();
    }
  }
}
