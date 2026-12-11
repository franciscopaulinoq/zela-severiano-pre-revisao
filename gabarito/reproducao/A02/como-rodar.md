# Reprodução do defeito A02 (issue #62, PR #92)

Na raiz do repositório `zela-severiano-api`, com a branch `fix/62-unicidade-nome-categorias` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A02
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

Com a JVM em turco, a segunda criação não é recusada e o teste falha.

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
