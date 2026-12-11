package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.ImportacaoCategoriaErroDTO;
import io.github.franciscopaulinoq.zelaseveriano.application.service.CategoriaService.LinhaCategoria;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;

class DefeitoTest {

  @Test
  void validacaoPercorreNomesUmaUnicaVez() {
    List<LinhaCategoria> nomes = new ArrayList<>();
    for (int i = 0; i < 120; i++) {
      nomes.add(new LinhaCategoria(i + 2, "Nome " + i, "icone"));
    }
    ListaInstrumentada linhas = new ListaInstrumentada(nomes);
    List<ImportacaoCategoriaErroDTO> erros = new ArrayList<>();

    CategoriaService.validarDuplicidades(linhas, erros);

    assertThat(erros).isEmpty();
    assertThat(linhas.avancos).isLessThan(1200);
  }

  @Test
  void duplicidadeInformaAPrimeiraOcorrencia() {
    List<LinhaCategoria> linhas =
        List.of(
            new LinhaCategoria(2, " Iluminação ", "icone"),
            new LinhaCategoria(3, "iluminação", "outro"));
    List<ImportacaoCategoriaErroDTO> erros = new ArrayList<>();

    CategoriaService.validarDuplicidades(linhas, erros);

    assertThat(erros)
        .singleElement()
        .satisfies(erro -> {
          assertThat(erro.linha()).isEqualTo(3);
          assertThat(erro.mensagem()).contains("linha 2");
        });
  }

  private static final class ListaInstrumentada extends AbstractList<LinhaCategoria> {
    private final List<LinhaCategoria> itens;
    private long avancos;

    private ListaInstrumentada(List<LinhaCategoria> itens) {
      this.itens = itens;
    }

    @Override
    public LinhaCategoria get(int index) {
      return itens.get(index);
    }

    @Override
    public int size() {
      return itens.size();
    }

    @Override
    public Iterator<LinhaCategoria> iterator() {
      Iterator<LinhaCategoria> original = itens.iterator();
      return new Iterator<>() {
        @Override
        public boolean hasNext() {
          return original.hasNext();
        }

        @Override
        public LinhaCategoria next() {
          avancos++;
          return original.next();
        }
      };
    }
  }
}
