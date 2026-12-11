package io.github.franciscopaulinoq.zelaseveriano.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.franciscopaulinoq.zelaseveriano.application.dto.ConsultaCepDTO;
import io.github.franciscopaulinoq.zelaseveriano.domain.integration.CepGateway;
import io.github.franciscopaulinoq.zelaseveriano.domain.model.EnderecoCep;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DefeitoTest {
  @Mock private CepGateway cepGateway;
  @InjectMocks private ConsultaCepService service;

  @Test
  void cacheLimitaEntradasEPreservaConsultaRepetida() {
    when(cepGateway.consultar(anyString()))
        .thenAnswer(
            invocation ->
                Optional.of(new EnderecoCep("Rua " + invocation.getArgument(0), "Centro", "Cidade", "RN")));

    for (int i = 0; i < 250; i++) {
      service.consultar(new ConsultaCepDTO("%08d".formatted(i)));
    }

    Map<?, ?> cache = (Map<?, ?>) ReflectionTestUtils.getField(service, "cache");
    assertThat(cache).hasSizeLessThanOrEqualTo(200);

    service.consultar(new ConsultaCepDTO("00000249"));
    verify(cepGateway, times(250)).consultar(anyString());
  }
}
