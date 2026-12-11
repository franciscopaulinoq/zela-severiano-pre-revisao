package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private CidadaosDeTeste cidadaos;

  @Test
  void contatoNaoExpoeCpfDoCidadao() throws Exception {
    Cidadao cidadao = cidadaos.cadastrar("Helena Costa");
    String tokenGestor = cidadaos.tokenDeNovoGestor();

    mockMvc
        .perform(
            get("/api/v1/gestao/perfis/{id}/contato", cidadao.perfilId())
                .header("Authorization", "Bearer " + tokenGestor))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nomeCompleto").value("Helena Costa"))
        .andExpect(jsonPath("$.email").value("cidadao@example.com"))
        .andExpect(jsonPath("$.cpf").doesNotExist());
  }
}
