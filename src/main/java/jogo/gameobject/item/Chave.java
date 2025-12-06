package jogo.gameobject.item;

public class Chave extends Item {
    private String cor;
    private boolean usada;

    public Chave(String cor) {
        super("Chave-" + cor);
        this.cor = cor;
        this.usada = false;
    }


    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public boolean isUsada() {
        return usada;
    }

    public void setUsada(Boolean usada) {
        this.usada = usada;
    }

    // Método de interação (tecla E)
    @Override
    public void onInteract() {
        if (!usada) {
            System.out.println("✓ Pegaste na chave " + cor + "!");
            usada = true;
        } else {
            System.out.println("✗ Já pegaste nesta chave.");
        }
    }

    // Retorna true se a chave deve ser removida do mundo
    public boolean deveSerRemovida() {
        return usada;
    }

    @Override
    public String toString() {
        return "Chave{cor='" + cor + "', usada=" + usada + "}";
    }
}
