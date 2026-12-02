package br.com.edl20262.aplicacoes;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    public static void main(String[] args) throws IOException {
        LeitorRapido leitor = new LeitorRapido();
        String primeiro = leitor.proximoTexto();
        if (primeiro == null) return;

        int n = Integer.parseInt(primeiro);
        if (n <= 0) return;

        int[] dados = new int[n];
        for (int i = 0; i < n; i++) {
            dados[i] = leitor.proximoInt();
        }
        
        ordenar(dados, 0, n - 1);

        StringBuilder saida = new StringBuilder();
        for (int i = 0; i < n; i++) {
            saida.append(dados[i]).append('\n');
        }

        System.out.print(saida);
    }

    // Quicksort em 3 vias com mediana de tres e pilha limitada a O(log n)
    private static void ordenar(int[] dados, int inicio, int fim) {
        while (inicio < fim) {
            int meio = inicio + (fim - inicio) / 2;

            // Mediana de tres entre inicio, meio e fim
            if (comparar(dados[meio], dados[inicio]) < 0) trocar(dados, inicio, meio);
            if (comparar(dados[fim], dados[inicio]) < 0) trocar(dados, inicio, fim);
            if (comparar(dados[fim], dados[meio]) < 0) trocar(dados, meio, fim);

            // Move a mediana para o inicio para servir como pivo
            trocar(dados, inicio, meio);
            int pivo = dados[inicio];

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

            // Chama recursao apenas na menor particao e continua a maior no laco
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

    // Regra Beecrowd 1259: pares (crescente) antes de impares (decrescente)
    private static int comparar(int a, int b) {
        boolean aPar = (a % 2 == 0);
        boolean bPar = (b % 2 == 0);

        if (aPar && !bPar) return -1;
        if (!aPar && bPar) return 1;
        if (aPar) return Integer.compare(a, b);
        return Integer.compare(b, a);
    }

    private static void trocar(int[] dados, int a, int b) {
        int aux = dados[a];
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

        int proximoInt() throws IOException {
            return Integer.parseInt(proximoTexto());
        }
    }
}
