package br.com.devstore.repository;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;
import br.com.devstore.service.GerenciadorEstoque;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Grava e lê o estoque em "dados/estoque_devstore.txt".
 *
 * Formato: uma linha por produto, campos separados por ";".
 *   ELETRONICO;codigo;nome;precoBase;quantidade;garantiaMeses;voltagem;corredor;prateleira
 *   VESTUARIO;codigo;nome;precoBase;quantidade;tamanho;cor;material;desconto;corredor;prateleira
 *
 * Arquivos antigos de VESTUARIO, sem o campo cor (10 campos), continuam sendo lidos;
 * nesse caso a cor fica como "Não informada".
 *
 * corredor e prateleira valem -1 quando o produto não está no galpão.
 * Linhas vazias ou iniciadas por "#" são ignoradas na leitura.
 */
public class PersistenciaArquivo {

    public static final String CAMINHO_PADRAO = "dados" + File.separator + "estoque_devstore.txt";
    private static final String SEPARADOR = ";";

    private final File arquivo;

    public PersistenciaArquivo() {
        this(CAMINHO_PADRAO);
    }

    public PersistenciaArquivo(String caminho) {
        this.arquivo = new File(caminho);
    }

    public File getArquivo() {
        return arquivo;
    }

    public boolean arquivoExiste() {
        return arquivo.exists();
    }

    // ------------------------- Gravação -------------------------

    /**
     * Sobrescreve o arquivo com todo o estoque.
     *
     * O try-with-resources fecha o escritor sozinho ao fim do bloco, mesmo
     * que ocorra uma exceção, o que também descarrega o buffer no disco.
     * A codificação UTF-8 é explícita para os acentos serem gravados da
     * mesma forma em qualquer sistema operacional.
     *
     * @return quantos produtos foram gravados
     */
    public int salvar(GerenciadorEstoque gerenciador) throws IOException {
        garantirPasta();

        int total = 0;
        try (BufferedWriter saida = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {

            saida.write("# DevStore - arquivo de estoque (não edite com o sistema aberto)");
            saida.newLine();

            for (Produto produto : gerenciador.getProdutos()) {
                int[] posicao = gerenciador.localizarNoGalpao(produto.getCodigo());
                saida.write(montarLinha(produto, posicao));
                saida.newLine();
                total++;
            }
        }
        return total;
    }

    private void garantirPasta() throws IOException {
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }
    }

    private String montarLinha(Produto produto, int[] posicao) {
        int corredor = (posicao == null) ? -1 : posicao[0];
        int prateleira = (posicao == null) ? -1 : posicao[1];

        StringBuilder linha = new StringBuilder();
        // String.valueOf(double) sempre usa ponto decimal, então a leitura
        // com Double.parseDouble funciona em qualquer configuração regional.
        linha.append(produto.getTipo()).append(SEPARADOR)
             .append(produto.getCodigo()).append(SEPARADOR)
             .append(sanear(produto.getNome())).append(SEPARADOR)
             .append(String.valueOf(produto.getPrecoBase())).append(SEPARADOR)
             .append(produto.getQuantidade()).append(SEPARADOR);

        // instanceof + downcasting para alcançar os campos de cada subclasse.
        if (produto instanceof Eletronico) {
            Eletronico eletronico = (Eletronico) produto;
            linha.append(eletronico.getGarantiaMeses()).append(SEPARADOR)
                 .append(eletronico.getVoltagem()).append(SEPARADOR);
        } else if (produto instanceof Vestuario) {
            Vestuario roupa = (Vestuario) produto;
            linha.append(roupa.getTamanho()).append(SEPARADOR)
                 .append(sanear(roupa.getCor())).append(SEPARADOR)
                 .append(sanear(roupa.getMaterial())).append(SEPARADOR)
                 .append(String.valueOf(roupa.getDescontoPromocional())).append(SEPARADOR);
        }

        return linha.append(corredor).append(SEPARADOR).append(prateleira).toString();
    }

    /** Um ";" ou quebra de linha dentro de um texto corromperia o formato do arquivo. */
    private String sanear(String texto) {
        return texto.replace(SEPARADOR, ",").replace("\n", " ").replace("\r", " ");
    }

