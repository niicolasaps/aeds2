public class App {
    public static void main(String[] args) {

        Produto produto = new ProdutoNaoPerecivel("Produto teste", 120, 0.2);

        System.out.println("Preço de venda: " + produto.valorDeVenda());
    }
}