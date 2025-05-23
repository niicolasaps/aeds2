import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.Predicate;

public class Fila<E> {

	private Celula<E> frente;
	private Celula<E> tras;
	private int tamanho;
	
	Fila() {
		
		Celula<E> sentinela = new Celula<E>();
		frente = tras = sentinela;
		tamanho = 0;
	}
	
	public boolean vazia() {
		
		return (frente == tras);
	}
	
	public void enfileirar(E item) {
		
		Celula<E> novaCelula = new Celula<E>(item);
		
		tras.setProximo(novaCelula);
		tras = tras.getProximo();
		tamanho++;
	}
	
	public E desenfileirar() {
		
		E item = null;
		Celula<E> primeiro;
		
		item = consultarPrimeiro();
		
		primeiro = frente.getProximo();
		frente.setProximo(primeiro.getProximo());
		
		primeiro.setProximo(null);
			
		
		if (primeiro == tras)
			tras = frente;
		
		tamanho--;
		
		return item;
	}
	
	public E consultarPrimeiro() {

		if (vazia()) {
			throw new NoSuchElementException("Nao há nenhum item na fila!");
		}

		return frente.getProximo().getItem();

	}
	
	@Override
	public String toString() {
		
		Celula<E> aux;
		StringBuilder filaString = new StringBuilder();
		
		if (vazia())
			 return ("A fila está vazia!");
		else {
			aux = this.frente.getProximo();
			while (aux != null) {
				filaString.append(aux.getItem() + "\n");
				aux = aux.getProximo();
			}
			return filaString.toString();
		} 	
	}
	

	public double calcularValorMedio(Function<E, Double> extrator, int quantidade) {
		
		double soma = 0;
		Celula<E> aux = frente.getProximo();
		
		if (vazia()) {
			throw new IllegalStateException("A fila está vazia!");
		}
		
		if (quantidade > tamanho) {
			quantidade = tamanho;
		}
		
		int i = 0;
		while ((i < quantidade) && (aux != null)) {
			soma += extrator.apply(aux.getItem());
			aux = aux.getProximo();
			i++;
		}
		
		return (soma/quantidade);
	}
	

	public Fila<E> filtrar(Predicate<E> condicional, int quantidade) {
		
		Celula<E> aux = frente.getProximo();
		Fila<E> subFila = new Fila<>();
		
		if (vazia()) {
			throw new IllegalStateException("A fila está vazia!");
		}
		
		if (quantidade > tamanho) {
			quantidade = tamanho;
		}
		
		int i = 0;
		while ((i < quantidade) && (aux != null)) {
			if (condicional.test(aux.getItem())) {
				subFila.enfileirar(aux.getItem());
			}
			aux = aux.getProximo();
			i++;
		}
		
		return subFila;
	}
}