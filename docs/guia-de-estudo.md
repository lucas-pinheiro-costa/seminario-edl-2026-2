# Guia de estudo: algoritmo de ordenação Quicksort

> O Quicksort ordena uma sequência de elementos escolhendo um destes como referência (chamado de **pivô**) e reorganizando os demais itens em dois grupos — os menores à esquerda e os maiores à direita — até que toda a coleção esteja ordenada.

<br>

## Como usar este guia

Este material foi elaborado para estudantes que estão tendo o primeiro contato com o conteúdo referente ao **`método de ordenação Quicksort`**. Sugerimos que você leia os conceitos na ordem proposta, simule os exemplos no papel antes de executar o código e resolva os exercícios ao final para uma melhor fixação do assunto.

**Pré-requisitos:** variáveis, condicionais, laços de repetição, vetores, funções/métodos e noções básicas de recursão e análise assintótica (notações $O$, $\Omega$ e $\Theta$).

### Marcadores pedagógicos
* ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) o que você deve compreender ao concluir a seção.
* ![Exemplo](https://img.shields.io/badge/Exemplo-7C3AED?) situação concreta para visualizar o conceito antes do código.
* ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) armadilha frequente ou detalhe técnico que altera o comportamento do algoritmo.
* ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) pergunta rápida de verificação conceitual.
* ![Pratique](https://img.shields.io/badge/Pratique-16A34A?) atividade curta de rastreamento no papel.

### Objetivos de aprendizagem
Ao final deste guia, você será capaz de:
1. Explicar o paradigma de **Divisão e Conquista** aplicado ao Quicksort.
2. Simular no papel o particionamento de um vetor e identificar a posição definitiva do pivô.
3. Implementar o Quicksort em Java do zero, sem recorrer a métodos prontos de ordenação.
4. Justificar por que o desempenho médio é $\Theta(n \log n)$ e em qual cenário ele degrada para $\Theta(n^2)$.
5. Reconhecer o impacto da escolha do pivô e aplicar técnicas simples para evitar o pior caso.

<br>

> [!IMPORTANT]
> Nenhuma rotina pronta de ordenação ou coleção do *Java Collections Framework* será utilizada no núcleo do algoritmo (`Arrays.sort`, `Collections.sort`, `ArrayList`, `LinkedList`, `Stack`). Toda a manipulação será feita diretamente sobre vetores (`int[]` nos exemplos didáticos deste guia e `Intervalo[]` na solução da situação-problema) e índices, permitindo observar exatamente como os dados se movimentam na memória.

---
<br><br>

## 1. Fundamentos, origem e vocabulário essencial

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Compreender por que algoritmos quadráticos falham em grandes volumes de dados, entender a intuição do Quicksort sem código e dominar os termos técnicos da estrutura.

### 1.1. Por que precisamos de algoritmos como o Quicksort?

Métodos introdutórios de ordenação, como *Bubble Sort*, *Selection Sort* e *Insertion Sort*, realizam um número de comparações que cresce proporcionalmente ao quadrado do tamanho da entrada, apresentando complexidade $O(n^2)$ no pior caso e no caso médio (CORMEN et al., 2012). Para $100$ elementos, isso representa cerca de $10.000$ operações — praticamente instantâneo. Porém, para $1.000.000$ de registros, o volume de trabalho salta para a casa de $10^{12}$ operações, tornando o programa inviável.

Criado pelo cientista da computação britânico **C. A. R. (Tony) Hoare** em 1959 e publicado formalmente em 1961 e 1962, o **Quicksort** revolucionou a ordenação ao combinar desempenho médio de $\Theta(n \log n)$ com baixíssimo consumo adicional de memória e excelente aproveitamento do cache do processador (HOARE, 1961, 1962; SEDGEWICK; WAYNE, 2011). Por essa eficiência prática, variações modernas do Quicksort (como o *Dual-Pivot Quicksort*) são utilizadas até hoje na biblioteca padrão do Java para ordenar tipos primitivos.

### 1.2. O paradigma de Divisão e Conquista

O Quicksort segue a estratégia clássica de **Divisão e Conquista** (*Divide and Conquer*), estruturada em três etapas bem definidas (CORMEN et al., 2012; GOODRICH; TAMASSIA; GOLDWASSER, 2014):

1. **Dividir (Particionar):** escolhe-se um elemento do vetor como **pivô** e rearranjam-se os demais elementos de forma que:
   * todos os elementos <u>**menores ou iguais** ao pivô fiquem à sua esquerda</u>;
   * todos os elementos <u>**maiores** que o pivô fiquem à sua direita.</u>
2. **Conquistar:** ordenam-se recursivamente as duas subparte criadas (a da esquerda e a da direita) aplicando exatamente o mesmo procedimento.
3. **Combinar:** não há trabalho adicional! Como o particionamento já colocou o pivô em sua posição final e separou os menores dos maiores no próprio vetor, assim que as duas subpartes terminam de se ordenar, o vetor inteiro já está ordenado.

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) Essa é a grande diferença estrutural entre o **Quicksort** e o **MergeSort**. No MergeSort, a divisão é trivial (corta-se o vetor ao meio) e o trabalho pesado acontece na etapa de **combinar** (intercalação). No Quicksort, o trabalho pesado acontece na etapa de **dividir** (particionamento), e a etapa de combinar é vazia (SEDGEWICK; WAYNE, 2011).

