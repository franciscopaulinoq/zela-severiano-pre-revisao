package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.CategoriaRegistroDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.exception.CategoriaJaRegistradaException;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.CategoriaRepository;
import io.github.franciscopaulinoq.zelaseveriano.domain.repository.RelatoRepository;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefeitoTest {
  @Mock private CategoriaRepository categoriaRepository;
  @Mock private RelatoRepository relatoRepository;
  @InjectMocks private CategoriaService categoriaService;

  @Test
  void unificacaoDeCaixaNaoDependeDoIdiomaDaJvm() {
    Locale anterior = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      Set<String> nomesGravados = new HashSet<>();
      when(categoriaRepository.existsByNomeNormalizado(anyString()))
          .thenAnswer(invocacao -> nomesGravados.contains(invocacao.getArgument(0)));
      when(categoriaRepository.save(any()))
          .thenAnswer(
              invocacao -> {
                var categoria = invocacao.getArgument(0, io.github.franciscopaulinoq.zelaseveriano.domain.model.Categoria.class);
                nomesGravados.add(categoria.getNomeNormalizado());
                return categoria;
              });

      categoriaService.criar(new CategoriaRegistroDTO("ILUMINACAO", "lamp"));

      assertThatThrownBy(
              () -> categoriaService.criar(new CategoriaRegistroDTO("iluminacao", "lamp")))
          .isInstanceOf(CategoriaJaRegistradaException.class);
    } finally {
      Locale.setDefault(anterior);
    }
  }
}
