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