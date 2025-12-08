package jogo;

import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.math.Vector3f;
import com.jme3.system.AppSettings;
import com.jme3.math.ColorRGBA;
import com.jme3.post.FilterPostProcessor;
import jogo.appstate.InputAppState;
import jogo.appstate.PlayerAppState;
import jogo.appstate.WorldAppState;
import jogo.appstate.HudAppState;
import jogo.appstate.RenderAppState;
import jogo.appstate.InteractionAppState;
import jogo.appstate.InventarioAppState;
import jogo.engine.GameRegistry;
import jogo.engine.RenderIndex;
import jogo.framework.math.Vec3;
import jogo.gameobject.character.Player;
import jogo.gameobject.item.Chave;
import jogo.gameobject.item.Porta;
import jogo.voxel.VoxelWorld;

/**
 * Main application entry.
 */
public class Jogo extends SimpleApplication {

    public static void main(String[] args) {
        Jogo app = new Jogo();
        app.setShowSettings(true); // show settings dialog
        AppSettings settings = new AppSettings(true);
        settings.setTitle("iscteCraft");
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setGammaCorrection(true); // enable sRGB gamma-correct rendering
        app.setSettings(settings);
        app.start();
    }

    private BulletAppState bulletAppState;
    private WorldAppState world;
    private GameRegistry registry;
    private boolean objectsCreated = false;

    @Override
    public void simpleInitApp() {
        // disable flyCam, we manage camera ourselves
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(false);
        viewPort.setBackgroundColor(new ColorRGBA(0.6f, 0.75f, 1f, 1f)); // sky-like

        // Physics
        bulletAppState = new BulletAppState();
        stateManager.attach(bulletAppState);
        bulletAppState.setDebugEnabled(false); // toggle off later
        PhysicsSpace physicsSpace = bulletAppState.getPhysicsSpace();

        // AppStates (order matters a bit: input -> world -> render -> interaction -> player)
        InputAppState input = new InputAppState();
        stateManager.attach(input);

        world = new WorldAppState(rootNode, assetManager, physicsSpace, cam, input);
        stateManager.attach(world);

        // Engine registry and render layers
        registry = new GameRegistry();
        RenderIndex renderIndex = new RenderIndex();
        stateManager.attach(new RenderAppState(rootNode, assetManager, registry, renderIndex));
        stateManager.attach(new InteractionAppState(rootNode, cam, input, renderIndex, world, registry));

        // Objetos serão criados no primeiro update quando o VoxelWorld estiver pronto

        PlayerAppState player = new PlayerAppState(rootNode, assetManager, cam, input, physicsSpace, world);
        stateManager.attach(player);

        // Post-processing: SSAO for subtle contact shadows
        try {
            FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
            Class<?> ssaoCls = Class.forName("com.jme3.post.ssao.SSAOFilter");
            Object ssao = ssaoCls.getConstructor(float.class, float.class, float.class, float.class)
                    .newInstance(2.1f, 0.6f, 0.5f, 0.02f); // radius, intensity, scale, bias
            // Add filter via reflection to avoid compile-time dependency
            java.lang.reflect.Method addFilter = FilterPostProcessor.class.getMethod("addFilter", Class.forName("com.jme3.post.Filter"));
            addFilter.invoke(fpp, ssao);
            viewPort.addProcessor(fpp);
        } catch (Exception e) {
            System.out.println("SSAO not available (effects module missing?): " + e.getMessage());
        }

        // HUD (just a crosshair for now)
        stateManager.attach(new HudAppState(guiNode, assetManager));

        // Inventário UI
        stateManager.attach(new InventarioAppState(guiNode, assetManager, registry, input));
    }

    @Override
    public void simpleUpdate(float tpf) {
        // Criar objetos no primeiro update quando o VoxelWorld já está inicializado
        if (!objectsCreated && world != null && world.getVoxelWorld() != null) {
            createGameObjects();
            objectsCreated = true;
        }
    }

    private void createGameObjects() {
        // Demo objects - Obter posição de spawn
        Vec3 spawn = new Vec3(world.getRecommendedSpawnPosition());

        // CALCULAR A ALTURA REAL DO TERRENO usando getTopSolidY
        VoxelWorld voxelWorld = world.getVoxelWorld();
        int centerX = (int) spawn.x;
        int centerZ = (int) spawn.z;
        int terrainHeight = voxelWorld.getTopSolidY(centerX, centerZ);

        System.out.println("\n=== DEBUG DE POSIÇÕES ===");
        System.out.println("Spawn position: (" + spawn.x + ", " + spawn.y + ", " + spawn.z + ")");
        System.out.println("Terrain height (getTopSolidY): " + terrainHeight);
        System.out.println("Diferença (spawn.y - terrain): " + (spawn.y - terrainHeight));

        // Usar a altura do terreno + 1.0 (para ficar LOGO acima do bloco)
        float objectY = terrainHeight + 1.0f;
        System.out.println("Altura dos objetos: " + objectY);
        System.out.println("=========================\n");

        // Criar e adicionar Player ao registry
        Player player = new Player();
        player.setPosition(spawn);
        registry.add(player);
        System.out.println("✓ Player criado e adicionado ao registry");

        // Criar e adicionar Chave Dourada (3 metros à frente, LOGO acima do chão)
        Chave chaveVermelha = new Chave("Vermelha");
        chaveVermelha.setPosition(spawn.x, objectY, spawn.z - 3);
        registry.add(chaveVermelha);
        System.out.println("✓ Chave Vermelha: (" + chaveVermelha.getPosition().x + ", " + chaveVermelha.getPosition().y + ", " + chaveVermelha.getPosition().z + ")");

        // Criar e adicionar Chave Prateada (2m à direita e 2m à frente)
        Chave chavePrateada = new Chave("Prateada");
        chavePrateada.setPosition(spawn.x + 2, objectY, spawn.z - 2);
        registry.add(chavePrateada);
        System.out.println("✓ Chave Prateada: (" + chavePrateada.getPosition().x + ", " + chavePrateada.getPosition().y + ", " + chavePrateada.getPosition().z + ")");

        // Criar e adicionar Porta (2m à esquerda e 4m à frente, um pouco mais alta)
        Porta portaVermelha = new Porta("Vermelha", "Madeira");
        portaVermelha.setPosition(spawn.x - 2, objectY + 0.5f, spawn.z - 4);
        registry.add(portaVermelha);
        System.out.println("✓ Porta Vermelha: (" + portaVermelha.getPosition().x + ", " + portaVermelha.getPosition().y + ", " + portaVermelha.getPosition().z + ")");

        System.out.println("=== TOTAL DE OBJETOS NO REGISTRY: " + registry.getAll().size() + " ===\n");
    }
}
