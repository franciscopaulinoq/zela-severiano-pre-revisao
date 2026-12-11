# Reprodução do defeito A22 (issue #82, PR #112)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/82-resumo-pendencias-categoria`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A22/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha: o resumo carrega 206 entidades para contar três pendências.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A22/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

O teste passa: o banco executa o `COUNT` e somente a categoria é carregada como entidade.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A22/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
