package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.domain.model.Categoria;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Perfil;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Relato;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.HistoricoStatusRelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.PerfilRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.FileStorage;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefeitoTest {

  @Mock private RelatoRepository relatoRepository;
  @Mock private PerfilRepository perfilRepository;
  @Mock private CategoriaRepository categoriaRepository;
  @Mock private FileStorage fileStorage;
  @Mock private HistoricoStatusRelatoRepository historicoRepository;
  @InjectMocks private RelatoService relatoService;

  @Test
  void relatoNuncaAvaliadoNaoTemDataDeAtualizacao() {
    UUID usuarioId = UUID.randomUUID();
    Perfil perfil = Perfil.builder().id(UUID.randomUUID()).build();
    Relato relato =
        Relato.builder()
            .id(42L)
            .perfil(perfil)
            .categoria(Categoria.builder().nome("Iluminação").build())
            .status(StatusRelato.PENDENTE)
            .criadoEm(OffsetDateTime.parse("2026-01-02T12:00:00-03:00"))
            .build();
    when(perfilRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.of(perfil));
    when(relatoRepository.findByPerfilIdAndId(perfil.getId(), relato.getId()))
        .thenReturn(Optional.of(relato));

    var detalhe = relatoService.obterDetalhe(usuarioId, relato.getId());

    assertThat(detalhe.getAtualizadoEm()).isNull();
  }
}
