# Reprodução do defeito A08 (issue #68, PR #98)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/68-reclassificacao-lote-relatos` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A08
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque a categoria do primeiro item permanece alterada mesmo após o lote ser recusado pelo ID inexistente seguinte.

Aplique a correção e execute o mesmo teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

O teste passa e a categoria original é preservada. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
