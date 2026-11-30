package br.com.edl20262.aplicacoes;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class GeradorEstresse {

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.out.println("Uso: java br.com.edl20262.aplicacoes.GeradorEstresse <aleatorio|ordenado|duplicado> <N> <arquivo_saida>");
            return;
        }

        String modo = args[0];
        int n = Integer.parseInt(args[1]);
        String arquivo = args[2];

        validarParametros(modo, n);

        Random gerador = new Random(42); // Semente fixa para repetir o mesmo teste

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo))) {
            escritor.write(Integer.toString(n));
            escritor.newLine();

            for (int i = 0; i < n; i++) {
                long inicio;
                long fim;

                if (modo.equals("ordenado")) {
                    // Entrada ja ordenada (pior caso para pivô fixo)
                    inicio = i * 10L;
                    fim = inicio + 5L;
                } else if (modo.equals("duplicado")) {
                    // Muitos registros iguais (pior caso para Lomuto simples)
                    inicio = 1000000L;
                    fim = 1000500L;
                } else {
                    // Cenario aleatorio com sobreposicoes variadas
                    inicio = Math.abs(gerador.nextLong()) % 10000000L;
                    fim = inicio + 1 + gerador.nextInt(500);
                }

                escritor.write(inicio + " " + fim);
                escritor.newLine();
            }
        }

        System.out.println("Arquivo gerado: " + arquivo + " (" + n + " intervalos, modo=" + modo + ")");
    }

    private static void validarParametros(String modo, int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
        if (!modo.equals("aleatorio") && !modo.equals("ordenado") && !modo.equals("duplicado")) {
            throw new IllegalArgumentException("Modo invalido: use aleatorio, ordenado ou duplicado.");
        }
    }
}