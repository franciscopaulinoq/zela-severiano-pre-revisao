# Reprodução do defeito A10 (issue #70, PR #100)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/70-email-mudanca-status-relatos` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A10
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O caso de rollback falha porque o listener síncrono envia o e-mail antes de a transação ser desfeita. O caso de commit passa.

Aplique a correção e execute os dois testes novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

Com `@TransactionalEventListener(phase = AFTER_COMMIT)`, rollback não produz envio e commit produz exatamente um. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
