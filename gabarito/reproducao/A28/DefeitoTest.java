package io.github.franciscopaulinoq.zelaseveriano.infrastructure.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.franciscopaulinoq.zelaseveriano.application.dto.RelatoRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.service.RelatoService;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.ComentarioRelato;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.RelatoFoto;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.ComentarioRelatoRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoFotoRepository;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste;
import io.github.franciscopaulinoq.zelaseveriano.support.CidadaosDeTeste.Cidadao;
import io.github.franciscopaulinoq.zelaseveriano.support.IntegrationTest;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
@Import(CidadaosDeTeste.class)
class DefeitoTest {
  @Autowired private CidadaosDeTeste cidadaos;
  @Autowired private RelatoService relatoService;
  @Autowired private RelatoFotoRepository fotoRepository;
  @Autowired private ComentarioRelatoRepository comentarioRepository;
  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void consultaDetalheNaoMultiplicaColecoes() throws Exception {
    Cidadao autor = cidadaos.cadastrar("Autor do detalhe");
    Long relatoId = relatoService.registrar(
        autor.usuarioId(),
        new RelatoRegistroDTO(1, "Detalhe ampliado", -6.08, -38.38),
        null,
        null,
        null).getId();
    OffsetDateTime agora = OffsetDateTime.now();
    for (int i = 0; i < 10; i++) {
      fotoRepository.save(RelatoFoto.builder()
          .relatoId(relatoId)
          .autorId(autor.usuarioId())
          .urlFoto("https://fotos.test/" + i + ".jpg")
          .criadoEm(agora.plusSeconds(i))
          .build());
      comentarioRepository.save(ComentarioRelato.builder()
          .relatoId(relatoId)
          .autorId(autor.usuarioId())
          .texto("Comentário " + i)
          .criadoEm(agora.plusSeconds(i))
          .build());
    }

    Query anotacao = JpaRelatoDetalheRepository.class
        .getMethod("buscarDetalheCompleto", Long.class)
        .getAnnotation(Query.class);
    String sql = anotacao.value().replace(":relatoId", relatoId.toString());
    String plano = jdbcTemplate.queryForObject("EXPLAIN (ANALYZE, FORMAT JSON) " + sql, String.class);
    Integer linhas = JsonPath.read(plano, "$[0].Plan['Actual Rows']");

    assertThat(linhas).isLessThanOrEqualTo(20);
  }
}
