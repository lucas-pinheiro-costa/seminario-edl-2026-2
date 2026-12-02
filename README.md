# Seminário avaliativo (Etapa 2) — Quicksort
Repositório para apresentação do seminário da disciplina de Estrutura de Dados Lineares, do curso de Tecnologia em Análise e Desenvolvimento de Sistemas do IFRN - Campus Natal Central, semestre 2026.2.

* **Grupo:** 02
* **Integrantes:**
  * `Leonardo Teixeira Martins`,
  * `Lucas Pinheiro da Costa`,
  * `Wellington Gomes Coutinho` e
  * `Wilson Melo de Aguiar Neto`
* **Tema abordado:** Métodos de ordenação - **Quicksort**
* **Data de apresentação:** 02/12/2026

<br>

> [!NOTE]
> Parte do conteúdo deste repositório foi gerada com o auxílio de Inteligência Artificial e devidamente revisada e validada pelos autores do projeto.

## Artefatos e documentação do projeto

1. **[Guia de estudo didático](docs/guia-de-estudo.md):** Explicação teórica acessível, analogias, rastreamento passo a passo, análise de complexidade assintótica e exemplos práticos em Java.
2. **[Situação-problema](docs/situacao-problema.md):** Descrição detalhada do desafio proposto, restrições de tempo/memória, casos de teste e justificativa da escolha estrutural.
3. **[Código-fonte da solução em Java](src/main/java/br/com/edl20262/aplicacoes/Main.java):** Implementação manual em Java (sem uso de estruturas prontas da Collections API para o núcleo do algoritmo).
4. **[Gerador de estresse](src/main/java/br/com/edl20262/aplicacoes/GeradorEstresse.java):** Utilitário para gerar entradas de até $200.000$ registros (aleatórias, já ordenadas e duplicadas em massa) e validar empiricamente o tempo de execução.
5. **[Slides da apresentação](<apresentacao/Apresentacao do seminario_Quicksort.pdf>):** Material visual utilizado na exposição oral (também disponível via [este link](https://docs.google.com/presentation/d/13tuvBXWqEwxnAKG7XXpLlxHEhTuM0FoU/edit?usp=sharing&ouid=109500898124532857736&rtpof=true&sd=true)).

<br>

## Estrutura do repositório

```text
.
├── README.md
├── .gitignore
├── pom.xml
├── apresentacao/
│   └── Apresentacao do seminario_Quicksort.pdf
├── docs/
│   ├── guia-de-estudo.md
│   └── situacao-problema.md
├── src/main/java/br/com/edl20262/aplicacoes/
│   ├── Main.java
│   └── GeradorEstresse.java
└── testes/
    ├── entrada_01.txt
    ├── saida_esperada_01.txt
    ├── entrada_02.txt
    ├── saida_esperada_02.txt
    ├── entrada_03_bordas.txt
    └── saida_esperada_03_bordas.txt
```

### Requisitos
- Java 11+
- Maven 3.9+

<br>

## Como executar localmente

Na raiz do repositório, compile as classes Java para o diretório `bin/` via terminal utilizando redirecionamento de entrada para validar os casos de teste:

Em Git Bash / Linux / macOS:

```bash
javac src/main/java/br/com/edl20262/aplicacoes/Main.java  src/main/java/br/com/edl20262/aplicacoes/GeradorEstresse.java -d bin
java -cp bin br.com.edl20262.aplicacoes.Main < testes/entrada_01.txt
```

No PowerShell:

```powershell
javac src/main/java/br/com/edl20262/aplicacoes/Main.java  src/main/java/br/com/edl20262/aplicacoes/GeradorEstresse.java -d bin
Get-Content testes/entrada_01.txt | java -cp bin br.com.edl20262.aplicacoes.Main
```


#### Gerar e cronometrar o teste de estresse ($N = 200.000$ já ordenado)

Gere uma entrada adversa (já ordenada ou com registros duplicados) e meça o tempo de execução:

Em Git Bash / Linux / macOS:

```bash
java -cp bin br.com.edl20262.aplicacoes.GeradorEstresse ordenado 200000 testes/estresse_ordenado.txt
time java -cp bin br.com.edl20262.aplicacoes.Main < testes/estresse_ordenado.txt > /dev/null
```

No PowerShell:

```powershell
java -cp bin br.com.edl20262.aplicacoes.GeradorEstresse ordenado 200000 testes/estresse_ordenado.txt
Measure-Command { Get-Content testes/estresse_ordenado.txt | java -cp bin br.com.edl20262.aplicacoes.Main > $null }
```

<br>

<!--
### Compilação limpa do projeto
```bash
mvn clean compile
```
<br>
-->

### Executar aplicações de demonstração
```bash
mvn -Pclasseprincipal compile exec:java
```

Também é possível executar qualquer aplicação informando a classe principal:
```bash
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.Main
```

<br><br>

## Referências

A fundamentação teórica e as análises de complexidade deste projeto baseiam-se nas obras clássicas de **Hoare (1961, 1962)**, **Cormen et al. (2012)**, **Sedgewick e Wayne (2011)**, **Goodrich, Tamassia e Goldwasser (2014)** e **Bentley (2000)**. A lista completa com DOIs, ISBNs e links oficiais está disponível no final do [Guia de estudo](docs/guia-de-estudo.md#8-referências-bibliográficas).
