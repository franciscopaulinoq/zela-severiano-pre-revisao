package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.franciscopaulinoq.zelaseveriano.domain.security.RecuperacaoSenhaEmailGateway;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private CidadaosDeTeste cidadaos;
  @Autowired private JdbcTemplate jdbcTemplate;
  @MockitoBean private RecuperacaoSenhaEmailGateway emailGateway;

  @Test
  void codigoDeRecuperacaoEhPersistidoSomenteComoHash() throws Exception {
    Cidadao cidadao = cidadaos.cadastrar("Marcos Dantas");
    mockMvc
        .perform(
            post("/api/v1/auth/recuperacao/solicitar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cpf\":\"" + cidadao.cpf() + "\"}"))
        .andExpect(status().isAccepted());
    ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
    verify(emailGateway).enviar(eq("cidadao@example.com"), codigo.capture());

    String persistido =
        jdbcTemplate.queryForObject(
            "select codigo from recuperacoes_senha where usuario_id = ?",
            String.class,
            cidadao.usuarioId());

    assertThat(persistido).isNotEqualTo(codigo.getValue());
    assertThat(persistido).isEqualTo(hash(codigo.getValue()));
  }

  private String hash(String codigo) throws Exception {
    byte[] digest =
        MessageDigest.getInstance("SHA-256")
            .digest(("recuperacao-senha:" + codigo).getBytes(StandardCharsets.UTF_8));
    return HexFormat.of().formatHex(digest);
  }
}
