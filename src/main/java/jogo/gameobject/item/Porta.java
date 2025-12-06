package jogo.gameobject.item;

public class Porta extends Item {
    private String cor;
    private String material;
    private boolean aberta;

    public Porta(String cor, String material) {
        super("Porta-" + cor);
        this.cor = cor;
        this.material = material;
        this.aberta = false;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public Boolean isAberta() {
        return aberta;
    }

    public void setAberta(boolean aberta) {
        this.aberta = aberta;
    }

    // Método de interação
    @Override
    public void onInteract() {
        if (aberta) {
            System.out.println("A porta já está aberta!");
        } else {
            System.out.println("A porta " + cor + " está trancada. Precisas de uma chave!");
        }
    }

    @Override
    public String toString() {
        return "Porta{cor='" + cor + "', material='" + material + "', aberta=" + aberta + "}";
    }
}
