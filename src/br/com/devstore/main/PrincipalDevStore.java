package br.com.devstore.main;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Promocional;
import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;
import br.com.devstore.repository.PersistenciaArquivo;
import br.com.devstore.service.GerenciadorEstoque;
import br.com.devstore.service.OrdenadorEstoque;

import java.io.IOException;
import java.util.Scanner;

/**
 * Ponto de entrada do sistema DevStore.
 *
 * Aqui fica apenas a conversa com o usuário (perguntar e mostrar).
 * Regras de negócio ficam em model/service e o acesso a arquivo em repository.
 *
 * Robustez na entrada: todo número é lido como linha de texto e convertido
 * dentro de try-catch (lerInt / lerDouble). Digitar "abc" onde se espera
 * um número gera um aviso e uma nova pergunta, nunca o encerramento do
 * programa por NumberFormatException ou InputMismatchException.
 */
public class PrincipalDevStore {

    private static final int CORREDORES = 5;
    private static final int PRATELEIRAS = 4;

    private static final Scanner teclado = new Scanner(System.in);
    private static final GerenciadorEstoque estoque = new GerenciadorEstoque(CORREDORES, PRATELEIRAS);
    private static final PersistenciaArquivo arquivo = new PersistenciaArquivo();

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("   DEVSTORE - Gestão de Estoque e Vendas");
        System.out.println("=============================================");

        inicializarEstoque();

        int escolha;
        do {
            mostrarMenu();
            escolha = lerInt("Escolha uma opção: ");

            // Última barreira: um erro inesperado é exibido e o menu continua ativo.
            try {
                executarOpcao(escolha);
            } catch (RuntimeException e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        } while (escolha != 0);

        gravarEstoque();
        System.out.println("Até logo!");
    }

    private static void executarOpcao(int escolha) {
        switch (escolha) {
            case 1:  cadastrarProduto();                     break;
            case 2:  listarProdutos();                       break;
            case 3:  buscarProduto();                        break;
            case 4:  removerProduto();                       break;
            case 5:  venderProduto();                        break;
            case 6:  aplicarCupom();                         break;
            case 7:  ordenarPorPreco();                      break;
            case 8:  ordenarPorNome();                       break;
            case 9:  alocarNoGalpao();                       break;
            case 10: estoque.getGalpao().exibirMapaGalpao(); break;
            case 11: relatorioPolimorfico();                 break;
            case 12: gravarEstoque();                        break;
            case 0:                                          break;
            default: System.out.println("Opção inválida!");
        }
    }

    private static void mostrarMenu() {
        String[] itens = {
                " 1 - Cadastrar produto",
                " 2 - Listar produtos",
                " 3 - Buscar produto por código",
                " 4 - Remover produto",
                " 5 - Vender produto (gera nota fiscal)",
                " 6 - Aplicar cupom de desconto",
                " 7 - Ordenar por preço (Bubble Sort)",
                " 8 - Ordenar por nome (Selection Sort)",
                " 9 - Alocar produto no galpão",
                "10 - Exibir mapa do galpão",
                "11 - Relatório polimórfico",
                "12 - Salvar dados em arquivo",
                " 0 - Sair (salva automaticamente)"
        };
        System.out.println("\n----------------- MENU -----------------");
        for (String item : itens) {
            System.out.println(item);
        }
        System.out.println("----------------------------------------");
    }

    // ================= Inicialização e arquivo =================

    private static void inicializarEstoque() {
        try {
            if (arquivo.arquivoExiste()) {
                int lidos = arquivo.carregar(estoque);
                System.out.println(lidos + " produto(s) carregado(s) de " + arquivo.getArquivo().getPath());
            } else {
                System.out.println("Arquivo de dados não encontrado. Carregando produtos de exemplo...");
                cadastrarExemplos();
            }
        } catch (IOException e) {
            System.out.println("Não foi possível ler o arquivo de dados: " + e.getMessage());
        }
    }

