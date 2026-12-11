package io.github.franciscopaulinoq.zelaseveriano.infrastructure.exportacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class DefeitoTest {
  @Test
  void neutralizaTodosOsPrefixosInterpretadosComoFormula() {
    for (String valor : List.of("=2+2", "+2", "-2", "@SOMA(A1:A2)")) {
      assertThat(CsvEscritorPadrao.escapar(valor))
          .startsWith("'")
          .isEqualTo("'" + valor);
    }
  }
}
