# Reprodução do defeito A21 (issue #81, PR #111)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/81-bairro-triagem-relatos`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A21/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha: a listagem de 20 itens executa 42 comandos SQL, acima do limite de 3.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A21/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

O teste passa: os dados e os bairros são obtidos com dois comandos SQL.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A21/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