    // ------------------------- Leitura -------------------------

    /**
     * Lê o arquivo e recria os produtos dentro do gerenciador.
     * Uma linha defeituosa não interrompe a leitura: ela é descartada com
     * um aviso e o processamento segue para a próxima.
     *
     * @return quantos produtos foram carregados (0 se o arquivo não existir)
     */
    public int carregar(GerenciadorEstoque gerenciador) throws IOException {
        if (!arquivo.exists()) {
            return 0;
        }

        int carregados = 0;
        int numeroLinha = 0;
        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {

            String texto;
            while ((texto = entrada.readLine()) != null) {
                numeroLinha++;
                texto = texto.trim();
                if (texto.isEmpty() || texto.startsWith("#")) {
                    continue;
                }
                try {
                    interpretarLinha(texto, gerenciador);
                    carregados++;
                } catch (IllegalArgumentException | CodigoInvalidoException e) {
                    // NumberFormatException já está coberta: é subclasse de IllegalArgumentException.
                    System.out.printf("Aviso: linha %d do arquivo ignorada (%s)%n",
                            numeroLinha, e.getMessage());
                }
            }
        }
        return carregados;
    }

    private void interpretarLinha(String linha, GerenciadorEstoque gerenciador)
            throws CodigoInvalidoException {
        // O limite -1 preserva campos vazios no fim da linha.
        String[] campo = linha.split(SEPARADOR, -1);
        String tipo = campo[0].trim().toUpperCase();

        Produto produto;
        int indicePosicao;

        switch (tipo) {
            case "ELETRONICO":
                exigirCampos(campo, 9);
                produto = new Eletronico(
                        Integer.parseInt(campo[1].trim()),
                        campo[2],
                        Double.parseDouble(campo[3].trim()),
                        Integer.parseInt(campo[4].trim()),
                        Integer.parseInt(campo[5].trim()),
                        campo[6]);
                indicePosicao = 7;
                break;
            case "VESTUARIO":
                boolean comCor = (campo.length == 11);
                if (!comCor) {
                    exigirCampos(campo, 10); // formato antigo, sem a cor
                }
                int deslocamento = comCor ? 1 : 0;
                produto = new Vestuario(
                        Integer.parseInt(campo[1].trim()),
                        campo[2],
                        Double.parseDouble(campo[3].trim()),
                        Integer.parseInt(campo[4].trim()),
                        campo[5],
                        comCor ? campo[6] : "Não informada",
                        campo[6 + deslocamento],
                        Double.parseDouble(campo[7 + deslocamento].trim()));
                indicePosicao = 8 + deslocamento;
                break;
            default:
                throw new IllegalArgumentException("tipo desconhecido: " + campo[0]);
        }

        // Tudo é convertido antes de cadastrar, para não entrar produto pela metade.
        int corredor = Integer.parseInt(campo[indicePosicao].trim());
        int prateleira = Integer.parseInt(campo[indicePosicao + 1].trim());

        gerenciador.cadastrarProduto(produto);
        restaurarPosicao(gerenciador, produto, corredor, prateleira);
    }

    private void restaurarPosicao(GerenciadorEstoque gerenciador, Produto produto,
                                  int corredor, int prateleira) throws CodigoInvalidoException {
        if (corredor < 0 || prateleira < 0) {
            return; // produto sem posição no galpão
        }
        try {
            boolean alocou = gerenciador.alocarNoGalpao(produto.getCodigo(), corredor, prateleira);
            if (!alocou) {
                System.out.printf("Aviso: posição do produto #%d já ocupada; ficou sem posição.%n",
                        produto.getCodigo());
            }
        } catch (IllegalArgumentException e) {
            // Por exemplo, o galpão foi redimensionado e a posição deixou de existir.
            System.out.printf("Aviso: produto #%d ficou sem posição no galpão (%s)%n",
                    produto.getCodigo(), e.getMessage());
        }
    }

    private void exigirCampos(String[] campos, int esperado) {
        if (campos.length != esperado) {
            throw new IllegalArgumentException(
                    "esperados " + esperado + " campos, encontrados " + campos.length);
        }
    }
}
