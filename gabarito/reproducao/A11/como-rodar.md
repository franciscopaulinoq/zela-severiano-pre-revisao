# Reprodução do defeito A11 (issue #71, PR #101)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/71-consulta-contato-cidadao` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A11
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/adapter/rest/controller/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque o contrato do contato inclui o CPF do cidadão.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

Com o DTO dedicado, nome e e-mail continuam corretos e o CPF não aparece no JSON. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