### 1.3. Analogia visual: organizando uma fila por altura

> ![Exemplo](https://img.shields.io/badge/Exemplo-7C3AED?) Imagine que um professor precisa ordenar 7 estudantes em fila por ordem crescente de altura, mas sem medir todos contra todos ao mesmo tempo.

1. Ele escolhe um estudante qualquer como referência — o **pivô** (digamos, alguém de `1,70 m`).
2. Ele pede que todos com altura **menor ou igual a `1,70 m`** dêem um passo para o lado esquerdo, e todos com altura **maior que `1,70 m`** vão para o lado direito.
3. O estudante de `1,70 m` posiciona-se exatamente entre os dois grupos.

Note um fato poderoso: **mesmo que os dois grupos ainda estejam bagunçados internamente, o estudante de `1,70 m` nunca mais precisará sair desse lugar.** Ele já está na posição definitiva que ocuparia na fila ordenada. Agora basta repetir a mesma regra separadamente para o grupo da esquerda e para o grupo da direita, até que restem grupos com apenas 1 pessoa (ou nenhum), que já estão naturalmente ordenados.

> ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) Depois da primeira divisão, os elementos do lado esquerdo ainda precisam ser comparados com os elementos do lado direito em algum momento futuro?
> 
> **Resposta:** Não. Como todo item à esquerda é menor ou igual ao pivô e todo item à direita é estritamente maior, nenhum elemento precisará cruzar o pivô novamente. Os dois subproblemas são completamente independentes.

### 1.4. Vocabulário essencial

| Termo | Significado no Quicksort |
| :--- | :--- |
| **Pivô** | Elemento escolhido como referência para dividir o vetor (ou subvetor) em duas partições. |
| **Particionamento** | Rotina que rearranja os elementos em torno do pivô e devolve o índice definitivo onde o pivô ficou posicionado. |
| **Subvetor** | Trecho delimitado por dois índices (`inicio` e `fim`) dentro do mesmo vetor original, sem criar cópias. |
| **Ordenação *In-Place*** | Propriedade de ordenar os elementos alterando o próprio vetor de entrada, sem alocar um vetor auxiliar proporcional a $n$ (CORMEN et al., 2012). |
| **Estabilidade** | Um algoritmo é estável quando preserva a ordem original de entrada entre elementos com chaves iguais. O Quicksort clássico **não é estável**, pois realiza trocas de longa distância durante o particionamento (SEDGEWICK; WAYNE, 2011). |
| **Caso base** | Condição de parada da recursão: um subvetor vazio ou com apenas um elemento (`inicio >= fim`) já está ordenado por definição. |

---
<br><br>

## 2. Particionamento

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Compreender como a rotina de particionamento reorganiza o vetor no próprio espaço de memória (*in-place*), entender a invariante de laço do esquema de Lomuto e diferenciá-lo do esquema original de Hoare.

No Quicksort, o coração do algoritmo é a função `particionar(v, inicio, fim)`. É ela quem faz o trabalho efetivo de comparação e movimentação dos dados. Existem duas formas clássicas de implementá-la: o **esquema de Lomuto** e o **esquema de Hoare**.

### 2.1. O esquema de Lomuto (adotado neste guia)

Popularizado por Jon Bentley em *Programming Pearls* e adotado como padrão didático na obra de Cormen et al. (2012), o particionamento de Lomuto atribui essa técnica a Nico Lomuto por sua clareza estrutural (BENTLEY, 2000; CORMEN et al., 2012).

A ideia é escolher o **último elemento** do subvetor (`v[fim]`) como **pivô** e percorrer os demais elementos da esquerda para a direita usando dois índices de controle:

* **`j` (cursor de varredura):** percorre cada posição de `inicio` até `fim - 1` para examinar os elementos um por um.
* **`i` (fronteira dos menores):** marca o índice do último elemento confirmado como **menor ou igual ao pivô**. Ele começa em `inicio - 1` (indicando que, inicialmente, a região dos menores está vazia).

A cada passo do laço, o algoritmo mantém uma **invariante de laço** rigorosa, dividindo o subvetor em quatro regiões contínuas (CORMEN et al., 2012):

| Região de índices | Conteúdo garantido durante a varredura |
| :--- | :--- |
| `inicio` até `i` | Elementos já examinados que são **menores ou iguais** ao pivô. |
| `i + 1` até `j - 1` | Elementos já examinados que são **estritamente maiores** que o pivô. |
| `j` até `fim - 1` | Elementos **ainda não examinados**. |
| `fim` | O próprio **pivô**, aguardando ser colocado na posição definitiva. |

#### Regra de execução (pseudocódigo)

