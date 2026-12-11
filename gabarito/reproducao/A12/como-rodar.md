# Reprodução do defeito A12 (issue #72, PR #102)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/72-auditoria-tentativas-login` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A12
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/security/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque o evento de debug contém a senha informada na tentativa.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção deixa de extrair a senha do corpo e registra somente CPF mascarado, momento, resultado e motivo. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
