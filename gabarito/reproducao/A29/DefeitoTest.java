package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.github.franciscopaulinoq.zelaseveriano.application.service.ContaService;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.Usuario;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.enums.Role;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.UsuarioRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.security.PasswordHasher;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CpfsDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private PasswordHasher passwordHasher;
  @Autowired private ContaService contaService;
  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void consultaRetornaPrimeiraPaginaComVinteEventos() throws Exception {
    UUID gestorId = UUID.randomUUID();
    String cpf = CpfsDeTeste.novo();
    usuarioRepository.save(Usuario.builder()
        .id(gestorId)
        .cpf(cpf)
        .senhaHash(passwordHasher.hash(CidadaosDeTeste.SENHA))
        .role(Role.GESTOR)
        .build());
    String token = contaService.autenticar(cpf, CidadaosDeTeste.SENHA).tokenAcesso();
    List<Object[]> eventos = IntStream.range(0, 500)
        .mapToObj(i -> new Object[] {
          gestorId, "POST", "/api/v1/gestao/categorias", OffsetDateTime.now().minusSeconds(i), 201
        })
        .toList();
    jdbcTemplate.batchUpdate(
        "INSERT INTO auditoria_gestao (gestor_id, metodo, caminho, momento, status) VALUES (?, ?, ?, ?, ?)",
        eventos);

    String resposta = mockMvc.perform(get("/api/v1/gestao/auditoria")
            .param("gestorId", gestorId.toString())
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    List<?> conteudo = JsonPath.read(resposta, "$.content");
    assertThat(conteudo).hasSize(20);
    assertThat(JsonPath.<Integer>read(resposta, "$.page.totalElements")).isEqualTo(500);
  }
}