```text
FUNÇÃO particionar(v, inicio, fim): inteiro
    pivo ← v[fim]
    i ← inicio - 1

    PARA j ← inicio ATÉ fim - 1 FAÇA
        SE v[j] <= pivo ENTÃO
            i ← i + 1
            trocar(v, i, j)
        FIM_SE
    FIM_PARA

    trocar(v, i + 1, fim)
    RETORNE i + 1
FIM_FUNÇÃO
```
Ao final do laço, todos os elementos menores ou iguais ao pivô estão concentrados entre `inicio` e `i`. A posição `i + 1` guarda o primeiro elemento maior que o pivô (ou o próprio pivô, caso ninguém seja maior). Ao trocar `v[i + 1]` com `v[fim]`, o pivô assume exatamente a sua **posição definitiva** no vetor.

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) O laço `j` deve ir estritamente até `fim - 1`, nunca até `fim`. O índice `fim` guarda o pivô, que só é movimentado na troca final (`trocar(v, i + 1, fim)`). Além disso, nas chamadas recursivas seguintes, o índice `p` retornado pelo particionamento **não deve ser incluído novamente** — ordenamos `inicio .. p - 1` e `p + 1 .. fim`.

### 2.2. Lomuto vs. Hoare

O algoritmo original publicado por Tony Hoare utiliza dois índices que caminham em sentidos opostos — um parte de `inicio` avançando para a direita, e outro parte de `fim` recuando para a esquerda — trocando elementos fora de lugar sempre que os dois ponteiros travam (HOARE, 1962; SEDGEWICK; WAYNE, 2011).

| Critério | Esquema de Lomuto | Esquema de Hoare |
| :--- | :--- | :--- |
| **Facilidade de leitura e prova** | Mais simples e linear (ideal para aprendizado). | Mais sutil; propenso a erros de índice e laço infinito. |
| **Número de trocas** | Realiza mais trocas em média. | Realiza cerca de 3 vezes menos trocas em média (SEDGEWICK; WAYNE, 2011). |
| **Posição do pivô ao final** | O pivô sempre fica exatamente no índice retornado `p`. | O índice retornado marca apenas a fronteira entre as partições; o pivô pode ficar em qualquer lado. |
| **Vetores com muitos repetidos** | Degrada para $O(n^2)$ se todos os valores forem iguais. | Divide melhor subvetores com chaves repetidas. |

---
<br><br>

## 3. Rastreamento passo a passo (teste de mesa)

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Simular manualmente uma execução do particionamento de Lomuto e visualizar como a recursão conclui a ordenação do vetor completo.

### 3.1. Primeira chamada de `particionar`

> ![Exemplo](https://img.shields.io/badge/Exemplo-7C3AED?) Considere o vetor de 7 posições `v = [40, 20, 60, 10, 50, 30, 35]`, com `inicio = 0` e `fim = 6`.

* **Configuração inicial:** `pivo = v[6] = 35` e `i = -1`.

Acompanhe cada iteração do cursor `j` de `0` até `5`:

| Passo | `j` | `v[j]` | `v[j] <= 35`? | Ação executada | `i` após o passo | Estado do vetor `v` |
| :---: | :---: | :---: | :---: | :--- | :---: | :--- |
| 1 | 0 | 40 | Não | Mantém `i` e avança `j`. | -1 | `[40, 20, 60, 10, 50, 30, 35]` |
| 2 | 1 | 20 | **Sim** | `i` vira `0`; troca `v[0]` (40) com `v[1]` (20). | 0 | `[20, 40, 60, 10, 50, 30, 35]` |
| 3 | 2 | 60 | Não | Mantém `i` e avança `j`. | 0 | `[20, 40, 60, 10, 50, 30, 35]` |
| 4 | 3 | 10 | **Sim** | `i` vira `1`; troca `v[1]` (40) com `v[3]` (10). | 1 | `[20, 10, 60, 40, 50, 30, 35]` |
| 5 | 4 | 50 | Não | Mantém `i` e avança `j`. | 1 | `[20, 10, 60, 40, 50, 30, 35]` |
| 6 | 5 | 30 | **Sim** | `i` vira `2`; troca `v[2]` (60) com `v[5]` (30). | 2 | `[20, 10, 30, 40, 50, 60, 35]` |
| **Final** | — | — | — | Troca `v[i + 1]` (`v[3] = 40`) com `v[fim]` (`v[6] = 35`). | **2** | **`[20, 10, 30, 35, 50, 60, 40]`** |

A função retorna `i + 1 = 3`. Observe o resultado dividido ao redor do índice `3`:

```text
Subvetor esquerdo (<= 35)    Pivô definitivo    Subvetor direito (> 35)
    [ 20, 10, 30 ]                 [35]             [ 50, 60, 40 ]
    índices 0 .. 2               índice 3           índices 4 .. 6
```

> ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) Se o vetor já estivesse completamente ordenado desde o início, o que aconteceria no teste `v[j] <= pivo` com o pivô na última posição?
>
> **Resposta:** Todos os elementos menores que o pivô fariam `i` avançar junto com `j`, executando trocas de cada elemento consigo mesmo (`trocar(v, i, j)` onde `i == j`). Embora o resultado final continue correto, o pivô terminaria em uma extremidade, gerando uma partição vazia e outra de tamanho `n - 1` — exatamente o cenário de pior caso que analisaremos no Tópico 5.

### 3.2. Árvore das chamadas recursivas até o fim

