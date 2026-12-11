package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.stream.IntStream;
import org.hibernate.Session;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private CidadaosDeTeste cidadaos;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private TransactionTemplate transactionTemplate;
  @Autowired private EntityManager entityManager;

  @Test
  void saneamentoLimitaEntidadesGerenciadasPorLote() {
    Cidadao autor = cidadaos.cadastrar("Autor dos lotes");
    Long relatoBase = relatoService.registrar(
        autor.usuarioId(),
        new RelatoRegistroDTO(1, "Saneamento em lotes", -6.08, -38.38),
        null,
        null,
        null).getId();
    List<Object[]> candidatos = IntStream.range(0, 499)
        .mapToObj(i -> new Object[] {"https://cdn.test/base//" + i + ".jpg", relatoBase})
        .toList();
    jdbcTemplate.batchUpdate(
        """
        INSERT INTO relatos (perfil_id, categoria_id, status, descricao, url_foto, latitude, longitude)
        SELECT perfil_id, categoria_id, status, descricao, ?, latitude, longitude
        FROM relatos WHERE id = ?
        """,
        candidatos);
    jdbcTemplate.update(
        "UPDATE relatos SET url_foto = 'https://cdn.test/base//original.jpg' WHERE id = ?",
        relatoBase);

    Integer entidadesGerenciadas = transactionTemplate.execute(status -> {
      assertThat(relatoService.sanearUrlsFotos("https://cdn.test/base/")).isEqualTo(500);
      return entityManager.unwrap(Session.class).getStatistics().getEntityCount();
    });

    assertThat(entidadesGerenciadas).isLessThanOrEqualTo(50);
    Integer pendentes = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM relatos WHERE url_foto LIKE 'https://cdn.test/base//%'",
        Integer.class);
    assertThat(pendentes).isZero();
  }
}
