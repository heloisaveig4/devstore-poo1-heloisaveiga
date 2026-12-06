package br.com.devstore.service;

import br.com.devstore.model.Produto;

/**
 * Mapa físico do galpão, representado por uma matriz 2D de Produto.
 *
 *   linha  = corredor   -> grade[corredor]
 *   coluna = prateleira -> grade[corredor][prateleira]
 *
 * Célula null = posição livre; célula com Produto = posição ocupada.
 *
 * Internamente os índices começam em 0. Para o usuário a contagem começa
 * em 1, e a conversão (+1 / -1) acontece só na exibição e no menu.
 */
public class GalpaoEstoque {

    public static final String LIVRE = "[LIVRE]";
    public static final String OCUPADO = "[OCUPADO]";

    private final Produto[][] grade;

    public GalpaoEstoque(int corredores, int prateleiras) {
        if (corredores <= 0 || prateleiras <= 0) {
            throw new IllegalArgumentException("O galpão precisa ter ao menos 1 corredor e 1 prateleira.");
        }
        this.grade = new Produto[corredores][prateleiras]; // tudo começa null (livre)
    }

    public int getQtdCorredores() {
        return grade.length;
    }

    public int getQtdPrateleiras() {
        return grade[0].length;
    }

    private void validarPosicao(int corredor, int prateleira) {
        boolean corredorOk = corredor >= 0 && corredor < getQtdCorredores();
        boolean prateleiraOk = prateleira >= 0 && prateleira < getQtdPrateleiras();
        if (!corredorOk || !prateleiraOk) {
            throw new IllegalArgumentException(String.format(
                    "Posição inexistente. Corredores: 1 a %d | Prateleiras: 1 a %d.",
                    getQtdCorredores(), getQtdPrateleiras()));
        }
    }

    /**
     * Coloca o produto na posição indicada (índices base 0).
     *
     * @return true se ficou alocado; false se a posição pertence a outro produto
     */
    public boolean alocarProduto(Produto produto, int corredor, int prateleira) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto nulo.");
        }
        validarPosicao(corredor, prateleira);

        Produto atual = grade[corredor][prateleira];
        if (atual == produto) {
            return true;
        }
        if (atual != null) {
            return false;
        }

        // Um produto ocupa um lugar só: se já estava em outra posição, ela é liberada.
        liberarProduto(produto.getCodigo());
        grade[corredor][prateleira] = produto;
        return true;
    }

    /**
     * Varre a matriz com dois laços (corredores por fora, prateleiras por dentro).
     *
     * @return {corredor, prateleira} em base 0, ou null se o produto não estiver no galpão
     */
    public int[] localizarProduto(int codigo) {
        for (int corredor = 0; corredor < grade.length; corredor++) {
            for (int prateleira = 0; prateleira < grade[corredor].length; prateleira++) {
                Produto celula = grade[corredor][prateleira];
                if (celula != null && celula.getCodigo() == codigo) {
                    return new int[]{corredor, prateleira};
                }
            }
        }
        return null;
    }

    /** Tira o produto do galpão (por exemplo, quando ele é removido do estoque). */
    public boolean liberarProduto(int codigo) {
        int[] posicao = localizarProduto(codigo);
        if (posicao == null) {
            return false;
        }
        grade[posicao[0]][posicao[1]] = null;
        return true;
    }

    public int contarPosicoesLivres() {
        int livres = 0;
        for (Produto[] linha : grade) {
            for (Produto celula : linha) {
                if (celula == null) {
                    livres++;
                }
            }
        }
        return livres;
    }

    /** Desenha o mapa do galpão no console. */
    public void exibirMapaGalpao() {
        System.out.println("\n================ MAPA DO GALPÃO ================");

        StringBuilder cabecalho = new StringBuilder("            ");
        for (int prat = 0; prat < getQtdPrateleiras(); prat++) {
            cabecalho.append(String.format("%-11s", "Prat. " + (prat + 1)));
        }
        System.out.println(cabecalho);

        for (int cor = 0; cor < grade.length; cor++) {
            StringBuilder linha = new StringBuilder(String.format("Corredor %-2d ", cor + 1));
            for (Produto celula : grade[cor]) {
                linha.append(String.format("%-11s", celula == null ? LIVRE : OCUPADO));
            }
            System.out.println(linha);
        }

        System.out.println("\nPosições ocupadas:");
        int ocupadas = 0;
        for (int cor = 0; cor < grade.length; cor++) {
            for (int prat = 0; prat < grade[cor].length; prat++) {
                Produto celula = grade[cor][prat];
                if (celula != null) {
                    ocupadas++;
                    System.out.printf("  C%d-P%d -> #%d %s%n", cor + 1, prat + 1,
                            celula.getCodigo(), celula.getNome());
                }
            }
        }
        if (ocupadas == 0) {
            System.out.println("  (nenhuma)");
        }
        System.out.printf("Livres: %d de %d posições.%n", contarPosicoesLivres(),
                getQtdCorredores() * getQtdPrateleiras());
    }
}