    private static void cadastrarExemplos() {
        try {
            estoque.cadastrarProduto(new Eletronico(101, "Smartphone Galaxy X", 2500.00, 10, 12, "BIVOLT"));
            estoque.cadastrarProduto(new Eletronico(102, "Notebook Pro 15", 5200.00, 5, 24, "BIVOLT"));
            estoque.cadastrarProduto(new Eletronico(103, "Air Fryer 4L", 450.00, 20, 12, "220V"));
            estoque.cadastrarProduto(new Vestuario(201, "Camiseta Dev Java", 79.90, 50, "M", "Preta", "Algodão", 10));
            estoque.cadastrarProduto(new Vestuario(202, "Jaqueta Jeans", 239.90, 8, "G", "Azul", "Jeans", 0));
            estoque.cadastrarProduto(new Vestuario(203, "Bermuda Moletom", 119.90, 15, "P", "Cinza", "Moletom", 20));

            estoque.alocarNoGalpao(101, 0, 0);
            estoque.alocarNoGalpao(102, 0, 1);
            estoque.alocarNoGalpao(201, 2, 3);
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro ao carregar exemplos: " + e.getMessage());
        }
    }

    private static void gravarEstoque() {
        try {
            int gravados = arquivo.salvar(estoque);
            System.out.println(gravados + " produto(s) salvo(s) em " + arquivo.getArquivo().getPath());
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo: " + e.getMessage());
        }
    }

    // ================= Opções do menu =================

    private static void cadastrarProduto() {
        System.out.println("\n--- Cadastro de Produto ---");
        int tipo = lerInt("Tipo (1 - Eletrônico | 2 - Vestuário): ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido.");
            return;
        }

        int codigo = lerInt("Código: ");

