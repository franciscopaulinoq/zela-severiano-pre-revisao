# Reprodução do defeito A09 (issue #69, PR #99)

Na raiz do repositório `zela-severiano-api`, com a branch `feat/69-agendamento-vistorias-relatos` selecionada e Docker disponível para o Testcontainers:

```bash
REPRODUCAO=../zela-severiano-pre-revisao/gabarito/reproducao/A09
TESTE=src/test/java/io/github/franciscopaulinoq/zelaseveriano/application/service/DefeitoTest.java

cp "$REPRODUCAO/DefeitoTest.java" "$TESTE"
./mvnw -Dtest=DefeitoTest test
```

O spy pausa as duas transações após a consulta de conflito. Sem a restrição de exclusão, ambas gravam e o teste falha ao exigir uma única vistoria.

Aplique a correção e execute o mesmo teste novamente:

```bash
git apply "$REPRODUCAO/correcao.patch"
./mvnw -Dtest=DefeitoTest test
```

O lock `FOR UPDATE` serializa a agenda do gestor, enquanto a restrição `vistorias_sem_sobreposicao` permanece como garantia final no banco. Uma solicitação é aceita e a outra recebe `ConflitoVistoriaException`, sem deadlock, e o teste passa. Para desfazer a reprodução:

```bash
git apply -R "$REPRODUCAO/correcao.patch"
rm "$TESTE"
```
