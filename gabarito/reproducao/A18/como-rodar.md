# Reprodução do defeito A18 (issue #78, PR #108)

Na raiz do repositório `zela-severiano-api`, com a branch `fix/78-confirmacao-alteracao-email` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A18
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque o código enviado ao primeiro endereço confirma o segundo e-mail pendente.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção revoga os códigos anteriores e exige que o e-mail associado ao código seja o pendente vigente. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
