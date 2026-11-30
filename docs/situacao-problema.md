# Situação-Problema: Auditoria de Janelas de Indisponibilidade

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Aplicar o algoritmo **Quicksort** para resolver um problema de alto volume estilo maratona de programação, lidando com entradas desordenadas, critérios compostos de ordenação e cenários adversos que degradariam implementações ingênuas.

---

<br><br>

## 1. Contextualização do problema

Um centro de monitoramento de infraestrutura em nuvem recebe alertas automáticos enviados por dezenas de sensores independentes distribuídos pela rede. Sempre que um sensor detecta uma falha de comunicação, ele envia um registro contendo o intervalo de tempo $[L_i, R_i]$ (em milissegundos) durante o qual o serviço permaneceu indisponível.

Por causa de atrasos na rede, os registros chegam **fora de ordem**. Além disso, como vários sensores monitoram os mesmos servidores, os intervalos reportados frequentemente **se sobrepõem**, **são adjacentes** (um termina exatamente no instante em que outro começa) ou ficam **totalmente contidos** dentro de outros registros.

Para calcular corretamente o acordo de nível de serviço (**SLA - Service Level Agreement**) no fechamento do mês, a equipe de engenharia não pode simplesmente somar as durações individuais — isso contabilizaria o mesmo segundo de queda várias vezes.

### Tarefa

Dados $N$ intervalos de indisponibilidade $[L_i, R_i]$, você deve **consolidar** todos os intervalos que se sobrepõem ou se tocam (isto é, sempre que $L_{\text{próximo}} \le R_{\text{atual}}$) em blocos contínuos e disjuntos, e calcular:

1. A **quantidade total** de janelas contínuas consolidadas ($M$).
2. O **tempo total real** de indisponibilidade (soma das durações $R - L$ de todas as janelas consolidadas).
3. A duração da **maior janela contínua** de indisponibilidade.
4. A lista completa das $M$ janelas consolidadas, em ordem cronológica estritamente crescente.

---

<br><br>

## 2. Especificação de Entrada e Saída

### Entrada
* A primeira linha contém um único inteiro $N$ ($1 \le N \le 2 \cdot 10^5$), indicando a quantidade de registros de alerta recebidos.
* Cada uma das $N$ linhas seguintes contém dois inteiros $L_i$ e $R_i$ ($0 \le L_i < R_i \le 10^{12}$), separados por espaço, representando o instante inicial e o instante final do $i$-ésimo alerta.

### Saída
* A primeira linha deve conter três inteiros separados por espaço: `M`, `tempo_total` e `maior_janela`.
* As $M$ linhas seguintes devem listar, em ordem crescente de início, os intervalos consolidados no formato `L R`.

### Restrições (padrão maratona)
> [!IMPORTANT]
> * **Limite de tempo:** $1{,}0\text{ segundo}$.
> * **Limite de memória:** $256\text{ MB}$.
> * **Restrição acadêmica:** é proibido utilizar `Arrays.sort`, `Collections.sort`, `ArrayList`, `LinkedList`, `TreeSet` ou qualquer coleção pronta do *Java Collections Framework*.


> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) Observe dois detalhes críticos nas restrições:
> 1. Os instantes chegam até $10^{12}$, ultrapassando o limite do tipo `int` em Java ($\approx 2{,}14 \times 10^9$). Todos os tempos e acumuladores devem usar obrigatoriamente o tipo **`long`**.
> 2. Com até $200.000$ linhas na entrada e na saída, usar `Scanner` e múltiplos `System.out.println` causará *Time Limit Exceeded* (TLE) apenas no custo de I/O. É obrigatório usar **`BufferedReader`**, **`StringTokenizer`** e **`StringBuilder`**.

---

<br><br>

## 3. Exemplos de Entrada e Saída

> **Caso de Teste 01 — Sobreposições, adjacência e intervalo contido**

**Entrada:**
```text
6
15 22
2 6
8 10
4 8
25 30
16 19
```

**Saída:**
```text
3 20 8
2 10
15 22
25 30
```

**Explicação passo a passo:**
1. Após ordenar os intervalos com o Quicksort por `L` crescente (e `R` crescente no empate):
   `[2, 6]`, `[4, 8]`, `[8, 10]`, `[15, 22]`, `[16, 19]`, `[25, 30]`.
2. Na varredura linear de fusão:
   * `[2, 6]` funde com `[4, 8]` $\rightarrow$ `[2, 8]`.
   * `[2, 8]` toca `[8, 10]` ($8 \le 8$) $\rightarrow$ `[2, 10]` (duração `8`).
   * `[15, 22]` inicia nova janela porque $15 > 10$.
   * `[16, 19]` está totalmente contido em `[15, 22]`: o fim permanece `max(22, 19) = 22` (duração `7`).
   * `[25, 30]` inicia nova janela porque $25 > 22$ (duração `5`).
3. Consolidado final: **3** janelas, tempo total = $8 + 7 + 5 = \mathbf{20}$, maior janela = $\mathbf{8}$.

---
<br>

> **Caso de Teste 02 — Empate de início e registros duplicados**

**Entrada:**
```text
4
10 15
10 12
10 15
0 5
```

**Saída:**
```text
2 10 5
0 5
10 15
```

**Explicação:** Os três registros que iniciam em `10` ficam contíguos após a ordenação (`[10, 12]`, `[10, 15]`, `[10, 15]`) e são fundidos em um único bloco `[10, 15]` de duração `5`. Somado ao bloco `[0, 5]` (duração `5`), temos **2** janelas, tempo total **10** e maior janela **5**.

