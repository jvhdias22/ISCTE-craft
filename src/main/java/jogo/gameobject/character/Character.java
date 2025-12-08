package jogo.gameobject.character;

import jogo.gameobject.GameObject;
import jogo.gameobject.inventario.Inventario;

public abstract class Character extends GameObject {
    private final Inventario inventario;
    private int health = 100;

    protected Character(String name) {
        super(name);
        this.inventario = new Inventario();
    }

    protected Character(String name, int capacidadeInventario) {
        super(name);
        this.inventario = new Inventario(capacidadeInventario);
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public Inventario getInventario() {
        return inventario;
    }
}
