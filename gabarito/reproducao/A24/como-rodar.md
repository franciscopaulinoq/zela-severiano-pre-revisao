# Reprodução do defeito A24 (issue #84, PR #114)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/84-avisos-leitura-em-lote`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A24/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha: marcar 25 avisos como lidos executa 25 atualizações de entidades.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A24/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

O teste passa com um único bulk update e a mesma data de leitura nos 25 avisos.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A24/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
