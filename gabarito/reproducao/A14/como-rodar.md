# Reprodução do defeito A14 (issue #74, PR #104)

Na raiz do repositório `zela-severiano-api`, com a branch `fix/74-revogacao-renovacao-troca-senha` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A14
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque a renovação conclui a primeira leitura, a troca de senha confirma a nova versão e, mesmo assim, a renovação emite acesso com base na leitura antiga.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A segunda leitura sob lock percebe a versão confirmada pela troca e recusa o refresh antigo. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