---

<br><br>

## 4. Modelagem da solução com Quicksort

### 4.1. Por que a abordagem ingênua falha?

Sem ordenação prévia, verificar quais intervalos se sobrepõem exige comparar cada intervalo com todos os demais (e repetir o processo sempre que duas janelas fundidas passarem a alcançar uma terceira), levando a um custo quadrático de $O(n^2)$. Para $N = 200.000$:

$$n^2 = (2 \cdot 10^5)^2 = 4 \cdot 10^{10}\text{ operações}$$

Considerando que uma máquina de juiz online executa na ordem de $10^8$ operações por segundo, uma solução quadrática levaria minutos e receberia **TLE (*Time Limit Exceeded*)**.

### 4.2. Estratégia ótima em duas fases

1. **Fase 1 — Ordenação *in-place* com Quicksort robusto ($O(n \log n)$):**
   Ordenamos os $N$ intervalos diretamente sobre o vetor `Intervalo[] dados` (composto pelos atributos `long inicio` e `long fim`), mantendo o código legível e movimentando apenas referências no próprio vetor sem usar coleções prontas. O critério de comparação é composto:
   * **Critério primário:** menor instante `inicio`.
   * **Critério de desempate:** menor instante `fim`.

2. **Fase 2 — Varredura linear (*Sweep Line*) de fusão ($O(n)$):**
   Com os intervalos ordenados pelo início, basta manter a janela corrente `[atualInicio, atualFim]` e percorrer o vetor uma única vez do índice `1` até `N - 1`:
   * Se `dados[i].inicio <= atualFim`, há sobreposição ou adjacência $\rightarrow$ atualiza-se `atualFim = Math.max(atualFim, dados[i].fim)`.
   * Caso contrário, registra-se a janela consolidada `[atualInicio, atualFim]`, atualizam-se os acumuladores (`tempoTotal` e `maiorJanela`) e abre-se uma nova janela a partir de `[dados[i].inicio, dados[i].fim]`.

<br>

> ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) Por que na fusão precisamos fazer `atualFim = Math.max(atualFim, dados[i].fim)` em vez de simplesmente `atualFim = dados[i].fim`?
>
> **Resposta:** Porque um intervalo posterior pode estar totalmente contido dentro da janela atual — como `[16, 19]` dentro de `[15, 22]`. Atribuir `dados[i].fim` diretamente reduziria indevidamente o término da janela de `22` para `19`.

---

<br><br>

## 5. Proteções do Quicksort para cenários adversos de maratona

Em competições de programação e em sistemas reais de logs, existem dois casos de teste clássicos projetados especificamente para derrubar implementações básicas do Quicksort:

| Cenário adverso (armadilha) | O que acontece no Quicksort básico (Lomuto com pivô em `fim`) | Como a nossa solução resolve |
| :--- | :--- | :--- |
| **Logs já ordenados** (reprocessamento de backup em ordem cronológica ou reversa) | Degrada para $\Theta(n^2)$ e pode lançar **`StackOverflowError`** na JVM por atingir profundidade $n = 200.000$ na pilha de chamadas. | **Mediana de três** na escolha do pivô + **eliminação de recursão de cauda** (sempre chama recursão para a menor partição e continua a maior num laço `while`, limitando a pilha a $O(\log n)$) |
| **Tempestade de alertas no mesmo instante** (milhares de registros com mesmo `L` e mesmo `R`) | No particionamento de Lomuto simples, chaves iguais acumulam de um único lado e degradam o tempo para $\Theta(n^2)$. | **Particionamento em 3 vias (*3-Way Quicksort* / *Dutch National Flag*)**, que isola todas as chaves iguais ao pivô no bloco central `[limiteMenor .. limiteMaior]` e exclui todas elas das chamadas seguintes, resolvendo vetores com tudo igual em **$O(n)$** |

---

<br><br>

## 6. Análise de complexidade da solução completa

| Etapa | Complexidade de Tempo | Espaço Auxiliar | Observação |
| :--- | :---: | :---: | :--- |
| Leitura da entrada (`BufferedReader`) | $O(n)$ | $O(n)$ | Um vetor Intervalo[n] agrupando os campos `long inicio` e `long fim`. |
| Ordenação (*3-Way Quicksort* + mediana de três) | $O(n \log n)$ esperado | $O(\log n)$ garantido | *In-place* no vetor; pilha limitada pela recursão na menor partição. |
| Fusão linear (*Sweep*) | $O(n)$ | $O(1)$ | Uma única passagem; a saída consolidada sobrescreve o próprio vetor `dados` (método `consolidar`) antes de montar a saida no `StringBuilder`. |
| **Total do algoritmo** | **$O(n \log n)$** | **$O(n)$** (entrada) / **$O(\log n)$** (ordenador) | Executa confortavelmente abaixo de $0{,}2\text{ s}$ para $N = 2 \cdot 10^5$. |

---

<br><br>

## 7. Referência de execução e testes

A implementação completa está disponível em [`Main.java`](../src/main/java/br/com/edl20262/aplicacoes/Main.java) e os casos de teste automatizados estão na pasta [`testes/`](../testes/).

```bash
javac src/main/java/br/com/edl20262/aplicacoes/Main.java -d bin
java -cp bin br.com.edl20262.aplicacoes.Main < testes/entrada_01.txt
```