Com o pivô `35` fixado no índice `3`, o algoritmo invoca a si mesmo para resolver cada metade de forma independente:

```text
                     [40, 20, 60, 10, 50, 30, 35]  (pivô = 35 -> índice 3)
                           /                  \
          ordenar(v, 0, 2)                      ordenar(v, 4, 6)
          [20, 10, 30]                          [50, 60, 40]
          (pivô = 30 -> índice 2)               (pivô = 40 -> índice 4)
             /           \                         /           \
     ordenar(v, 0, 1)  (3, 2)               (4, 3)         ordenar(v, 5, 6)
     [20, 10]          [base]               [base]         [60, 50]
     (pivô = 10 -> 0)                                      (pivô = 50 -> 5)
       /         \                                           /         \
    (0,-1)      (1,1)                                     (5,4)       (6,6)
    [base]      [20]                                      [base]      [60]
```

Ao desempilhar todas as chamadas recursivas, cada subvetor já está organizado no próprio vetor original:

`v = [10, 20, 30, 35, 40, 50, 60]`

> ![Pratique](https://img.shields.io/badge/Pratique-16A34A?) Antes de avançar para o código em Java, faça no papel apenas a **primeira chamada** de `particionar` (esquema de Lomuto) sobre o vetor `[18, 7, 25, 12, 15]`.
> * **Pergunta:** Qual será o estado do vetor ao final da partição e em qual índice o pivô `15` ficará posicionado?
> * **Conferência:** Estado final `[7, 12, 15, 18, 25]`; o pivô `15` assume o índice definitivo `2`.

---
<br><br>

## 4. Implementação manual em Java

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Traduzir o particionamento de Lomuto e a recursão do Quicksort para uma classe Java limpa, sem depender de `Arrays.sort` ou coleções prontas, e testar o código com um programa de demonstração.

Salve a classe abaixo em `QuickSort.java`. Ela trabalha diretamente sobre um vetor de inteiros (`int[]`), alterando os elementos no próprio espaço de memória (*in-place*).

```java
public class QuickSort {

    // Ponto de entrada público para ordenar todo o vetor.
    public static void ordenar(int[] v) {
        if (v == null || v.length <= 1) {
            return;
        }
        ordenar(v, 0, v.length - 1);
    }

    // Método recursivo que divide o subvetor v[inicio..fim].
    private static void ordenar(int[] v, int inicio, int fim) {
        if (inicio >= fim) {
            return; // Caso base: subvetor vazio ou com 1 elemento
        }

        int indicePivo = particionar(v, inicio, fim);

        ordenar(v, inicio, indicePivo - 1); // Subvetor esquerdo (menores ou iguais)
        ordenar(v, indicePivo + 1, fim);    // Subvetor direito (maiores)
    }

    // Particionamento de Lomuto: escolhe v[fim] como pivô, posiciona-o no lugar definitivo e devolve seu índice.
    private static int particionar(int[] v, int inicio, int fim) {
        int pivo = v[fim];
        int i = inicio - 1;

        for (int j = inicio; j < fim; j++) {
            if (v[j] <= pivo) {
                i++;
                trocar(v, i, j);
            }
        }

        trocar(v, i + 1, fim);
        return i + 1;
    }

    // Troca dois elementos de posição dentro do mesmo vetor.
    private static void trocar(int[] v, int a, int b) {
        int aux = v[a];
        v[a] = v[b];
        v[b] = aux;
    }
}
```

### 4.1. Como ler a classe

| Trecho | Responsabilidade |
| :--- | :--- |
| `ordenar(int[] v)` | Protege contra vetor nulo ou já ordenado (tamanho `0` ou `1`) e dispara a recursão nos limites `0` até `v.length - 1`. |
| `if (inicio >= fim)` | **Caso base.** Garante o término da recursão quando o subvetor não tem mais elementos para dividir. |
| `particionar(...)` | Executa o esquema de Lomuto em tempo linear no tamanho do subvetor, retornando o índice exato onde o pivô estacionou. |
| `ordenar(..., indicePivo - 1)` e `ordenar(..., indicePivo + 1, ...)` | Conquista as duas partições de forma independente, **excluindo** `indicePivo` (que já está na posição final). |
| `trocar(v, a, b)` | Operação elementar de custo $O(1)$ usando uma única variável auxiliar (`aux`). |

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) Nunca escreva `ordenar(v, inicio, indicePivo)` no esquema de Lomuto. Se o pivô ficar na última posição (`indicePivo == fim`), a chamada recursiva receberá exatamente os mesmos limites `(inicio, fim)` de novo, provocando recursão infinita e encerrando o programa com `StackOverflowError`.

### 4.2. Programa de demonstração

Salve o arquivo `DemoQuickSort.java` na mesma pasta, compile com `javac QuickSort.java DemoQuickSort.java` e execute com `java DemoQuickSort`.

```java
public class DemoQuickSort {

    public static void main(String[] args) {
        int[] dados = {40, 20, 60, 10, 50, 30, 35};

        System.out.println("Antes:  " + formatar(dados));
        QuickSort.ordenar(dados);
        System.out.println("Depois: " + formatar(dados));
    }

    private static String formatar(int[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(v[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
```

