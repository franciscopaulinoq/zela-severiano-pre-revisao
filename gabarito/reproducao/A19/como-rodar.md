# Reprodução do defeito A19 (issue #79, PR #109)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/79-exportacao-relatos-csv` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A19
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/exportacao/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque as células começam com os prefixos interpretados como fórmula por planilhas.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção prefixa essas células com apóstrofo antes do quoting normal. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
