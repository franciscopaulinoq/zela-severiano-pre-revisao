package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.CpfsDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private CidadaosDeTeste cidadaos;

  @Test
  void cpfCadastradoEInexistenteRecebemOMesmoBloqueio() throws Exception {
    Cidadao cidadao = cidadaos.cadastrar("Beatriz Rocha");
    String cpfInexistente = CpfsDeTeste.novo();

    verificarBloqueio(cidadao.cpf());
    verificarBloqueio(cpfInexistente);
  }

  private void verificarBloqueio(String cpf) throws Exception {
    for (int tentativa = 0; tentativa < 5; tentativa++) {
      login(cpf).andExpect(status().isUnauthorized());
    }
    login(cpf).andExpect(status().isTooManyRequests());
  }

  private org.springframework.test.web.servlet.ResultActions login(String cpf) throws Exception {
    return mockMvc.perform(
        post("/api/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cpf\":\"%s\",\"senha\":\"senha-errada\"}".formatted(cpf)));
  }
}
