package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.CategoriaRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Categoria;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Perfil;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Relato;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.PerfilRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private CategoriaService categoriaService;

  @Autowired private CategoriaRepository categoriaRepository;

  @Autowired private RelatoRepository relatoRepository;

  @Autowired private PerfilRepository perfilRepository;

  @Autowired private CidadaosDeTeste cidadaos;

  @Autowired private EntityManagerFactory entityManagerFactory;

  @Test
  void resumoNaoCarregaHistoricoDaCategoria() {
    Integer categoriaId =
        categoriaService
            .criar(new CategoriaRegistroDTO("Carga " + UUID.randomUUID(), "carga"))
            .getId();
    Categoria categoria = categoriaRepository.findById(categoriaId).orElseThrow();
    var cidadao = cidadaos.cadastrar("Cidadão de teste");
    Perfil perfil = perfilRepository.findById(cidadao.perfilId()).orElseThrow();
    for (int i = 0; i < 203; i++) {
      StatusRelato status = i < 200 ? StatusRelato.CONCLUIDO : StatusRelato.PENDENTE;
      relatoRepository.save(
          Relato.builder()
              .perfil(perfil)
              .categoria(categoria)
              .status(status)
              .descricao("Relato " + i)
              .latitude(-6.08)
              .longitude(-38.38)
              .build());
    }

    Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    statistics.setStatisticsEnabled(true);
    statistics.clear();
    try {
      var resumo = categoriaService.obterResumo(categoriaId);

      assertThat(resumo.totalPendentes()).isEqualTo(3);
      assertThat(resumo.possuiPendencias()).isTrue();
      assertThat(statistics.getEntityLoadCount()).isLessThanOrEqualTo(10);
    } finally {
      statistics.setStatisticsEnabled(false);
    }
  }
}
