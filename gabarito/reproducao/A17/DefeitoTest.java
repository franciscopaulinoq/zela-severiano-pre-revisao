package io.github.franciscopaulinoq.zelaseveriano.adapter.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.service.RelatoService;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.ArquivoArmazenado;
import io.github.franciscopaulinoq.zelaseveriano.domain.storage.FileStorage;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  private static final String URL_FOTO = "https://arquivos.example.com/foto.jpg";

  @Autowired private MockMvc mockMvc;
  @Autowired private CidadaosDeTeste cidadaos;
  @Autowired private RelatoService relatoService;
  @MockitoBean private FileStorage fileStorage;

  @Test
  void cidadaoNaoPodeBaixarFotoDeOutroAutor() throws Exception {
    Cidadao autor = cidadaos.cadastrar("Autor do Relato");
    Cidadao outro = cidadaos.cadastrar("Outro Cidadão");
    when(fileStorage.upload(any(), anyString(), anyString())).thenReturn(URL_FOTO);
    when(fileStorage.baixar(URL_FOTO))
        .thenReturn(new ArquivoArmazenado(new byte[] {1, 2, 3}, "image/jpeg"));
    Long relatoId =
        relatoService
            .registrar(
                autor.usuarioId(),
                new RelatoRegistroDTO(1, "Poste apagado", -6.08, -38.38),
                new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},
                "poste.jpg",
                "image/jpeg")
            .getId();

    mockMvc
        .perform(
            get("/api/v1/relatos/{id}/foto", relatoId)
                .header("Authorization", "Bearer " + cidadaos.token(outro)))
        .andExpect(status().isNotFound());

    verify(fileStorage, never()).baixar(anyString());
  }
}
