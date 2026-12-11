package io.github.franciscopaulinoq.zelaseveriano.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DefeitoTest {
  private static final RetanguloGeografico RETANGULO =
      new RetanguloGeografico(-10, -5, -20, -15);

  @ParameterizedTest
  @CsvSource({"-10, -20", "-10, -15", "-5, -20", "-5, -15"})
  void todosOsCantosPertencemAoRetangulo(double latitude, double longitude) {
    assertThat(RETANGULO.contem(latitude, longitude)).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"-5, -17.5", "-7.5, -15"})
  void extremidadesSuperioresSaoInclusivas(double latitude, double longitude) {
    assertThat(RETANGULO.contem(latitude, longitude)).isTrue();
  }
}
