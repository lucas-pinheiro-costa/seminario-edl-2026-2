package br.com.edl20262.aplicacoes;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    private static class Intervalo {
        long inicio;
        long fim;

        Intervalo(long inicio, long fim) {
            this.inicio = inicio;
            this.fim = fim;
        }
    }

    public static void main(String[] args) throws IOException {
        LeitorRapido leitor = new LeitorRapido();
        String primeiroToken = leitor.proximoTexto();
        if (primeiroToken == null) return;

        int n = Integer.parseInt(primeiroToken);
        if (n <= 0) return;

        Intervalo[] dados = new Intervalo[n];
        for (int i = 0; i < n; i++) {
            long inicio = leitor.proximoLong();
            long fim = leitor.proximoLong();
            dados[i] = new Intervalo(inicio, fim);
        }

        // Fase 1: ordena os intervalos por inicio e desempata por fim
        ordenar(dados, 0, n - 1);

        // Fase 2: funde intervalos sobrepostos ou adjacentes no proprio vetor
        int totalJanelas = consolidar(dados, n);

        long tempoTotal = 0;
        long maiorJanela = 0;
        StringBuilder corpo = new StringBuilder();

        for (int i = 0; i < totalJanelas; i++) {
            long duracao = dados[i].fim - dados[i].inicio;
            tempoTotal += duracao;
            if (duracao > maiorJanela) maiorJanela = duracao;
            corpo.append(dados[i].inicio).append(' ').append(dados[i].fim).append('\n');
        }

        StringBuilder saida = new StringBuilder();
        saida.append(totalJanelas).append(' ')
             .append(tempoTotal).append(' ')
             .append(maiorJanela).append('\n')
             .append(corpo);

        System.out.print(saida);
    }

    // Quicksort em 3 vias com mediana de tres e pilha limitada a O(log n)
    private static void ordenar(Intervalo[] dados, int inicio, int fim) {
        while (inicio < fim) {
            int meio = inicio + (fim - inicio) / 2;

            // Mediana de tres entre inicio, meio e fim
            if (comparar(dados[meio], dados[inicio]) < 0) trocar(dados, inicio, meio);
            if (comparar(dados[fim], dados[inicio]) < 0) trocar(dados, inicio, fim);
            if (comparar(dados[fim], dados[meio]) < 0) trocar(dados, meio, fim);

            // Move a mediana para o inicio para servir como pivo
            trocar(dados, inicio, meio);
            Intervalo pivo = dados[inicio];

            // Particiona em tres regioes: menores | iguais | maiores
            int limiteMenor = inicio;
            int atual = inicio + 1;
            int limiteMaior = fim;

            while (atual <= limiteMaior) {
                int resultado = comparar(dados[atual], pivo);
                if (resultado < 0) {
                    trocar(dados, limiteMenor, atual);
                    limiteMenor++;
                    atual++;
                } else if (resultado > 0) {
                    trocar(dados, atual, limiteMaior);
                    limiteMaior--;
                } else {
                    atual++;
                }
            }

            // Chama recursão apenas na menor partição e continua a maior no laço
            int tamanhoEsquerda = limiteMenor - inicio;
            int tamanhoDireita = fim - limiteMaior;

            if (tamanhoEsquerda < tamanhoDireita) {
                ordenar(dados, inicio, limiteMenor - 1);
                inicio = limiteMaior + 1;
            } else {
                ordenar(dados, limiteMaior + 1, fim);
                fim = limiteMenor - 1;
            }
        }
    }

    private static int consolidar(Intervalo[] dados, int n) {
        int ultimo = 0;
        for (int i = 1; i < n; i++) {
            if (dados[i].inicio <= dados[ultimo].fim) {
                if (dados[i].fim > dados[ultimo].fim) {
                    dados[ultimo].fim = dados[i].fim;
                }
            } else {
                ultimo++;
                dados[ultimo] = dados[i];
            }
        }
        return ultimo + 1;
    }

    private static int comparar(Intervalo a, Intervalo b) {
        int resultado = Long.compare(a.inicio, b.inicio);
        if (resultado != 0) return resultado;
        return Long.compare(a.fim, b.fim);
    }

    private static void trocar(Intervalo[] dados, int a, int b) {
        Intervalo aux = dados[a];
        dados[a] = dados[b];
        dados[b] = aux;
    }

    private static class LeitorRapido {
        private final BufferedReader entrada =
            new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer linhaAtual;

        String proximoTexto() throws IOException {
            while (linhaAtual == null || !linhaAtual.hasMoreTokens()) {
                String linha = entrada.readLine();
                if (linha == null) return null;
                linhaAtual = new StringTokenizer(linha);
            }
            return linhaAtual.nextToken();
        }

        long proximoLong() throws IOException {
            return Long.parseLong(proximoTexto());
        }
    }
}