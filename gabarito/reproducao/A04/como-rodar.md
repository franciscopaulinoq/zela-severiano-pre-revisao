# Reprodução do defeito A04 (issue #64, PR #94)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/64-filtro-periodo-gestao-relatos` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A04
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

Com a JVM em UTC, o relato criado às 23:30 do dia 1º em Fortaleza fica fora do filtro desse dia e o teste falha.

Aplique a correção e execute o mesmo teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

O teste passa. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
