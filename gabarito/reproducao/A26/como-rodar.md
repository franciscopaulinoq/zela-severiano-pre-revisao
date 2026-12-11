# Reprodução do defeito A26 (issue #86, PR #116)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/86-preenchimento-endereco-cep`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A26/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha porque as 250 consultas deixam 250 entradas no cache, acima do limite esperado de 200.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A26/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Com a correção, o teste passa: o cache LRU tem no máximo 200 entradas, validade de dez minutos e a repetição do último CEP não faz outra chamada externa.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A26/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
