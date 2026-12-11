# Reprodução do defeito A03 (issue #63, PR #93)

Na raiz do repositório `zela-severiano-api`, com a branch `fix/63-normalizacao-atualizacao-perfil` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A03
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/domain/model/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque os espaços tipográficos U+2003 permanecem no nome.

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