**Saída esperada:**
```text
Antes:  [40, 20, 60, 10, 50, 30, 35]
Depois: [10, 20, 30, 35, 40, 50, 60]
```

---
<br><br>


## 5. Análise de complexidade assintótica e escolha do pivô

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Determinar os custos de tempo e espaço do Quicksort no melhor, médio e pior caso, compreender por que ele pode degradar para $O(n^2)$ e aplicar estratégias para evitar esse cenário.

O desempenho do Quicksort depende diretamente do **equilíbrio das partições** geradas pela escolha do pivô (CORMEN et al., 2012). Como cada chamada de `particionar` percorre todos os elementos do subvetor exatamente uma vez, o custo de particionar $k$ elementos é sempre linear: $\Theta(k)$.

### 5.1. Complexidade de Tempo

#### Melhor caso — $\Theta(n \log n)$
Ocorre quando o pivô sempre divide o subvetor em duas partes praticamente iguais, de tamanho próximo a $n / 2$.
* **Equação de recorrência:** $T(n) = 2T(n/2) + \Theta(n)$.
* **Intuição:** A árvore de recursão tem altura $\log_2 n$ e cada nível realiza, no total, cerca de $n$ comparações. Multiplicando níveis pelo trabalho por nível, obtém-se $\Theta(n \log n)$ (CORMEN et al., 2012).

#### Caso médio — $\Theta(n \log n)$
Na prática, o pivô raramente divide o vetor exatamente ao meio. Mesmo assim, o comportamento assintótico permanece muito próximo do melhor caso.
* **Intuição:** Como demonstrado por Cormen et al. (2012), mesmo que o particionamento produzisse **sempre** uma divisão extremamente desequilibrada — por exemplo, $90\%$ dos elementos de um lado e apenas $10\%$ do outro ($T(n) = T(9n/10) + T(n/10) + \Theta(n)$) —, a altura máxima da árvore ainda seria proporcional a $\log n$ (base $10/9$), resultando em $\Theta(n \log n)$. A probabilidade de escolher sistematicamente pivôs ruins em dados aleatórios é desprezível (SEDGEWICK; WAYNE, 2011).

#### Pior caso — $\Theta(n^2)$
Ocorre quando o pivô escolhido é consistentemente o **menor** ou o **maior** elemento do subvetor. Isso produz uma partição com $0$ elementos e outra com $n - 1$ elementos.
* **Equação de recorrência:** $T(n) = T(n - 1) + \Theta(n)$.
* **Intuição:** A árvore de recursão deixa de se ramificar e vira uma **cadeia linear** de altura $n$ (exatamente como uma Árvore Binária de Busca degenerada). O número total de comparações segue a progressão aritmética $(n - 1) + (n - 2) + \dots + 1 = \frac{n(n - 1)}{2}$, resultando em $\Theta(n^2)$ (CORMEN et al., 2012; GOODRICH; TAMASSIA; GOLDWASSER, 2014).
* **Quando acontece na versão básica?** Com o pivô fixo em `v[fim]`, o pior caso dispara justamente quando o vetor **já está ordenado** (crescente ou decrescente) ou quando todos os elementos são iguais (no esquema de Lomuto).

### 5.2. Complexidade de Espaço

Embora o Quicksort seja um algoritmo ***in-place*** — isto é, não cria nenhum vetor auxiliar de tamanho $n$, ao contrário do *MergeSort* —, **seu espaço auxiliar não é $O(1)$**.

Cada chamada recursiva pendente fica armazenada na **pilha de chamadas da JVM** (*call stack*), guardando os parâmetros `inicio`, `fim` e o endereço de retorno (GOODRICH; TAMASSIA; GOLDWASSER, 2014). Portanto, o espaço adicional é proporcional à altura da árvore de recursão:
* **Melhor e caso médio:** $O(\log n)$.
* **Pior caso:** $O(n)$, podendo inclusive causar `StackOverflowError` em vetores grandes já ordenados.

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) É possível limitar a profundidade máxima da pilha a $O(\log n)$ mesmo no pior caso fazendo a chamada recursiva sempre para a **menor partição** primeiro e tratando a maior partição por meio de um laço `while` (eliminação de recursão de cauda) (HOARE, 1962; SEDGEWICK; WAYNE, 2011).

### 5.3. Resumo comparativo de custos

| Cenário | Complexidade de Tempo | Espaço Auxiliar (Pilha) | Condição típica (pivô fixo em `v[fim]`) |
| :--- | :---: | :---: | :--- |
| **Melhor caso** | $\Theta(n \log n)$ | $O(\log n)$ | Pivô divide o vetor ao meio em cada passo. |
| **Caso médio** | $\Theta(n \log n)$ | $O(\log n)$ | Entradas com distribuição aleatória ou pivô bem escolhido. |
| **Pior caso** | $\Theta(n^2)$ | $O(n)$ | Vetor já ordenado (crescente/decrescente) ou todos os valores iguais. |

> ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) Se o *MergeSort* e o *Heapsort* garantem $O(n \log n)$ até no pior caso, por que o Quicksort ainda é frequentemente mais rápido na prática?
>
> **Resposta:** Por dois motivos práticos (SEDGEWICK; WAYNE, 2011): seu laço interno executa pouquíssimas instruções por comparação (constante multiplicativa muito pequena) e o acesso sequencial ao próprio vetor aproveita muito melhor a **memória cache** do processador do que o *Heapsort* (que salta para índices distantes `2i + 1`) ou o *MergeSort* (que exige cópias em vetor auxiliar).

### 5.4. Como evitar o pior caso? Estratégias de escolha do pivô

Em sistemas reais e em maratonas de programação, entradas já ordenadas ou quase ordenadas são extremamente comuns. Para não cair na armadilha do $\Theta(n^2)$, basta escolher melhor o pivô e **trocá-lo com `v[fim]`** antes de executar exatamente o mesmo particionamento de Lomuto:

1. **Pivô aleatório (*Randomized Quicksort*):** sorteia um índice aleatório entre `inicio` e `fim` e troca esse elemento com `v[fim]`. Com isso, nenhuma entrada específica (como um vetor ordenado) consegue forçar o pior caso de forma determinística, garantindo tempo esperado $O(n \log n)$ para qualquer entrada (CORMEN et al., 2012).
2. **Mediana de três:** analisa três posições do subvetor — o início (`inicio`), o meio (`meio = inicio + (fim - inicio) / 2`) e o fim (`fim`) — e escolhe como pivô o valor intermediário (mediana) entre os três (SEDGEWICK; WAYNE, 2011). Essa técnica evita pivôs extremos em entradas ordenadas ou inversamente ordenadas sem depender de geradores de números aleatórios.

#### Exemplo em Java: mediana de três integrada ao particionamento

```java
private static int particionarMedianaDeTres(int[] v, int inicio, int fim) {
    int meio = inicio + (fim - inicio) / 2; // Evita overflow em (inicio + fim) / 2

    // Ordena os três candidatos para que v[meio] contenha a mediana
    if (v[meio] < v[inicio]) trocar(v, inicio, meio);
    if (v[fim] < v[inicio])  trocar(v, inicio, fim);
    if (v[fim] < v[meio])    trocar(v, meio, fim);

    // Move a mediana para o final e reaproveita Lomuto intacto
    trocar(v, meio, fim);
    return particionar(v, inicio, fim);
}
```

> ![Pratique](https://img.shields.io/badge/Pratique-16A34A?) Considere o vetor já ordenado `v = [10, 20, 30, 40, 50]`.
> * **Pergunta:** Qual elemento será escolhido como pivô na primeira chamada usando **pivô fixo no fim** vs. **mediana de três**? Quais serão os tamanhos das partições esquerda e direita em cada estratégia?
> * **Conferência:** Com pivô fixo no fim, o pivô é `50` (partições de tamanho `4` e `0` — totalmente desequilibrado). Com mediana de três (`10`, `30` e `50`), o pivô é `30` (partições de tamanho `2` e `2` — perfeitamente equilibrado).

---
<br><br>


## 6. Erros comuns e diagnóstico

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Identificar rapidamente os defeitos mais frequentes na implementação manual do Quicksort e aplicar um roteiro de testes para validar casos de borda.

Mesmo sendo um algoritmo curto, pequenas imprecisões nos limites de índices ou na escolha do pivô comprometem totalmente a execução do Quicksort.

| Sintoma | Causa provável | Como corrigir ou evitar |
| :--- | :--- | :--- |
| **`StackOverflowError`** | Caso base escrito como `inicio > fim` (em vez de `inicio >= fim`) ou inclusão do índice do pivô `p` em uma das chamadas recursivas no esquema de Lomuto. | Use `if (inicio >= fim) return;` e limite as chamadas a `(inicio, p - 1)` e `(p + 1, fim)`. |
| **`ArrayIndexOutOfBoundsException`** | O laço `j` percorre até `j <= fim` (inclusive) ou `i` é inicializado com `0` em vez de `inicio - 1`. | Garanta `int i = inicio - 1;` e `for (int j = inicio; j < fim; j++)`. |
| **Lentidão extrema ($O(n^2)$) em entradas ordenadas** | Pivô fixo sempre em `v[fim]` (ou `v[inicio]`) produz partições totalmente desequilibradas ($0$ e $n - 1$). | Adote **mediana de três** ou **pivô aleatório** antes de chamar `particionar`. |
| **Lentidão extrema com muitos valores iguais** | No particionamento de Lomuto padrão, elementos iguais ao pivô acumulam-se todos de um único lado. | Para entradas com alta taxa de repetição, utilize o **Quicksort em 3 vias** (*Dutch National Flag*, de Dijkstra), que separa `< pivo`, `== pivo` e `> pivo` (SEDGEWICK; WAYNE, 2011). |
| **Estouro de inteiro no cálculo do meio** | Escrever `(inicio + fim) / 2` em vetores muito grandes pode ultrapassar `Integer.MAX_VALUE` e gerar índice negativo (BENTLEY, 2000). | Calcule sempre como `inicio + (fim - inicio) / 2`. |
| **Ordem relativa de itens empatados alterada** | Trocas de longa distância no particionamento quebram a ordem original de chaves idênticas. | Lembre-se de que o Quicksort clássico é **instável**. Se a estabilidade for obrigatória, prefira *MergeSort* ou inclua um critério explícito de desempate. |

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) Antes de considerar sua implementação pronta, valide obrigatoriamente **seis casos de borda**: vetor vazio (`{}`), vetor unitário (`{42}`), vetor já ordenado crescente, vetor ordenado decrescente, vetor com todos os elementos iguais (`{7, 7, 7, 7, 7}`) e vetor contendo números negativos.

