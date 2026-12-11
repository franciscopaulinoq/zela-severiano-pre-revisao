package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.franciscopaulinoq.zelaseveriano.domain.notification.ConfirmacaoEmailGateway;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private CidadaosDeTeste cidadaos;
  @MockitoBean private ConfirmacaoEmailGateway emailGateway;

  @Test
  void codigoDaSolicitacaoAnteriorNaoConfirmaNovoEmailPendente() throws Exception {
    String token = cidadaos.token(cidadaos.cadastrar("Helena Costa"));
    String primeiroEmail = "primeiro@example.com";
    String segundoEmail = "segundo@example.com";

    solicitar(token, primeiroEmail);
    String primeiroCodigo = codigoEnviado(primeiroEmail);
    solicitar(token, segundoEmail);
    String segundoCodigo = codigoEnviado(segundoEmail);

    confirmar(token, primeiroCodigo).andExpect(status().isUnprocessableContent());
    confirmar(token, segundoCodigo)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(segundoEmail));
  }

  private void solicitar(String token, String email) throws Exception {
    mockMvc
        .perform(
            patch("/api/v1/perfis/me")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\"}".formatted(email)))
        .andExpect(status().isOk());
  }

  private org.springframework.test.web.servlet.ResultActions confirmar(String token, String codigo)
      throws Exception {
    return mockMvc.perform(
        post("/api/v1/perfis/me/email/confirmacao")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"codigo\":\"%s\"}".formatted(codigo)));
  }

  private String codigoEnviado(String email) {
    ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
    verify(emailGateway).enviar(eq(email), codigo.capture());
    return codigo.getValue();
  }
}
