package br.com.devstore.service;

import br.com.devstore.model.Produto;

/**
 * Algoritmos de ordenação clássicos aplicados a um vetor de Produto.
 * Classe utilitária: só tem métodos estáticos, por isso é final e o
 * construtor é privado.
 */
public final class OrdenadorEstoque {

    private OrdenadorEstoque() {
    }

    /**
     * BUBBLE SORT por preço final, do menor para o maior.
     *
     * Em cada passada os vizinhos fora de ordem são trocados, e o maior
     * valor restante "sobe" até o fim; por isso a região final do vetor
     * vai ficando fixa e o limite do laço interno diminui. Se uma passada
     * termina sem nenhuma troca, o vetor já está ordenado e o processo para.
     *
     * Como calcularPrecoFinal() é polimórfico, cada tipo entra na
     * comparação com o seu próprio preço (imposto ou desconto incluídos).
     */
    public static void ordenarEstoquePorPreco(Produto[] vetor) {
        if (vetor == null) {
            return;
        }
        int limite = vetor.length - 1;
        boolean houveTroca = true;
        while (houveTroca && limite > 0) {
            houveTroca = false;
            for (int j = 0; j < limite; j++) {
                if (vetor[j].calcularPrecoFinal() > vetor[j + 1].calcularPrecoFinal()) {
                    trocar(vetor, j, j + 1);
                    houveTroca = true;
                }
            }
            limite--;
        }
    }

    /**
     * SELECTION SORT por nome, em ordem alfabética.
     *
     * Para cada posição i, localiza o menor nome entre i e o fim do vetor
     * e o leva para i com uma única troca (no máximo n-1 trocas no total).
     *
     * compareToIgnoreCase retorna negativo se o primeiro nome vem antes,
     * zero se são iguais (sem diferenciar maiúsculas) e positivo se vem depois.
     */
    public static void ordenarEstoquePorNome(Produto[] vetor) {
        if (vetor == null) {
            return;
        }
        for (int i = 0; i < vetor.length - 1; i++) {
            int posMenor = i;
            for (int j = i + 1; j < vetor.length; j++) {
                String candidato = vetor[j].getNome();
                String menorAtual = vetor[posMenor].getNome();
                if (candidato.compareToIgnoreCase(menorAtual) < 0) {
                    posMenor = j;
                }
            }
            if (posMenor != i) {
                trocar(vetor, i, posMenor);
            }
        }
    }

    /** Imprime o vetor com um título; serve para mostrar o "antes" e o "depois". */
    public static void imprimirVetor(String titulo, Produto[] vetor) {
        System.out.println("\n--- " + titulo + " ---");
        if (vetor == null || vetor.length == 0) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (int i = 0; i < vetor.length; i++) {
            System.out.printf("[%d] %s%n", i, vetor[i]);
        }
    }

    private static void trocar(Produto[] vetor, int a, int b) {
        Produto temporario = vetor[a];
        vetor[a] = vetor[b];
        vetor[b] = temporario;
    }
}