        /*
         * Dois erros possíveis daqui em diante:
         *  - CodigoInvalidoException, quando o código é zero/negativo ou já existe
         *    (conferido logo, antes de pedir os demais dados);
         *  - IllegalArgumentException, vinda dos setters quando outro dado é inválido.
         */
        try {
            estoque.validarCodigoParaCadastro(codigo);

            String nome = lerTexto("Nome: ");
            double preco = lerDouble("Preço base (R$): ");
            int quantidade = lerInt("Quantidade em estoque: ");

            Produto novo = (tipo == 1)
                    ? lerEletronico(codigo, nome, preco, quantidade)
                    : lerVestuario(codigo, nome, preco, quantidade);

            estoque.cadastrarProduto(novo);
            System.out.println("Produto cadastrado com sucesso!");
            System.out.println(novo);
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static Eletronico lerEletronico(int codigo, String nome, double preco, int quantidade) {
        int garantia = lerInt("Garantia (meses, 0 a 60): ");
        String voltagem = lerTexto("Voltagem (110V / 220V / BIVOLT): ");
        return new Eletronico(codigo, nome, preco, quantidade, garantia, voltagem);
    }

    private static Vestuario lerVestuario(int codigo, String nome, double preco, int quantidade) {
        String tamanho = lerTexto("Tamanho (PP / P / M / G / GG): ");
        String cor = lerTexto("Cor: ");
        String material = lerTexto("Material: ");
        double desconto = lerDouble("Desconto promocional (%, 0 a 70): ");
        return new Vestuario(codigo, nome, preco, quantidade, tamanho, cor, material, desconto);
    }

    private static void listarProdutos() {
        int total = estoque.getQuantidadeProdutos();
        System.out.println("\n--- Estoque (" + total + " produto(s)) ---");
        if (total == 0) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (Produto produto : estoque.getProdutos()) {
            System.out.println(produto + descreverLocal(produto));
        }
        System.out.printf("Valor total do estoque: R$ %.2f%n", estoque.calcularValorTotalEstoque());
    }

    private static void buscarProduto() {
        int codigo = lerInt("Código do produto: ");
        try {
            Produto produto = estoque.buscarProdutoPorCodigo(codigo);
            System.out.println("Encontrado: " + produto + descreverLocal(produto));
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void removerProduto() {
        int codigo = lerInt("Código do produto a remover: ");
        try {
            Produto removido = estoque.removerProdutoPorCodigo(codigo);
            System.out.println("Removido: " + removido.getNome());
            System.out.println("Produtos restantes: " + estoque.getQuantidadeProdutos());
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void venderProduto() {
        int codigo = lerInt("Código do produto: ");
        int unidades = lerInt("Quantidade: ");
        try {
            double totalVenda = estoque.venderProduto(codigo, unidades);
            Produto produto = estoque.buscarProdutoPorCodigo(codigo);
            System.out.println(produto.gerarNotaFiscal());
            System.out.printf("Quantidade: %d | TOTAL DA VENDA: R$ %.2f%n", unidades, totalVenda);
            System.out.println("Restam " + produto.getQuantidade() + " unidade(s) em estoque.");
        } catch (CodigoInvalidoException | EstoqueEsgotadoException | IllegalArgumentException e) {
            System.out.println("Venda não realizada: " + e.getMessage());
        }
    }

    /**
     * Interface usada como tipo: "instanceof Promocional" verifica se o
     * objeto real cumpre o contrato; só então fazemos o cast e chamamos
     * o método. Eletrônicos não aceitam cupom.
     */
    private static void aplicarCupom() {
        int codigo = lerInt("Código do produto: ");
        try {
            Produto produto = estoque.buscarProdutoPorCodigo(codigo);
            if (!(produto instanceof Promocional)) {
                System.out.println("O produto '" + produto.getNome() + "' (" + produto.getTipo()
                        + ") não aceita cupom de desconto.");
                return;
            }

            double precoAnterior = produto.calcularPrecoFinal();
            double percentual = lerDouble("Percentual do cupom (%): ");
            ((Promocional) produto).aplicarCupomDesconto(percentual);

            System.out.printf("Cupom aplicado! Preço: R$ %.2f -> R$ %.2f%n",
                    precoAnterior, produto.calcularPrecoFinal());

            if (produto instanceof Vestuario
                    && ((Vestuario) produto).getDescontoPromocional() >= Promocional.DESCONTO_MAXIMO) {
                System.out.println("(Desconto limitado ao máximo de " + Promocional.DESCONTO_MAXIMO + "%)");
            }
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Cupom inválido: " + e.getMessage());
        }
    }

    private static void ordenarPorPreco() {
        OrdenadorEstoque.imprimirVetor("ANTES (ordem atual)", estoque.getProdutosComoVetor());
        estoque.ordenarPorPreco();
        OrdenadorEstoque.imprimirVetor("DEPOIS (Bubble Sort por preço final)", estoque.getProdutosComoVetor());
    }

    private static void ordenarPorNome() {
        OrdenadorEstoque.imprimirVetor("ANTES (ordem atual)", estoque.getProdutosComoVetor());
        estoque.ordenarPorNome();
        OrdenadorEstoque.imprimirVetor("DEPOIS (Selection Sort por nome)", estoque.getProdutosComoVetor());
    }

    /** O usuário conta corredores e prateleiras a partir de 1; internamente subtraímos 1. */
    private static void alocarNoGalpao() {
        estoque.getGalpao().exibirMapaGalpao();
        int codigo = lerInt("\nCódigo do produto: ");
        int corredor = lerInt("Corredor (1 a " + CORREDORES + "): ") - 1;
        int prateleira = lerInt("Prateleira (1 a " + PRATELEIRAS + "): ") - 1;
        try {
            if (estoque.alocarNoGalpao(codigo, corredor, prateleira)) {
                System.out.println("Produto alocado com sucesso!");
            } else {
                System.out.println("Posição já OCUPADA por outro produto. Escolha outra.");
            }
        } catch (CodigoInvalidoException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /**
     * Demonstra polimorfismo dinâmico, instanceof e downcasting:
     *
     * 1) O vetor é Produto[], mas cada posição guarda um Eletronico ou um Vestuario.
     * 2) calcularPrecoFinal() é chamado igual para todos; a JVM executa a versão
     *    da classe real de cada objeto.
     * 3) Métodos próprios das subclasses não existem em Produto. Para usá-los é
     *    preciso o downcasting, feito só depois de conferir com instanceof,
     *    porque um cast errado lançaria ClassCastException.
     */
    private static void relatorioPolimorfico() {
        Produto[] itens = estoque.getProdutosComoVetor();
        System.out.println("\n========== RELATÓRIO POLIMÓRFICO ==========");
        if (itens.length == 0) {
            System.out.println("(estoque vazio)");
            return;
        }

        int qtdEletronicos = 0;
        int qtdVestuarios = 0;
        for (Produto item : itens) {
            System.out.printf("%n#%d %s%n", item.getCodigo(), item.getNome());
            System.out.printf("  Classe real em execução: %s%n", item.getClass().getSimpleName());
            System.out.printf("  Preço base R$ %.2f -> preço final R$ %.2f%n",
                    item.getPrecoBase(), item.calcularPrecoFinal()); // chamada polimórfica

            if (item instanceof Eletronico) {
                Eletronico eletronico = (Eletronico) item;
                qtdEletronicos++;
                System.out.printf("  Voltagem: %s | Garantia: %d meses%s%n",
                        eletronico.getVoltagem(), eletronico.getGarantiaMeses(),
                        eletronico.possuiGarantiaEstendida() ? " (estendida)" : "");
            } else if (item instanceof Vestuario) {
                Vestuario roupa = (Vestuario) item;
                qtdVestuarios++;
                String situacao = roupa.isEmPromocao()
                        ? "EM PROMOÇÃO (" + roupa.getDescontoPromocional() + "%)"
                        : "sem promoção";
                System.out.printf("  Tamanho: %s | Cor: %s | Material: %s | %s%n",
                        roupa.getTamanho(), roupa.getCor(), roupa.getMaterial(), situacao);
            }
        }
        System.out.printf("%nTotal: %d eletrônico(s) e %d vestuário(s).%n", qtdEletronicos, qtdVestuarios);
        System.out.printf("Valor total do estoque: R$ %.2f%n", estoque.calcularValorTotalEstoque());
    }

    private static String descreverLocal(Produto produto) {
        int[] posicao = estoque.localizarNoGalpao(produto.getCodigo());
        if (posicao == null) {
            return " | Galpão: -";
        }
        return String.format(" | Galpão: C%d-P%d", posicao[0] + 1, posicao[1] + 1);
    }

    // ================= Leitura segura do teclado =================

    /**
     * Lê uma linha. Se a entrada for encerrada (Ctrl+D / Ctrl+Z),
     * hasNextLine() devolve false: salvamos e saímos com elegância, em vez
     * de deixar estourar NoSuchElementException.
     */
    private static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        if (!teclado.hasNextLine()) {
            System.out.println("\nEntrada encerrada.");
            gravarEstoque();
            System.exit(0);
        }
        // Remove BOM invisível (U+FEFF) que alguns terminais inserem, e espaços nas pontas.
        return teclado.nextLine().replace("\uFEFF", "").trim();
    }

    /**
     * nextInt() deixaria o texto inválido preso no Scanner e causaria um
     * laço infinito de erros. Ler a linha inteira e converter com
     * Integer.parseInt dentro do try-catch evita isso.
     */
    private static int lerInt(String pergunta) {
        while (true) {
            String resposta = lerTexto(pergunta);
            try {
                return Integer.parseInt(resposta);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido! Digite um número inteiro.");
            }
        }
    }

    /** Aceita vírgula ou ponto como separador decimal (19,90 ou 19.90). */
    private static double lerDouble(String pergunta) {
        while (true) {
            String resposta = lerTexto(pergunta).replace(',', '.');
            try {
                return Double.parseDouble(resposta);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido! Digite um número (ex.: 19,90).");
            }
        }
    }
}
