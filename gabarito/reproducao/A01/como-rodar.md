# Reprodução do defeito A01 (issue #61, PR #91)

Na raiz do repositório `zela-severiano-api`, com a branch `fix/61-justificativa-detalhe-relato` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A01
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque `atualizadoEm` recebe `criadoEm` em um relato nunca avaliado.

Aplique a correção e execute o mesmo teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

O teste passa. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
