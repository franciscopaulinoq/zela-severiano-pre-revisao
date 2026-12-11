# Reprodução do defeito A30 (issue #90, PR #120)

Execute os comandos na raiz de `zela-severiano-api`, na branch `fix/90-normalizacao-urls-fotos`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A30/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste processa 500 URLs e falha porque a sessão Hibernate termina com 503 entidades gerenciadas, acima do lote de 50.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A30/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Com a correção, `flush` e `clear` são executados a cada lote, a contagem fica dentro do limite e todas as 500 URLs continuam corrigidas.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A30/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
