package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.exception.LimiteRelatosPendentesException;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.StatusRelato;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private RelatoService relatoService;
  @Autowired private CidadaosDeTeste cidadaos;

  @Test
  void reaberturaTambemRespeitaOLimiteDePendencias() {
    Cidadao cidadao = cidadaos.cadastrar("Cidadão com Pendências");
    Long rejeitado = registrar(cidadao);
    relatoService.atualizarStatus(rejeitado, StatusRelato.REJEITADO, "Dados insuficientes");
    for (int indice = 0; indice < 5; indice++) {
      registrar(cidadao);
    }

    assertThatThrownBy(() -> relatoService.reabrir(cidadao.usuarioId(), rejeitado))
        .isInstanceOf(LimiteRelatosPendentesException.class);
    assertThat(relatoService.obterDetalhe(cidadao.usuarioId(), rejeitado).getStatus())
        .isEqualTo(StatusRelato.REJEITADO);
    assertThat(relatoService.obterHistorico(cidadao.usuarioId(), rejeitado)).hasSize(1);
  }

  private Long registrar(Cidadao cidadao) {
    return relatoService
        .registrar(
            cidadao.usuarioId(),
            new RelatoRegistroDTO(1, "Relato de teste", -6.08, -38.38),
            null,
            null,
            null)
        .getId();
  }
}
