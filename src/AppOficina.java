import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class AppOficina {

    static final int MAX_PEDIDOS = 100;
    static Produto[] produtos;
    static int quantProdutos = 0;
    static String nomeArquivoDados = "produtos.txt";
    static IOrdenador<Produto> ordenador;
    static Scanner teclado;

    static <T extends Number> T lerNumero(String mensagem, Class<T> classe) {
        System.out.print(mensagem + ": ");
        try {
            return classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (Exception e) {
            return null;
        }
    }

    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void pausa() {
        System.out.println("Tecle Enter para continuar.");
        teclado.nextLine();
    }

    static void cabecalho() {
        limparTela();
        System.out.println("XULAMBS COMÉRCIO DE COISINHAS v0.2\n================");
    }

    static int exibirMenuPrincipal() {
        cabecalho();
        System.out.println("1 - Procurar produto");
        System.out.println("2 - Filtrar produtos por preço máximo");
        System.out.println("3 - Ordenar produtos com Bubble Sort");
        System.out.println("4 - Ordenar produtos com Insertion Sort");
        System.out.println("5 - Ordenar produtos com Merge Sort");
        System.out.println("6 - Embaralhar produtos");
        System.out.println("7 - Localizar produtos por descrição");
        System.out.println("8 - Listar produtos");
        System.out.println("0 - Finalizar");
        return lerNumero("Digite sua opção", Integer.class);
    }

    static Produto[] carregarProdutos(String nomeArquivo) {
        try {
            Scanner dados = new Scanner(new File(nomeArquivo));
            int tamanho = Integer.parseInt(dados.nextLine());
            Produto[] dadosCarregados = new Produto[tamanho];
            while (dados.hasNextLine()) {
                Produto novoProduto = Produto.criarDoTexto(dados.nextLine());
                dadosCarregados[quantProdutos++] = novoProduto;
            }
            dados.close();
            return dadosCarregados;
        } catch (FileNotFoundException fex) {
            System.out.println("Arquivo não encontrado. Produtos não carregados");
            return null;
        }
    }

    static void embaralharProdutos() {
        List<Produto> lista = Arrays.asList(produtos);
        Collections.shuffle(lista);
        produtos = lista.toArray(new Produto[0]);
        System.out.println("Produtos embaralhados.");
    }

    static void listarProdutos() {
        cabecalho();
        Arrays.stream(produtos).forEach(System.out::println);
    }

    static void ordenarProdutosPorBubbleSort() {
        System.out.println("Ordenando com Bubble Sort:");
        IOrdenador<Produto> bubble = new Bubblesort<>();
        produtos = bubble.ordenar(produtos);
        System.out.println("Produtos ordenados com Bubble Sort:");
        listarProdutos();
        System.out.println("Tempo gasto: " + bubble.getTempoOrdenacao() + " ms.");
    }

    static void ordenarProdutosPorInsertSort() {
        System.out.println("Ordenando com Insertion Sort:");
        IOrdenador<Produto> insert = new InsertSort<>();
        produtos = insert.ordenar(produtos);
        System.out.println("Produtos ordenados com Insertion Sort:");
        listarProdutos();
        System.out.println("Tempo gasto: " + insert.getTempoOrdenacao() + " ms.");
    }

    static void ordenarProdutosPorMergeSort() {
        System.out.println("Ordenando com Merge Sort:");
        IOrdenador<Produto> merge = new MergeSort<>();
        produtos = merge.ordenar(produtos);
        System.out.println("Produtos ordenados com Merge Sort:");
        listarProdutos();
        System.out.println("Tempo gasto: " + merge.getTempoOrdenacao() + " ms.");
    }

    static void localizarProdutoDesc() {
        cabecalho();
        System.out.print("Digite a descrição do produto: ");
        String desc = teclado.nextLine();
    
        long inicio = System.currentTimeMillis(); 
    
        Produto encontrado = Arrays.stream(produtos)
            .filter(p -> p.getDescricao().equalsIgnoreCase(desc))
            .findFirst()
            .orElse(null);
    
        long fim = System.currentTimeMillis(); 
        long tempo = fim - inicio;
    
        if (encontrado != null) {
            System.out.println("Produto localizado:\n" + encontrado);
        } else {
            System.out.println("Produto com descrição \"" + desc + "\" não encontrado.");
        }
    
        System.out.println("Tempo gasto para localizar: " + tempo + " ms.");
    }
    

    public static void main(String[] args) {
        teclado = new Scanner(System.in);
        produtos = carregarProdutos(nomeArquivoDados);
        embaralharProdutos();

        int opcao;
        do {
            opcao = exibirMenuPrincipal();
            switch (opcao) {
                case 1 -> localizarProdutoDesc();
                case 2 -> listarProdutos();
                case 3 -> ordenarProdutosPorBubbleSort();
                case 4 -> ordenarProdutosPorInsertSort();
                case 5 -> ordenarProdutosPorMergeSort();
                case 6 -> embaralharProdutos();
                case 7 -> localizarProdutoDesc();
                case 8 -> listarProdutos();
                case 0 -> System.out.println("FLW VLW OBG VLT SMP.");
            }
            pausa();
        } while (opcao != 0);

        teclado.close();
    }
}
