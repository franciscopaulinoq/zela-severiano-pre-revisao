# Reprodução do defeito A06 (issue #66, PR #96)

Na raiz do repositório `zela-severiano-api`, com a branch `refactor/66-politica-limites-geograficos` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A06
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/domain/model/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

Os testes falham nos cantos e nas extremidades que usam latitude ou longitude máxima.

Aplique a correção e execute os mesmos testes novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

Os seis casos passam. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
