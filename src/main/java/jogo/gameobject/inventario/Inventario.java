package jogo.gameobject.inventario;

import jogo.gameobject.item.Item;
import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private final List<Item> items;
    private final int capacidadeMaxima;

    public Inventario(int capacidadeMaxima) {
        this.items = new ArrayList<>();
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public Inventario() {
        this(9); // Capacidade padrão de 9 items
    }

    /**
     * Adiciona um item ao inventário
     * @param item o item a adicionar
     * @return true se foi adicionado com sucesso, false se o inventário está cheio
     */
    public boolean adicionarItem(Item item) {
        if (items.size() >= capacidadeMaxima) {
            System.out.println("Inventário cheio! Não é possível adicionar " + item.getName());
            return false;
        }
        items.add(item);
        System.out.println("Item adicionado ao inventário: " + item.getName());
        return true;
    }

    /**
     * Remove um item do inventário
     * @param item o item a remover
     * @return true se foi removido com sucesso, false se o item não estava no inventário
     */
    public boolean removerItem(Item item) {
        boolean removido = items.remove(item);
        if (removido) {
            System.out.println("Item removido do inventário: " + item.getName());
        }
        return removido;
    }

    /**
     * Remove um item do inventário pelo nome
     * @param nomeItem o nome do item a remover
     * @return true se foi removido com sucesso, false se o item não foi encontrado
     */
    public boolean removerItemPorNome(String nomeItem) {
        Item itemParaRemover = null;
        for (Item item : items) {
            if (item.getName().equals(nomeItem)) {
                itemParaRemover = item;
                break;
            }
        }
        if (itemParaRemover != null) {
            return removerItem(itemParaRemover);
        }
        return false;
    }

    /**
     * Verifica se o inventário contém um item específico
     * @param item o item a verificar
     * @return true se o item está no inventário
     */
    public boolean temItem(Item item) {
        return items.contains(item);
    }

    /**
     * Verifica se o inventário contém um item com o nome especificado
     * @param nomeItem o nome do item a verificar
     * @return true se existe um item com esse nome no inventário
     */
    public boolean temItemPorNome(String nomeItem) {
        for (Item item : items) {
            if (item.getName().equals(nomeItem)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtém um item do inventário pelo nome
     * @param nomeItem o nome do item
     * @return o item se encontrado, null caso contrário
     */
    public Item obterItemPorNome(String nomeItem) {
        for (Item item : items) {
            if (item.getName().equals(nomeItem)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Lista todos os items no inventário
     * @return uma lista não modificável dos items
     */
    public List<Item> listarItems() {
        return new ArrayList<>(items);
    }

    /**
     * Imprime o conteúdo do inventário
     */
    public void mostrarInventario() {
        System.out.println("=== INVENTÁRIO (" + items.size() + "/" + capacidadeMaxima + ") ===");
        if (items.isEmpty()) {
            System.out.println("  [vazio]");
        } else {
            for (int i = 0; i < items.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + items.get(i).getName());
            }
        }
        System.out.println("========================");
    }

    /**
     * Verifica se o inventário está cheio
     * @return true se o inventário está na capacidade máxima
     */
    public boolean estaCheio() {
        return items.size() >= capacidadeMaxima;
    }

    /**
     * Verifica se o inventário está vazio
     * @return true se o inventário não tem items
     */
    public boolean estaVazio() {
        return items.isEmpty();
    }

    /**
     * Obtém o número de items no inventário
     * @return o número de items
     */
    public int getNumeroItems() {
        return items.size();
    }

    /**
     * Obtém a capacidade máxima do inventário
     * @return a capacidade máxima
     */
    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }
}
