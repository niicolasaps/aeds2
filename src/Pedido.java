import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Pedido {

    private static final int MAX_PRODUTOS = 10;
    
    private Produto[] produtos; 
    private int quantProdutos; 
    private LocalDate dataPedido; 

    
    public Pedido() {
        this.produtos = new Produto[MAX_PRODUTOS]; 
        this.quantProdutos = 0; 
        this.dataPedido = LocalDate.now(); 
    }

    
    public int incluirProduto(Produto novo) {
        if (quantProdutos < MAX_PRODUTOS) {
            produtos[quantProdutos++] = novo; 
            return 1; 
        } else {
            System.out.println("Não é possível adicionar mais produtos ao pedido.");
            return 0; 
        }
    }

   
    public double valorFinal() {
        double total = 0;
        for (int i = 0; i < quantProdutos; i++) {
            total += produtos[i].valorDeVenda(); 
        }
        return total; 
    }

    
    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy"); 
        StringBuilder retorno = new StringBuilder("Pedido na data " + formato.format(dataPedido) + "\n");
        
        for (int i = 0; i < quantProdutos; i++) {
            retorno.append(produtos[i].toString() + "\n"); 
        }
        
        retorno.append(String.format("Valor a pagar: R$ %.2f", valorFinal())); 
        return retorno.toString();
    }

    
    public String resumo() {
		StringBuilder resumo = new StringBuilder();
		for (int i = 0; i < quantProdutos; i++) {
			resumo.append(produtos[i].getDescricao() + ",");  
		}
		resumo.append("Valor total: R$ " + String.format("%.2f", valorFinal()));
		return resumo.toString().replaceAll("\n$", "");  
	}
	

    
    public LocalDate getDataPedido() {
        return dataPedido;
    }

    
    public int getQuantProdutos() {
        return quantProdutos;
    }
}
