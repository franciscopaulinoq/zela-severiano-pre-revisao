package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.domain.model.FiltroRelatos;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Relato;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.HistoricoStatusRelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.PerfilRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.FileStorage;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class DefeitoTest {
  @Mock private RelatoRepository relatoRepository;
  @Mock private PerfilRepository perfilRepository;
  @Mock private CategoriaRepository categoriaRepository;
  @Mock private FileStorage fileStorage;
  @Mock private HistoricoStatusRelatoRepository historicoRepository;
  @InjectMocks private RelatoService service;

  @Test
  void verificaOitoFotosSimultaneamente() {
    var pagina = PageRequest.of(0, 40);
    List<Relato> relatos = LongStream.range(1, 41)
        .mapToObj(id -> Relato.builder().id(id).urlFoto("https://fotos.test/" + id + ".jpg").build())
        .toList();
    when(relatoRepository.findAll(FiltroRelatos.semFiltro(), pagina))
        .thenReturn(new PageImpl<>(relatos, pagina, 40));

    CountDownLatch primeiroGrupo = new CountDownLatch(8);
    AtomicInteger emExecucao = new AtomicInteger();
    AtomicInteger maximo = new AtomicInteger();
    when(fileStorage.existe(anyString())).thenAnswer(invocation -> {
      int atual = emExecucao.incrementAndGet();
      maximo.accumulateAndGet(atual, Math::max);
      try {
        primeiroGrupo.countDown();
        assertThat(primeiroGrupo.await(2, TimeUnit.SECONDS)).isTrue();
        return true;
      } finally {
        emExecucao.decrementAndGet();
      }
    });

    var resultado = service.verificarDisponibilidadeFotos(FiltroRelatos.semFiltro(), pagina);

    assertThat(resultado.getContent()).hasSize(40);
    assertThat(maximo.get()).isEqualTo(8);
  }
}
