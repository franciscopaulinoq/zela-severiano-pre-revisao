package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.SessaoDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.exception.TokenInvalidoException;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Usuario;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.UsuarioRepository;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private ContaService contaService;
  @Autowired private CidadaosDeTeste cidadaos;
  @MockitoSpyBean private UsuarioRepository usuarioRepository;

  @Test
  void renovacaoNaoEmiteAcessoQuandoTrocaDeSenhaConfirmaEntreLeituras() throws Exception {
    Cidadao cidadao = cidadaos.cadastrar("Concorrência de Sessão");
    SessaoDTO sessao = contaService.autenticar(cidadao.cpf(), CidadaosDeTeste.SENHA);
    CountDownLatch primeiraLeitura = new CountDownLatch(1);
    CountDownLatch trocaConfirmada = new CountDownLatch(1);

    doAnswer(
            invocation -> {
              @SuppressWarnings("unchecked")
              Optional<Usuario> usuario = (Optional<Usuario>) invocation.callRealMethod();
              primeiraLeitura.countDown();
              if (!trocaConfirmada.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Troca de senha não foi confirmada");
              }
              return usuario;
            })
        .when(usuarioRepository)
        .findById(cidadao.usuarioId());

    try (var executor = Executors.newSingleThreadExecutor()) {
      Future<String> renovacao =
          executor.submit(() -> contaService.renovarSessao(sessao.tokenRenovacao()));
      assertThat(primeiraLeitura.await(10, TimeUnit.SECONDS)).isTrue();

      contaService.trocarSenha(cidadao.usuarioId(), CidadaosDeTeste.SENHA, "nova-senha-123");
      trocaConfirmada.countDown();

      assertThatThrownBy(() -> renovacao.get(10, TimeUnit.SECONDS))
          .hasCauseInstanceOf(TokenInvalidoException.class);
    } finally {
      trocaConfirmada.countDown();
    }
  }
}
