import java.util.NoSuchElementException;

public class Pilha<E> {

    private Celula<E> topo;
    private Celula<E> fundo;

    public Pilha() {

        Celula<E> sentinela = new Celula<E>();
        fundo = sentinela;
        topo = sentinela;

    }

    public boolean vazia() {
        return fundo == topo;
    }

    public void empilhar(E item) {

        topo = new Celula<E>(item, topo);
    }

    public E desempilhar() {

        E desempilhado = consultarTopo();
        topo = topo.getProximo();
        return desempilhado;

    }

    public E consultarTopo() {

        if (vazia()) {
            throw new NoSuchElementException("Nao há nenhum item na pilha!");
        }

        return topo.getItem();

    }

    private void inverter() {

        Pilha<E> pilha = new Pilha<>();

        while (!vazia()) {
            pilha.empilhar(desempilhar());
        }

        this.fundo = pilha.fundo;
        this.topo = pilha.topo;
    }

    public Pilha<E> subPilha(int numItens) {
        if (numItens <= 0) {
            throw new IllegalArgumentException("A quantidade de itens deve ser maior que zero.");
        }

        Pilha<E> resultado = new Pilha<>();
        Celula<E> atual = topo;
        int contador = 0;

        while (atual != fundo && contador < numItens) {
            resultado.empilhar(atual.getItem());
            atual = atual.getProximo();
            contador++;
        }

        if (contador < numItens) {
            throw new IllegalArgumentException("Não há itens suficientes na pilha.");
        }

        resultado.inverter();
        return resultado;
    }

}