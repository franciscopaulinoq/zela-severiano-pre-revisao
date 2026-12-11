# Reprodução do defeito A29 (issue #89, PR #119)

Execute os comandos na raiz de `zela-severiano-api`, na branch `feat/89-trilha-auditoria-gestao`.

```bash
cp ../zela-severiano-pre-revisao/gabarito/reproducao/A29/DefeitoTest.java \
  src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

./mvnw -Dtest=DefeitoTest test
```

O teste insere 500 eventos do mesmo gestor e falha porque a resposta é uma lista sem `content` e metadados de paginação.

```bash
git apply ../zela-severiano-pre-revisao/gabarito/reproducao/A29/correcao.patch
./mvnw -Dtest=DefeitoTest test
```

Com a correção, a primeira página contém 20 eventos e `page.totalElements` é 500. O patch também adequa os testes existentes ao contrato `Page`; `./mvnw verify` foi executado com sucesso sobre o estado corrigido.

Para restaurar a branch:

```bash
git apply -R ../zela-severiano-pre-revisao/gabarito/reproducao/A29/correcao.patch
rm src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java
git status --short
```
