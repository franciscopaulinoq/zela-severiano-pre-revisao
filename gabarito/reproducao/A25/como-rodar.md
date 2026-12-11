# Reprodução do defeito A25 (issue #85, PR #115)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/85-importacao-categorias-lote`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A25/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O primeiro teste falha com 14.520 avanços de iterator para 120 nomes únicos. O segundo confirma o diagnóstico esperado para duplicidades.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A25/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Os dois testes passam: a validação faz 120 avanços e mantém a linha da primeira ocorrência no erro.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A25/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
