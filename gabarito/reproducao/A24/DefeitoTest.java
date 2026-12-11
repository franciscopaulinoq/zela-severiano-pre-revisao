package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.AvisoPublicacaoDTO;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private AvisoService avisoService;

  @Autowired private CidadaosDeTeste cidadaos;

  @Autowired private EntityManagerFactory entityManagerFactory;

  @Test
  void leituraEmLoteExecutaUmUnicoUpdate() {
    var cidadao = cidadaos.cadastrar("Cidadão de teste");
    List<Long> avisoIds = new ArrayList<>();
    for (int i = 0; i < 25; i++) {
      avisoIds.add(
          avisoService
              .publicar(
                  new AvisoPublicacaoDTO("Aviso " + i, "Conteúdo", List.of(cidadao.perfilId())))
              .id());
    }

    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();
    try {
      avisoService.marcarComoLidos(cidadao.usuarioId(), avisoIds);

      assertThat(statistics.getEntityUpdateCount()).isLessThanOrEqualTo(1);
      var avisos = avisoService.listarMeus(cidadao.usuarioId());
      assertThat(avisos).hasSize(25).allSatisfy(aviso -> assertThat(aviso.lidaEm()).isNotNull());
      assertThat(avisos.stream().map(aviso -> aviso.lidaEm()).distinct()).hasSize(1);
    } finally {
      statistics.setStatisticsEnabled(false);
    }
  }
}
