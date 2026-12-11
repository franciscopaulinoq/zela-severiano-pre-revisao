package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.FiltroRelatos;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private CidadaosDeTeste cidadaos;

  @Test
  void diaCivilDoFiltroNaoDependeDoFusoDaJvm() {
    TimeZone anterior = TimeZone.getDefault();
    try {
      TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
      Cidadao cidadao = cidadaos.cadastrar("Cidadão do Fuso");
      Long relatoId =
          relatoService
              .registrar(
                  cidadao.usuarioId(),
                  new RelatoRegistroDTO(1, "Relato no limite do dia", -6.08, -38.38),
                  null,
                  null,
                  null)
              .getId();
      jdbcTemplate.update(
          "UPDATE relatos SET criado_em = ? WHERE id = ?",
          OffsetDateTime.parse("2026-01-02T02:30:00Z"),
          relatoId);
      FiltroRelatos filtro =
          new FiltroRelatos(
              null, null, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1));

      var resultado = relatoService.listarTodos(filtro, PageRequest.of(0, 10));

      assertThat(resultado.getContent()).extracting(relato -> relato.getId()).contains(relatoId);
    } finally {
      TimeZone.setDefault(anterior);
    }
  }
}
