package jogo.gameobject.item;

import jogo.gameobject.character.Character;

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

    /**
     * Tenta abrir a porta verificando se o personagem tem a chave correspondente no inventário
     * @param personagem o personagem que tenta abrir a porta
     * @return true se a porta foi aberta com sucesso
     */
    public boolean tentarAbrir(Character personagem) {
        if (aberta) {
            System.out.println("A porta já está aberta!");
            return true;
        }

        String nomeChave = "Chave-" + cor;
        Chave chave = (Chave) personagem.getInventario().obterItemPorNome(nomeChave);

        if (chave != null) {
            aberta = true;
            System.out.println("✓ Abriste a porta " + cor + " com a chave!");
            // Opcionalmente, remover a chave do inventário após usar
            // personagem.getInventario().removerItem(chave);
            return true;
        } else {
            System.out.println("✗ Precisas da chave " + cor + " para abrir esta porta!");
            return false;
        }
    }

    @Override
    public String toString() {
        return "Porta{cor='" + cor + "', material='" + material + "', aberta=" + aberta + "}";
    }
}
