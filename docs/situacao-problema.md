# Situação-Problema: Pares e Ímpares (Beecrowd 1259)

> ![Objetivo](https://img.shields.io/badge/Objetivo-2563EB?) Aplicar o algoritmo **Quicksort** para resolver um problema clássico de maratona de programação extraído da plataforma **Beecrowd (ID 1259)**, lidando com alto volume de dados, critério composto de ordenação e cenários adversos que degradariam implementações ingênuas.

---

<br><br>

## 1. Contextualização do problema

Em competições de programação e sistemas de triagem de dados, é comum precisar reorganizar grandes volumes numéricos segundo regras personalizadas que fogem da ordenação crescente tradicional. O problema **1259 — Pares e Ímpares**, da plataforma [Beecrowd](https://judge.beecrowd.com/pt/problems/view/1259), propõe exatamente esse cenário de forma direta e objetiva.

### Tarefa

Considerando a entrada de valores inteiros não negativos, ordene estes valores segundo o seguinte critério:

1. Primeiro os **números pares** em **ordem crescente**.
2. Em seguida, os **números ímpares** em **ordem decrescente**.

---

<br><br>

## 2. Especificação de Entrada e Saída

### Entrada
* A primeira linha de entrada contém um único valor inteiro positivo $N$ ($1 < N \le 10^5$), indicando a quantidade de linhas de entrada que virão a seguir.
* As próximas $N$ linhas conterão, cada uma delas, um valor inteiro não negativo.

### Saída
* Apresente todos os valores lidos na entrada segundo a ordem apresentada acima, sendo cada número impresso em uma linha separada.

### Restrições (padrão maratona)
> [!IMPORTANT]
> * **Limite de tempo:** $1{,}0\text{ segundo}$.
> * **Limite de memória:** $256\text{ MB}$.
> * **Restrição acadêmica:** é proibido utilizar `Arrays.sort`, `Collections.sort`, `ArrayList`, `LinkedList`, `TreeSet` ou qualquer coleção pronta do *Java Collections Framework*.

> ![Atenção](https://img.shields.io/badge/Aten%C3%A7%C3%A3o-DC2626?) Observe dois detalhes críticos nas restrições:
> 1. Com até $100.000$ linhas na entrada e na saída, usar `Scanner` e múltiplos `System.out.println` pode causar *Time Limit Exceeded* (TLE) apenas no custo de I/O. É obrigatório usar **`BufferedReader`** e **`StringBuilder`**.
> 2. O valor `0` é um inteiro não negativo válido e **é par** (`0 % 2 == 0`), devendo aparecer no início da listagem dos pares.

---

<br><br>

## 3. Exemplos de Entrada e Saída

> **Caso de Teste 01 — Exemplo oficial do Beecrowd 1259**

**Entrada:**
```text
10
4
32
34
543
3456
654
567
87
6789
98
```

**Saída:**
```text
4
32
34
98
654
3456
6789
567
543
87
```

**Explicação passo a passo:**
1. Números pares encontrados: `4, 32, 34, 3456, 654, 98`. Ordenados em ordem **crescente**: `4, 32, 34, 98, 654, 3456`.
2. Números ímpares encontrados: `543, 567, 87, 6789`. Ordenados em ordem **decrescente**: `6789, 567, 543, 87`.
3. A saída imprime primeiro o bloco dos pares e, logo abaixo, o bloco dos ímpares.

---
<br>

> **Caso de Teste 02 — Zero e valores repetidos**

**Entrada:**
```text
6
5
0
5
2
0
1
```

**Saída:**
```text
0
0
2
5
5
1
```

**Explicação:** O número `0` é classificado como par e aparece primeiro (`0, 0, 2`). Os ímpares aparecem em seguida em ordem decrescente (`5, 5, 1`), mantendo todas as repetições da entrada.

---

<br><br>

## 4. Modelagem da solução com Quicksort

### 4.1. Por que a abordagem ingênua falha?

Algoritmos quadráticos como *Bubble Sort*, *Selection Sort* e *Insertion Sort* possuem complexidade $O(n^2)$ no pior caso e no caso médio. Para $N = 100.000$:

$$n^2 = (10^5)^2 = 10^{10}\text{ operações}$$

Como um juiz online executa na ordem de $10^8$ operações por segundo, qualquer solução quadrática ultrapassa o limite de $1{,}0\text{ s}$ e recebe **TLE (*Time Limit Exceeded*)**.

### 4.2. Estratégia ótima em Java (`int[]`)

Podemos resolver o problema diretamente sobre um único vetor primitivo `int[] dados` utilizando o **Quicksort *in-place*** com uma função de comparação customizada `comparar(int a, int b)` que encapsula toda a regra do problema:

1. **Verificação de paridade:**
   * Se `a` é par e `b` é ímpar $\rightarrow$ `a` vem antes (`return -1`).
   * Se `a` é ímpar e `b` é par $\rightarrow$ `b` vem antes (`return 1`).
2. **Mesma paridade:**
   * Se ambos são **pares** $\rightarrow$ ordem crescente (`Integer.compare(a, b)`).
   * Se ambos são **ímpares** $\rightarrow$ ordem decrescente (`Integer.compare(b, a)`).

> ![Pare e pense](https://img.shields.io/badge/Pare%20e%20pense-F59E0B?) Também seria possível separar os números em dois vetores (`pares[]` e `impares[]`) e chamar o Quicksort duas vezes?
>
> **Resposta:** Sim! Ambas as abordagens têm complexidade $O(n \log n)$. Porém, usar um único vetor `int[] dados` com a função `comparar(a, b)` evita alocar memória extra para vetores auxiliares e demonstra de forma elegante como o Quicksort se adapta a qualquer regra de ordenação sem alterar sua estrutura interna.

---

<br><br>

## 5. Proteções do Quicksort para cenários adversos de maratona

Em plataformas como o Beecrowd, casos de teste ocultos costumam explorar as fraquezas do Quicksort clássico:

| Cenário adverso (armadilha) | O que acontece no Quicksort básico (Lomuto com pivô em `fim`) | Como a nossa solução resolve |
| :--- | :--- | :--- |
| **Entrada já ordenada** (crescente ou decrescente) | Degrada para $\Theta(n^2)$ e pode lançar **`StackOverflowError`** na JVM por atingir profundidade $n = 100.000$ na pilha de chamadas. | **Mediana de três** na escolha do pivô + **eliminação de recursão de cauda** (sempre chama recursão para a menor partição e continua a maior num laço `while`, limitando a pilha a $O(\log n)$). |
| **Muitos números repetidos** (ex.: $100.000$ vezes o número `2`) | No particionamento de Lomuto simples, chaves iguais acumulam de um único lado e degradam o tempo para $\Theta(n^2)$. | **Particionamento em 3 vias (*3-Way Quicksort* / *Dutch National Flag*)**, que isola todas as chaves iguais ao pivô no bloco central `[limiteMenor .. limiteMaior]` e exclui todas elas das chamadas seguintes, resolvendo vetores com tudo igual em **$O(n)$**. |

---

<br><br>

## 6. Análise de complexidade da solução completa

| Etapa | Complexidade de Tempo | Espaço Auxiliar | Observação |
| :--- | :---: | :---: | :--- |
| Leitura da entrada (`BufferedReader`) | $O(n)$ | $O(n)$ | Um único vetor primitivo `int[n]`. |
| Ordenação (*3-Way Quicksort* + mediana de três) | $O(n \log n)$ esperado | $O(\log n)$ garantido | *In-place* no vetor `dados`; pilha limitada pela recursão na menor partição. |
| Montagem e impressão da saída (`StringBuilder`) | $O(n)$ | $O(n)$ | Concatena todos os valores em memória e imprime uma única vez. |
| **Total do algoritmo** | **$O(n \log n)$** | **$O(n)$** (entrada/saída) / **$O(\log n)$** (ordenador) | Executa confortavelmente abaixo de $0{,}2\text{ s}$ para $N = 10^5$. |

---

<br><br>

## 7. Referência de execução e testes

A implementação completa está disponível em [`Main.java`](../src/main/java/br/com/edl20262/aplicacoes/Main.java) e os casos de teste automatizados estão na pasta [`testes/`](../testes/).

```bash
javac src/main/java/br/com/edl20262/aplicacoes/Main.java -d bin
java -cp bin br.com.edl20262.aplicacoes.Main < testes/entrada_01.txt
```