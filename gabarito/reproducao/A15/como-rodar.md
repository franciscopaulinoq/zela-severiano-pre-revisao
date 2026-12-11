# Reprodução do defeito A15 (issue #75, PR #105)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/75-recuperacao-senha-codigo` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A15
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque a coluna `codigo` contém diretamente os seis dígitos enviados ao e-mail.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A coluna passa a conter somente o SHA-256 de `recuperacao-senha:<codigo>`, e a confirmação usa a mesma derivação. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
