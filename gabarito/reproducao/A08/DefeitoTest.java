package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.ReclassificacaoRelatosDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.exception.RecursoNaoEncontradoException;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.util.LinkedHashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private CidadaosDeTeste cidadaos;

  @Test
  void falhaEmQualquerItemRestauraAsCategoriasAnteriores() {
    Cidadao cidadao = cidadaos.cadastrar("Autor da Atomicidade");
    Long relatoId =
        relatoService
            .registrar(
                cidadao.usuarioId(),
                new RelatoRegistroDTO(1, "Relato original", -6.08, -38.38),
                null,
                null,
                null)
            .getId();
    LinkedHashSet<Long> ids = new LinkedHashSet<>(List.of(relatoId, 999999L));

    assertThatThrownBy(
            () -> relatoService.reclassificar(new ReclassificacaoRelatosDTO(ids, 3)))
        .isInstanceOf(RecursoNaoEncontradoException.class);

    Integer categoriaAtual =
        jdbcTemplate.queryForObject(
            "SELECT categoria_id FROM relatos WHERE id = ?", Integer.class, relatoId);
    assertThat(categoriaAtual).isEqualTo(1);
  }
}
