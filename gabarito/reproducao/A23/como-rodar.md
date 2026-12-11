# Reprodução do defeito A23 (issue #83, PR #113)

Execute os comandos na raiz de `zela-severiano-api`, na branch `refactor/83-composicao-estatisticas-relatos`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A23/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha porque `contarPorStatus` é invocado duas vezes para uma consulta de estatísticas.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A23/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

O teste passa com uma única agregação por status e o mesmo total na resposta.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A23/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
