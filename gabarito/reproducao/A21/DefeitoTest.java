package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.CategoriaRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.FiltroRelatos;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private RelatoService relatoService;

  @Autowired private CategoriaService categoriaService;

  @Autowired private CidadaosDeTeste cidadaos;

  @Autowired private EntityManagerFactory entityManagerFactory;

  @Test
  void listagemComVinteAutoresNaoConsultaEnderecoPorItem() {
    Integer categoriaId =
        categoriaService
            .criar(new CategoriaRegistroDTO("Consultas " + UUID.randomUUID(), "consulta"))
            .getId();
    for (int i = 0; i < 20; i++) {
      var cidadao = cidadaos.cadastrar("Cidadão " + i, "Bairro " + i);
      relatoService.registrar(
          cidadao.usuarioId(),
          new RelatoRegistroDTO(categoriaId, "Relato " + i, -6.08, -38.38),
          null,
          null,
          null);
    }

    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();
    try {
      var resultado =
          relatoService.listarTodos(new FiltroRelatos(null, categoriaId), PageRequest.of(0, 20));

      assertThat(resultado.getContent()).hasSize(20);
      assertThat(resultado.getContent())
          .allSatisfy(relato -> assertThat(relato.getBairro()).startsWith("Bairro "));
      assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(3);
    } finally {
      statistics.setStatisticsEnabled(false);
    }
  }
}
