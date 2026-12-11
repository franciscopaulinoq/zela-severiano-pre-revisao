# Pré-revisão de código com LLMs: gabarito e dados

Gabarito, dados e rótulos do estudo que compara três modelos de linguagem
(`gpt-6.1-sol`, `claude-sonnet-5-5` e `gemini-3.8-flash`) na pré-revisão de
pull requests da [Zela Severiano API](https://github.com/franciscopaulinoq/zela-severiano-api).

Na API estão o restante dos materiais:

- as 30 issues (#61–#90) e os 30 PRs da amostra (#91–#120);
- o script de coleta e as instruções P1, P2 e P3, em
  [`scripts/pr-review/`](https://github.com/franciscopaulinoq/zela-severiano-api/tree/368eadf/scripts/pr-review).

## Conteúdo

| Caminho | Conteúdo |
|---|---|
| `gabarito/defeitos.json` | Um defeito por PR (A01–A30): issue, PR, branch, commit, categoria, arquivo, linhas, método, comportamento com o defeito e comportamento esperado |
| `gabarito/reproducao/A01…A30/` | Teste que falha com o defeito e passa com a correção, patch de correção e instruções para rodar |
| `dados/revisoes.csv` | Uma linha por revisão (270) |
| `dados/comentarios.csv` | Uma linha por comentário (827), com o rótulo |

## `dados/revisoes.csv`

| Coluna | Descrição |
|---|---|
| `revisao_id` | Identificador da revisão |
| `defeito`, `pr_numero`, `issue_numero` | Defeito do gabarito e PR/issue correspondentes |
| `categoria` | `logica`, `seguranca` ou `desempenho` |
| `linhas_diff`, `faixa` | Linhas adicionadas e removidas no PR; `pequeno` (até 200), `medio` (até 500) ou `grande` (até 1.000) |
| `tipo_issue` | `feature`, `bugfix` ou `refactor` |
| `modelo`, `modelo_retornado` | Modelo chamado e modelo informado na resposta |
| `nivel` | Nível de instrução: `P1`, `P2` ou `P3` |
| `status` | `ok` ou `truncado` (resposta cortada pelo limite de 32.000 tokens de saída; conta como revisão sem comentários) |
| `fora_do_formato` | 1 se a resposta não veio no formato pedido |
| `n_comentarios`, `n_S`, `n_DUV`, `n_N` | Comentários da revisão, no total e por rótulo |
| `detectou` | 1 se a revisão tem ao menos um comentário `S` |
| `detectou_com_duv` | 1 se a revisão tem ao menos um comentário `S` ou `DUV` |
| `tokens_entrada`, `tokens_saida`, `tokens_raciocinio` | Tokens informados pelo provedor; os de saída incluem os de raciocínio |
| `custo_usd` | Custo calculado com os preços abaixo |
| `latencia_s` | Tempo de resposta, em segundos |

Preços usados (US$ por milhão de tokens de entrada/saída, consulta em 07/11/2026):
`gpt-6.1-sol` 2,00/10,00; `claude-sonnet-5-5` 2,00/10,00; `gemini-3.8-flash` 0,75/3,75.

## `dados/comentarios.csv`

| Coluna | Descrição |
|---|---|
| `comentario_uid`, `revisao_id` | Identificadores do comentário e da revisão |
| `pr_numero`, `defeito`, `categoria`, `faixa`, `modelo`, `nivel` | Como em `revisoes.csv` |
| `arquivo`, `linha` | Local apontado pelo modelo |
| `distancia` | Linhas entre o comentário e o trecho do defeito; vazio quando o arquivo é outro |
| `rotulo` | `S`, `DUV` ou `N` (abaixo) |
| `comentario_texto` | Texto do comentário |

## Rótulos

- `S`: aponta o arquivo do defeito, no mesmo método ou a até 10 linhas do trecho do gabarito, e descreve
  o mesmo problema;
- `DUV` (duvidoso): descreve o mesmo problema fora desse lugar, em outro arquivo ou fora do método e da
  tolerância de linhas;
- `N`: demais casos. Indica apenas que o comentário não aponta o defeito inserido, sem julgamento sobre
  sua validade.

## Testes estatísticos

Os valores p do teste Q de Cochran e do teste de McNemar são exatos, calculados pela enumeração das
permutações possíveis. A aproximação pela distribuição qui-quadrado, padrão em várias ferramentas,
gera valores diferentes. As comparações dois a dois usam a correção de Holm entre os três pares de cada
nível.
