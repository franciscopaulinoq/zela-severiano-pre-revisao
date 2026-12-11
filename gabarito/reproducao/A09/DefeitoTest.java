package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.AgendarVistoriaDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.VistoriaDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.exception.ConflitoVistoriaException;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.VistoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.security.TokenService;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private VistoriaService vistoriaService;
  @Autowired private TokenService tokenService;
  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private CidadaosDeTeste cidadaos;
  @MockitoSpyBean private VistoriaRepository vistoriaRepository;

  @Test
  void duasSolicitacoesSimultaneasNaoPodemGerarAgendasSobrepostas() throws Exception {
    Cidadao cidadao = cidadaos.cadastrar("Autor da Concorrência");
    Long relatoId =
        relatoService
            .registrar(
                cidadao.usuarioId(),
                new RelatoRegistroDTO(1, "Relato concorrente", -6.08, -38.38),
                null,
                null,
                null)
            .getId();
    String token = cidadaos.tokenDeNovoGestor();
    UUID gestorId = tokenService.validarToken(token).orElseThrow().usuarioId();
    AgendarVistoriaDTO dados =
        new AgendarVistoriaDTO(
            OffsetDateTime.parse("2026-06-10T10:00:00-03:00"),
            OffsetDateTime.parse("2026-06-10T11:00:00-03:00"));
    CyclicBarrier barreira = new CyclicBarrier(2);
    doAnswer(
            invocacao -> {
              Object resposta = invocacao.callRealMethod();
              try {
                barreira.await(2, TimeUnit.SECONDS);
              } catch (TimeoutException | BrokenBarrierException ex) {
                return resposta;
              }
              return resposta;
            })
        .when(vistoriaRepository)
        .existeConflito(any(), any(), any());
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      List<Future<VistoriaDTO>> resultados =
          executor.invokeAll(
              List.of(
                  () -> vistoriaService.agendar(gestorId, relatoId, dados),
                  () -> vistoriaService.agendar(gestorId, relatoId, dados)));
      int sucessos = 0;
      int conflitos = 0;
      for (Future<VistoriaDTO> resultado : resultados) {
        try {
          resultado.get(10, TimeUnit.SECONDS);
          sucessos++;
        } catch (ExecutionException ex) {
          assertThat(ex.getCause()).isInstanceOf(ConflitoVistoriaException.class);
          conflitos++;
        }
      }

      assertThat(sucessos).isEqualTo(1);
      assertThat(conflitos).isEqualTo(1);
      assertThat(
              jdbcTemplate.queryForObject(
                  "SELECT COUNT(*) FROM vistorias WHERE gestor_id = ?", Integer.class, gestorId))
          .isEqualTo(1);
    } finally {
      executor.shutdownNow();
    }
  }
}
