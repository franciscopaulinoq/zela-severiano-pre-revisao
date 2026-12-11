# Reprodução do defeito A20 (issue #80, PR #110)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/80-notificacoes-webhook` selecionada:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A20
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/infrastructure/integration/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O teste falha porque a API aceita o destino loopback e faz uma requisição ao servidor interno simulado.

Aplique a correção e execute o teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

A correção exige IP público após resolver todos os endereços DNS, no cadastro e antes de cada envio, sem seguir redirecionamentos. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
