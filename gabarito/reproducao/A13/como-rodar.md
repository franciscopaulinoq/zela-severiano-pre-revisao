# Reprodução do defeito A13 (issue #73, PR #103)

Na raiz do repositório `zela-severiano-api`, com a branch `refactor/73-validacao-tokens-acesso` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A13
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/security/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque um token corretamente assinado, mas emitido por `outro-emissor`, é aceito.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

Com a restrição de emissor no verificador, o token divergente é recusado. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
