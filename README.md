# Seminário avaliativo (Etapa 2) — Estrutura de Dados Lineares (IFRN - CNAT)
Repositório para apresentação do seminário da disciplina de Estrutura de Dados Lineares, do curso de Tecnologia e Análise Desenvolvimento de Sistemas, semestre 2026.2.

* **Grupo:** 03
* **Integrantes:** Leonardo Teixeira Martins, Lucas Pinheiro da Costa, Wellington Gomes Coutinho, Wilson Melo de Aguiar Neto
* **Tema abordado:** [A definir: Quicksort | MergeSort | Heapsort | Tabela Hash]
* **Data de apresentação:** 02/12/2026

## Artefatos do projeto

1. **[Guia de estudo didático](docs/guia-de-estudo.md):** Explicação teórica acessível, analogias, rastreamento passo a passo, análise de complexidade assintótica e exemplos práticos em Java.
2. **[Situação-problema](docs/situacao-problema.md):** Descrição detalhada do desafio proposto, restrições de tempo/memória, casos de teste e justificativa da escolha estrutural.
3. **[Código-fonte da solução](src/main/java/br/com/edl20262/aplicacoes/Main.java):** Implementação manual em Java (sem uso de estruturas prontas da Collections API para o núcleo do algoritmo).
4. **[Slides da apresentação](apresentacao/slides.pdf):** Material visual utilizado na exposição oral (também disponível via [importar link do Canva/Google Slides]).

<br>

## Estrutura inicial do projeto
Este projeto usa Maven para compilar e executar aplicações Java que demonstram estruturas de dados lineares implementadas do zero.

### Requisitos
- Java 11+
- Maven 3.9+

<br>

## Como executar localmente

Compile e execute via terminal utilizando redirecionamento de entrada para validar os casos de teste:

```bash
javac src/Main.java -d bin
java -cp bin Main < testes/entrada_01.in
```

### Compilação limpa do projeto
```bash
mvn clean compile
```

### Executar aplicações de demonstração
```bash
mvn -Pclasseprincipal compile exec:java
```

Também é possível executar qualquer aplicação informando a classe principal:
```bash
mvn compile exec:java -Dexec.mainClass=br.com.edl20262.aplicacoes.Main
```
