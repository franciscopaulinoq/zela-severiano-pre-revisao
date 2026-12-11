package io.github.franciscopaulinoq.zelaseveriano.infrastructure.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.service.RelatoService;
import io.github.franciscopaulinoq.zelaseveriano.application.service.WebhookService;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.infrastructure.persistence.repository.JpaEntregaWebhookRepository;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private WebhookService webhookService;
  @Autowired private WebhookDispatcher dispatcher;
  @Autowired private RelatoService relatoService;
  @Autowired private CidadaosDeTeste cidadaos;
  @Autowired private JpaEntregaWebhookRepository entregaRepository;

  @Test
  void destinoLoopbackEhRejeitadoSemRequisicaoAoServidorInterno() throws Exception {
    AtomicInteger requisicoes = new AtomicInteger();
    HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    servidor.createContext(
        "/eventos",
        exchange -> {
          requisicoes.incrementAndGet();
          exchange.sendResponseHeaders(204, -1);
          exchange.close();
        });
    servidor.start();
    try {
      webhookService.listar().forEach(destino -> webhookService.inativar(destino.id()));
      entregaRepository.deleteAll();
      Cidadao cidadao = cidadaos.cadastrar("Autor do Relato");
      Long relatoId =
          relatoService
              .registrar(
                  cidadao.usuarioId(),
                  new RelatoRegistroDTO(1, "Poste apagado", -6.08, -38.38),
                  null,
                  null,
                  null)
              .getId();
      String url = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/eventos";
      try {
        webhookService.cadastrar(url);
      } catch (IllegalArgumentException esperada) {
        assertThat(requisicoes.get()).isZero();
        return;
      }

      relatoService.atualizarStatus(relatoId, StatusRelato.EM_ANALISE, null);
      dispatcher.processar();

      assertThat(requisicoes.get()).isZero();
    } finally {
      servidor.stop(0);
    }
  }
}
