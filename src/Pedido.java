import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Pedido {

	private static final int MAX_PRODUTOS = 10;
	
	private Produto[] produtos;
	

	private LocalDate dataPedido;
	

	private int quantProdutos = 0;
	

	public Pedido() {
		
		produtos = new Produto[MAX_PRODUTOS];
		quantProdutos = 0;
		dataPedido = LocalDate.now();
	}

    public int incluirProduto(Produto novo) {
		
		if (quantProdutos < MAX_PRODUTOS) {
			produtos[quantProdutos++] = novo;
		}
		
		return quantProdutos;
	}
	
	public Produto[] getProdutos() {
		
		return produtos;
	}
	
	public double valorFinal() {
		
		double valorPedido = 0;
		
		for (int i = 0; i < quantProdutos; i++) {
			valorPedido += produtos[i].valorDeVenda();
		}
		
		return valorPedido;
	}
	

	public String toString() {
		
		StringBuilder stringPedido = new StringBuilder();
		DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		
		stringPedido.append("Pedido na data " + formatoData.format(dataPedido) + "\n");
		
		for (int i = 0; i < quantProdutos; i++ ) {
			stringPedido.append(produtos[i].toString() + "\n");
		}
		
		stringPedido.append("Valor a pagar: R$ " + String.format("%.2f", valorFinal()));
		
		return stringPedido.toString();
	}
	
	
	public String resumo() {
		
		DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		
		return ("Pedido com " + quantProdutos + " produtos em " + formatoData.format(dataPedido)
		+ ", valor total de R$ " + String.format("%.2f", valorFinal()));
	}
}