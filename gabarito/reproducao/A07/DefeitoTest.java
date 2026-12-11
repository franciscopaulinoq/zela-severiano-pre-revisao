package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Categoria;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Perfil;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.HistoricoStatusRelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.PerfilRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.FileStorage;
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
  void falhaDaCompensacaoNaoSubstituiAExcecaoDoRegistro() {
    UUID usuarioId = UUID.randomUUID();
    Perfil perfil = Perfil.builder().id(UUID.randomUUID()).build();
    Categoria categoria = Categoria.builder().id(1).nome("Iluminação").build();
    String urlFoto = "https://arquivos.example.com/foto.jpg";
    RuntimeException falhaOriginal = new IllegalStateException("Persistência indisponível");
    RuntimeException falhaExclusao = new IllegalStateException("Storage indisponível");
    when(perfilRepository.findByUsuarioId(usuarioId)).thenReturn(Optional.of(perfil));
    when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));
    when(fileStorage.upload(any(), endsWith(".jpg"), eq("image/jpeg"))).thenReturn(urlFoto);
    when(relatoRepository.save(any())).thenThrow(falhaOriginal);
    doThrow(falhaExclusao).when(fileStorage).excluir(urlFoto);

    assertThatThrownBy(
            () ->
                relatoService.registrar(
                    usuarioId,
                    new RelatoRegistroDTO(1, "Poste apagado", -6.08, -38.38),
                    new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0},
                    "foto.jpg",
                    "image/jpeg"))
        .isSameAs(falhaOriginal);
    verify(fileStorage).excluir(urlFoto);
  }
}
