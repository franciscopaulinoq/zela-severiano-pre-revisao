package io.github.franciscopaulinoq.zelaseveriano.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DefeitoTest {
  @Test
  void removeEspacosTipograficosDasExtremidadesDoNome() {
    Perfil perfil = Perfil.builder().nomeCompleto("Nome anterior").build();

    perfil.atualizarDados("\u2003Maria da Silva\u2003", null);

    assertThat(perfil.getNomeCompleto()).isEqualTo("Maria da Silva");
  }
}
