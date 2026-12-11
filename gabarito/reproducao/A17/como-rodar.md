# Reprodução do defeito A17 (issue #77, PR #107)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/77-download-foto-relato` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A17
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque um cidadão consegue baixar a foto do relato de outro autor.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção busca o relato com escopo no perfil autenticado antes de acessar o armazenamento. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
