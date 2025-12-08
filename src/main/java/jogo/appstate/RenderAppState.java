package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import jogo.engine.GameRegistry;
import jogo.engine.RenderIndex;
import jogo.framework.math.Vec3;
import jogo.gameobject.GameObject;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Chave;
import jogo.gameobject.item.Item;
import jogo.gameobject.item.Porta;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RenderAppState extends BaseAppState {

    private final Node rootNode;
    private final AssetManager assetManager;
    private final GameRegistry registry;
    private final RenderIndex renderIndex;

    private Node gameNode;
    private final Map<GameObject, Spatial> instances = new HashMap<>();

    public RenderAppState(Node rootNode, AssetManager assetManager, GameRegistry registry, RenderIndex renderIndex) {
        this.rootNode = rootNode;
        this.assetManager = assetManager;
        this.registry = registry;
        this.renderIndex = renderIndex;
    }

    @Override
    protected void initialize(Application app) {
        gameNode = new Node("GameObjects");
        rootNode.attachChild(gameNode);
    }

    @Override
    public void update(float tpf) {
        // Ensure each registered object has a spatial and sync position
        var current = registry.getAll();
        Set<GameObject> alive = new HashSet<>(current);

        for (GameObject obj : current) {
            if (!instances.containsKey(obj)) {
                Spatial s = createSpatialFor(obj);
                if (s != null) {
                    gameNode.attachChild(s);
                    instances.put(obj, s);
                    renderIndex.register(s, obj);
                    Vec3 p = obj.getPosition();
                    System.out.println("✓ RENDER: Created visual for " + obj.getName() + " at (" + p.x + ", " + p.y + ", " + p.z + ")");
                } else {
                    // Adicionar ao map com null para não tentar criar novamente
                    // (Players intencionalmente não têm visual)
                    instances.put(obj, null);
                    if (!(obj instanceof Player)) {
                        System.out.println("✗ RENDER: Could not create visual for " + obj.getName() + " (type: " + obj.getClass().getSimpleName() + ")");
                    }
                }
            }

            // Atualizar posição apenas se tem spatial
            Spatial s = instances.get(obj);
            if (s != null) {
                Vec3 p = obj.getPosition();
                s.setLocalTranslation(new Vector3f(p.x, p.y, p.z));
            }
        }

        // Cleanup: remove spatials for objects no longer in registry
        var it = instances.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (!alive.contains(e.getKey())) {
                Spatial s = e.getValue();
                renderIndex.unregister(s);
                if (s.getParent() != null) s.removeFromParent();
                it.remove();
            }
        }
    }

    private Spatial createSpatialFor(GameObject obj) {
        //TODO This could be set inside each GameObject!
        if (obj instanceof Player) {
            // Player não deve ter representação visual (é a câmera em primeira pessoa)
            return null;
        } else if (obj instanceof Porta) {
            // PORTA: Mais alta e larga (1m largura x 2m altura x 0.2m profundidade)
            Geometry g = new Geometry(obj.getName(), new Box(0.5f, 1.0f, 0.1f));
            Material mat = createMaterialWithTexture(obj);
            g.setMaterial(mat);
            System.out.println("✓ RENDER: Created DOOR (1.0x2.0x0.2m) for " + obj.getName());
            return g;
        } else if (obj instanceof Chave) {
            // CHAVE: Pequena (0.3m x 0.3m x 0.3m)
            Geometry g = new Geometry(obj.getName(), new Box(0.15f, 0.15f, 0.15f));
            Material mat = createMaterialWithTexture(obj);
            g.setMaterial(mat);
            System.out.println("✓ RENDER: Created KEY (0.3x0.3x0.3m) for " + obj.getName());
            return g;
        } else if (obj instanceof Item) {
            // OUTROS ITEMS: Tamanho médio (1m x 1m x 1m)
            Geometry g = new Geometry(obj.getName(), new Box(0.5f, 0.5f, 0.5f));
            Material mat = createMaterialWithTexture(obj);
            g.setMaterial(mat);
            System.out.println("✓ RENDER: Created item (1.0x1.0x1.0m) for " + obj.getName());
            return g;
        }
        return null;
    }

    private Material createMaterialWithTexture(GameObject obj) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");

        // Converter nome do objeto para nome da textura
        // Ex: "Chave-Vermelha" -> "ChaveVermelha.jpg"
        String textureName = obj.getName().replace("-", "");
        String texturePath = "Textures/" + textureName + ".jpg";

        try {
            Texture2D tex = (Texture2D)assetManager.loadTexture(texturePath);
            mat.setTexture("DiffuseMap", tex);
            System.out.println("  → Texture loaded: " + texturePath);
        } catch (Exception e) {
            // Se não encontrar a textura, usa cor amarelo-ouro
            ColorRGBA itemColor = new ColorRGBA(1f, 0.8f, 0f, 1f);
            mat.setBoolean("UseMaterialColors", true);
            mat.setColor("Diffuse", itemColor);
            mat.setColor("Ambient", itemColor.mult(0.5f));
            mat.setColor("Specular", ColorRGBA.White);
            mat.setFloat("Shininess", 64f);
            mat.setColor("GlowColor", itemColor.mult(0.3f));
            System.out.println("  → Texture not found: " + texturePath + " - using default color");
        }

        return mat;
    }

    private Material colored(ColorRGBA color) {
        Material m = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        m.setBoolean("UseMaterialColors", true);
        m.setColor("Diffuse", color.clone());
        m.setColor("Specular", ColorRGBA.White.mult(0.1f));
        m.setFloat("Shininess", 8f);
        return m;
    }

    @Override
    protected void cleanup(Application app) {
        if (gameNode != null) {
            gameNode.removeFromParent();
            gameNode = null;
        }
        instances.clear();
    }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
