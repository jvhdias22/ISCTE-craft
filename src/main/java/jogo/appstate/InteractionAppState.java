package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.collision.CollisionResults;
import jogo.engine.GameRegistry;
import jogo.engine.RenderIndex;
import jogo.gameobject.GameObject;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Chave;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.Porta;
import jogo.voxel.VoxelWorld;

public class InteractionAppState extends BaseAppState {

    private final Node rootNode;
    private final Camera cam;
    private final InputAppState input;
    private final RenderIndex renderIndex;
    private final WorldAppState world;
    private final GameRegistry registry;
    private float reach = 5.5f;
    private Player player;

    public InteractionAppState(Node rootNode, Camera cam, InputAppState input, RenderIndex renderIndex, WorldAppState world, GameRegistry registry) {
        this.rootNode = rootNode;
        this.cam = cam;
        this.input = input;
        this.renderIndex = renderIndex;
        this.world = world;
        this.registry = registry;
    }

    @Override
    protected void initialize(Application app) { }

    @Override
    public void update(float tpf) {
        // Encontrar o player no registry (apenas uma vez)
        if (player == null) {
            for (GameObject obj : registry.getAll()) {
                if (obj instanceof Player) {
                    player = (Player) obj;
                    break;
                }
            }
        }

        if (!input.isMouseCaptured()) return;
        if (!input.consumeInteractRequested()) return;

        Vector3f origin = cam.getLocation();
        Vector3f dir = cam.getDirection().normalize();

        // 1) Try to interact with a rendered GameObject (items)
        Ray ray = new Ray(origin, dir);
        ray.setLimit(reach);
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(ray, results);
        if (results.size() > 0) {
            Spatial hit = results.getClosestCollision().getGeometry();
            GameObject obj = findRegistered(hit);
            if (obj instanceof Item item) {
                // Tratamento especial para Porta
                if (obj instanceof Porta porta) {
                    if (player != null) {
                        porta.tentarAbrir(player);
                    } else {
                        System.out.println("✗ Player não encontrado!");
                    }
                    return;
                }

                // Tratamento para Chave
                if (obj instanceof Chave chave) {
                    chave.onInteract();
                    System.out.println("Interacted with item: " + obj.getName());

                    // Remover chave do mundo se foi apanhada e adicionar ao inventário
                    if (chave.deveSerRemovida()) {
                        // Adicionar ao inventário do player
                        if (player != null) {
                            boolean adicionado = player.getInventario().adicionarItem(chave);
                            if (adicionado) {
                                registry.remove(chave);
                                System.out.println("✓ Chave " + chave.getCor() + " removida do mundo e adicionada ao inventário!");
                            }
                        } else {
                            registry.remove(chave);
                            System.out.println("✓ Chave " + chave.getCor() + " removida do mundo!");
                        }
                    }
                    return;
                }

                // Outros items (genérico)
                item.onInteract();
                System.out.println("Interacted with item: " + obj.getName());
                return; // prefer item interaction if both are hit
            }
        }

        // 2) If no item hit, consider voxel block under crosshair (exercise for students)
        VoxelWorld vw = world != null ? world.getVoxelWorld() : null;
        if (vw != null) {
            vw.pickFirstSolid(cam, reach).ifPresent(hit -> {
                VoxelWorld.Vector3i cell = hit.cell;
                System.out.println("TODO (exercise): interact with voxel at " + cell.x + "," + cell.y + "," + cell.z);
            });
        }


    }

    private GameObject findRegistered(Spatial s) {
        Spatial cur = s;
        while (cur != null) {
            GameObject obj = renderIndex.lookup(cur);
            if (obj != null) return obj;
            cur = cur.getParent();
        }
        return null;
    }

    @Override
    protected void cleanup(Application app) { }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