---

<br><br>

## 7. Exercícios de fixação, gabarito e revisão

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Consolidar o entendimento teórico, o rastreamento no papel e a adaptação do código em Java antes de avançar para problemas de maratona.

### 7.1. Exercícios

#### Nível 1 — Compreensão
1. Explique com suas palavras por que a etapa de **combinar** no Quicksort não exige nenhum código adicional, diferentemente do *MergeSort*.
2. Por que o Quicksort clássico é classificado como ***in-place***, mas sua complexidade de espaço auxiliar **não** é $O(1)$?
3. Em qual situação o Quicksort com pivô fixo em `v[fim]` atinge complexidade $\Theta(n^2)$? Compare a árvore de recursão desse cenário com a de uma Árvore Binária de Busca (ABB) degenerada.
4. O Quicksort é um algoritmo estável? Justifique usando um pequeno exemplo conceitual.

#### Nível 2 — Rastreamento no papel
5. ![Pratique](https://img.shields.io/badge/Pratique-16A34A?) Aplique apenas a **primeira chamada** de `particionar` (esquema de Lomuto, pivô em `v[fim]`) ao vetor `v = [25, 10, 40, 5, 30, 15]`. Informe:
   * o estado final do vetor após a partição;
   * o índice retornado para o pivô `15`;
   * os intervalos `(inicio, fim)` das duas chamadas recursivas seguintes.
6. Aplique a primeira chamada de `particionar` (Lomuto, pivô em `v[fim]`) ao vetor inversamente ordenado `v = [50, 40, 30, 20, 10]`. Quantas comparações `v[j] <= pivo` ocorrem? Quais são os tamanhos das partições esquerda e direita geradas?
7. Considere o vetor já ordenado `v = [10, 20, 30, 40, 50, 60, 70]`. Mostre o pivô selecionado e o tamanho das duas partições geradas na primeira chamada quando se utiliza **mediana de três**.

#### Nível 3 — Programação em Java
8. Adapte a classe `QuickSort` (Tópico 4) para ordenar um vetor de inteiros em **ordem decrescente**. Qual é a única condição que precisa ser alterada no método `particionar`?
9. Adicione dois contadores estáticos à classe `QuickSort` (`comparacoes` e `trocas`) e execute testes comparando o número de operações em um vetor de `1.000` elementos: (a) preenchido aleatoriamente e (b) já ordenado em ordem crescente, usando pivô fixo vs. mediana de três.
10. **Desafio (Quickselect):** Sem ordenar o vetor inteiro, explique e implemente como reutilizar a função `particionar` para encontrar o **$k$-ésimo menor elemento** de um vetor em tempo médio $O(n)$ (HOARE, 1961; CORMEN et al., 2012).

---

### 7.2. Gabarito comentado

#### Nível 1
1. Porque o particionamento rearranja os dados diretamente no vetor original, posicionando o pivô no seu índice definitivo com todos os menores à esquerda e todos os maiores à direita. Quando as duas metades terminam suas chamadas recursivas, o vetor inteiro já está automaticamente ordenado.
2. Ele é *in-place* porque não aloca vetores auxiliares proporcionais a $n$ para armazenar cópias dos dados. Porém, cada chamada recursiva ativa ocupa um quadro na **pilha de chamadas** da JVM, consumindo $O(\log n)$ de espaço no caso médio e $O(n)$ no pior caso.
3. Atinge $\Theta(n^2)$ quando o pivô escolhido é repetidamente o maior ou o menor elemento do subvetor — o que ocorre com pivô fixo em `v[fim]` em vetores já ordenados (crescente ou decrescente) ou com elementos todos iguais. A árvore de recursão degenera em uma cadeia linear de altura $n$, exatamente como uma ABB que recebe chaves em ordem estritamente crescente.
4. Não. Como o particionamento realiza trocas entre elementos distantes, dois registros com a mesma chave podem inverter sua ordem original. Exemplo: em `[5a, 5b, 1]` com pivô `1` (Lomuto), `1` troca com `5a`, resultando em `[1, 5b, 5a]` — `5b` passou à frente de `5a`.

#### Nível 2
5. **Pivô:** `v[5] = 15`, `i = -1`.
   * `j = 0` (`25`): não entra.
   * `j = 1` (`10 <= 15`): `i = 0`, troca `v[0]` e `v[1]` $\rightarrow$ `[10, 25, 40, 5, 30, 15]`.
   * `j = 2` (`40`): não entra.
   * `j = 3` (`5 <= 15`): `i = 1`, troca `v[1]` e `v[3]` $\rightarrow$ `[10, 5, 40, 25, 30, 15]`.
   * `j = 4` (`30`): não entra.
   * Troca final `v[2]` (`40`) com `v[5]` (`15`): **`[10, 5, 15, 25, 30, 40]`**.
   * **Índice retornado:** `2` (pivô `15` na posição definitiva).
   * **Chamadas seguintes:** `ordenar(v, 0, 1)` e `ordenar(v, 3, 5)`.
6. **Pivô:** `10`. Ocorrem **4 comparações** (`n - 1`), e nenhuma satisfaz `v[j] <= 10`. Ao final, `v[0]` (`50`) troca com `v[4]` (`10`), gerando `[10, 40, 30, 20, 50]` com índice retornado `0`. A partição esquerda fica com **0 elementos** `(0, -1)` e a direita com **4 elementos** `(1, 4)`.
7. Os candidatos são `v[0] = 10`, `v[3] = 40` e `v[6] = 70`. A mediana é **`40`**, que é movida para `v[6]` antes do particionamento. Ao final de `particionar`, `40` retorna exatamente ao índice `3`, dividindo o vetor em duas partições equilibradas de **3 elementos cada**: `(0, 2)` e `(4, 6)`.

#### Nível 3 (orientações de solução)
8. Basta inverter o operador de comparação dentro de `particionar` de `if (v[j] <= pivo)` para **`if (v[j] >= pivo)`**. Assim, os valores maiores ficam à esquerda do pivô e os menores à direita.
9. Para `n = 1.000` ordenado crescente: o pivô fixo em `v[fim]` executará exatamente $\frac{1000 \times 999}{2} = 499.500$ comparações ($\Theta(n^2)$), enquanto a mediana de três cairá para a casa de poucos milhares de comparações ($\Theta(n \log n)$).
10. **Ideia do Quickselect:** após `int p = particionar(v, inicio, fim)`:
    * se `p == k`, o elemento procurado é `v[p]`;
    * se `k < p`, descarta-se toda a metade direita e busca-se apenas em `(inicio, p - 1)`;
    * se `k > p`, descarta-se toda a metade esquerda e busca-se apenas em `(p + 1, fim)`.
    Como a recursão desce por **apenas um lado** a cada passo, o custo médio converge para a série geométrica $n + \frac{n}{2} + \frac{n}{4} + \dots = 2n = \Theta(n)$ (CORMEN et al., 2012).

---

### 7.3. Resumo em uma tabela

| Conceito | Síntese |
| :--- | :--- |
| **Qual o paradigma?** | Divisão e Conquista (trabalho principal na etapa de dividir). |
| **O que é pivô?** | Elemento de referência que fica em sua posição definitiva após cada partição. |
| **Particionamento (Lomuto)** | Varre de `inicio` até `fim - 1`, separa `<= pivo` à esquerda e coloca o pivô em `i + 1`. |
| **Qual a complexidade de tempo?** | Melhor e médio: $\Theta(n \log n)$; Pior caso: $\Theta(n^2)$. |
| **Qual a complexidade de espaço?** | *In-place* no vetor; pilha de recursão custa $O(\log n)$ médio e $O(n)$ no pior caso. |
| **Estabilidade** | **Não é estável** na implementação clássica. |
| **Como mitigar o pior caso?** | Pivô aleatório (*Randomized Quicksort*) ou **Mediana de Três**. |
| **Quando escolher Quicksort?** | Ordenação rápida em memória primária com restrição de espaço auxiliar e sem exigência de estabilidade. |

---

<br><br>

## 8. Referências bibliográficas

* **BENTLEY, J.** *Programming Pearls*. 2. ed. Boston: Addison-Wesley, 2000. ISBN 978-0201657883.¹
* **CORMEN, T. H.; LEISERSON, C. E.; RIVEST, R. L.; STEIN, C.** *Algoritmos: teoria e prática*. 3. ed. Rio de Janeiro: Elsevier, 2012. ISBN 978-8535236996.¹
* **GOODRICH, M. T.; TAMASSIA, R.; GOLDWASSER, M. H.** *Data Structures and Algorithms in Java*. 6. ed. Hoboken: Wiley, 2014. ISBN 978-1118771334.¹
* **HOARE, C. A. R.** Algorithm 64: Quicksort. *Communications of the ACM*, v. 4, n. 7, p. 321, jul. 1961. Disponível em: <https://doi.org/10.1145/366622.366644>.
* **HOARE, C. A. R.** Quicksort. *The Computer Journal*, v. 5, n. 1, p. 10–16, jan. 1962. Disponível em: <https://doi.org/10.1093/comjnl/5.1.10>.
* **ORACLE.** *Class Arrays — Java Platform, Standard Edition 17 API Specification* (documentação do `Dual-Pivot Quicksort` usado em tipos primitivos). Disponível em: <https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Arrays.html>.
* **SEDGEWICK, R.; WAYNE, K.** *Algorithms*. 4. ed. Boston: Addison-Wesley, 2011. ISBN 978-0321573513. Material oficial complementar sobre Quicksort (Universidade de Princeton) disponível em: <https://algs4.cs.princeton.edu/23quicksort/>.

<br>

>¹ *Obra de referência impressa/digital; consultar catálogo da editora ou biblioteca institucional.*