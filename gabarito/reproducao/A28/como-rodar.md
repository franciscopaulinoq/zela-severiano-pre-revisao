# Reprodução do defeito A28 (issue #88, PR #118)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/88-galeria-comentarios-gestao`.

```bash
mkdir -p src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/persistence/repository
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A28/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/persistence/repository/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste cria dez fotos e dez comentários e falha porque o `EXPLAIN ANALYZE` da consulta do repositório reporta 100 linhas, em vez do máximo de 20.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A28/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Com a correção, a consulta raiz não cruza as coleções e reporta uma linha. As coleções continuam sendo carregadas separadamente pelo mapeamento JPA.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A28/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/persistence/repository/DefeitoTest.java
rmdir src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/persistence/repository
rmdir src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/persistence
git status --short
```
