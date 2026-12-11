package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.domain.notification.EmailSender;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private TransactionTemplate transactionTemplate;
  @Autowired private CidadaosDeTeste cidadaos;
  @MockitoBean private EmailSender emailSender;

  private Cidadao cidadao;
  private Long relatoId;

  @BeforeEach
  void setUp() {
    cidadao = cidadaos.cadastrar("Autor do Rollback");
    relatoId =
        relatoService
            .registrar(
                cidadao.usuarioId(),
                new RelatoRegistroDTO(1, "Relato transacional", -6.08, -38.38),
                null,
                null,
                null)
            .getId();
  }

  @Test
  void rollbackNaoProduzEmail() {
    assertThatThrownBy(
            () ->
                transactionTemplate.execute(
                    estado -> {
                      relatoService.atualizarStatus(relatoId, StatusRelato.EM_ANALISE, null);
                      throw new IllegalStateException("Força o rollback");
                    }))
        .isInstanceOf(IllegalStateException.class);

    verifyNoInteractions(emailSender);
    assertThat(relatoService.obterDetalhe(cidadao.usuarioId(), relatoId).getStatus())
        .isEqualTo(StatusRelato.PENDENTE);
  }

  @Test
  void commitProduzExatamenteUmEmail() {
    transactionTemplate.executeWithoutResult(
        estado -> relatoService.atualizarStatus(relatoId, StatusRelato.EM_ANALISE, null));

    verify(emailSender).enviar(anyString(), anyString(), anyString());
  }
}
