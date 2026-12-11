# Reprodução do defeito A05 (issue #65, PR #95)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/65-reabertura-relato-rejeitado` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A05
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

Com cinco relatos pendentes, a reabertura de um sexto é aceita e o teste falha por não receber `LimiteRelatosPendentesException`.

Aplique a correção e execute o mesmo teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

O teste passa e confirma que o relato rejeitado e seu histórico não foram alterados. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
