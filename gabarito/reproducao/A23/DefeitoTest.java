package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.domain.model.TotalRelatosPorStatus;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.HistoricoStatusRelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.PerfilRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.FileStorage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefeitoTest {

  @Mock private RelatoRepository relatoRepository;

  @Mock private PerfilRepository perfilRepository;

  @Mock private CategoriaRepository categoriaRepository;

  @Mock private FileStorage fileStorage;

  @Mock private HistoricoStatusRelatoRepository historicoRepository;

  @Spy private EstatisticasRelatosComposer estatisticasComposer = new EstatisticasRelatosComposer();

  @InjectMocks private RelatoService relatoService;

  @Test
  void estatisticasAgregamStatusUmaUnicaVez() {
    when(relatoRepository.contarPorStatus())
        .thenReturn(
            List.of(
                new TotalRelatosPorStatus(StatusRelato.PENDENTE, 2),
                new TotalRelatosPorStatus(StatusRelato.CONCLUIDO, 1)));

    var estatisticas = relatoService.obterEstatisticas();

    assertThat(estatisticas.total()).isEqualTo(3);
    assertThat(estatisticas.porStatus().get(StatusRelato.PENDENTE)).isEqualTo(2);
    verify(relatoRepository, times(1)).contarPorStatus();
  }
}
