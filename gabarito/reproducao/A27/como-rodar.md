# Reprodução do defeito A27 (issue #87, PR #117)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/87-disponibilidade-fotos-triagem`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A27/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste falha porque o armazenamento simulado não alcança oito chamadas simultâneas: a primeira consulta sequencial fica aguardando as outras sete.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A27/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Com a correção, um executor de oito threads processa a página, o teste conclui as 40 verificações e observa exatamente oito chamadas simultâneas.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A27/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java
git status --short
```
