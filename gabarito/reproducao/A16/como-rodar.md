# Reprodução do defeito A16 (issue #76, PR #106)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/76-limite-tentativas-login` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A16
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque a sexta tentativa do CPF inexistente recebe 401, enquanto a do CPF cadastrado recebe 429.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção aplica a janela a todo CPF sintaticamente válido, sem consultar a existência da conta. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
