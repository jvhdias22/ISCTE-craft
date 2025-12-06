package jogo.appstate;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.PhysicsSpace;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import jogo.voxel.VoxelWorld;

public class WorldAppState extends BaseAppState {

    private final Node rootNode;
    private final AssetManager assetManager;
    private final PhysicsSpace physicsSpace;
    private final Camera cam;
    private final InputAppState input;
    private PlayerAppState playerAppState;

    // world root for easy cleanup
    private Node worldNode;
    private VoxelWorld voxelWorld;
    private com.jme3.math.Vector3f spawnPosition;

    // Block breaking system
    private VoxelWorld.Vector3i targetBlock = null;
    private float breakProgress = 0.0f;

    public WorldAppState(Node rootNode, AssetManager assetManager, PhysicsSpace physicsSpace, Camera cam, InputAppState input) {
        this.rootNode = rootNode;
        this.assetManager = assetManager;
        this.physicsSpace = physicsSpace;
        this.cam = cam;
        this.input = input;
    }

    public void registerPlayerAppState(PlayerAppState playerAppState) {
        this.playerAppState = playerAppState;
    }

    @Override
    protected void initialize(Application app) {
        worldNode = new Node("World");
        rootNode.attachChild(worldNode);

        // Lighting - Adicionadas ao rootNode para afetar todos os objetos (incluindo Items)
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(0.35f)); // Aumentar luz ambiente para objetos serem mais visíveis
        rootNode.addLight(ambient);

        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.35f, -1.3f, -0.25f).normalizeLocal()); // more top-down to reduce harsh contrast
        sun.setColor(ColorRGBA.White.mult(1.0f)); // Luz solar a 100% para melhor visibilidade
        rootNode.addLight(sun);

        // Voxel world 16x16x16 (reduced size for simplicity)
        voxelWorld = new VoxelWorld(assetManager, 320, 32, 320);
        voxelWorld.generateLayers();
        voxelWorld.buildMeshes();
        voxelWorld.clearAllDirtyFlags();
        worldNode.attachChild(voxelWorld.getNode());
        voxelWorld.buildPhysics(physicsSpace);

        // compute recommended spawn
        spawnPosition = voxelWorld.getRecommendedSpawn();
    }

    public com.jme3.math.Vector3f getRecommendedSpawnPosition() {
        return spawnPosition != null ? spawnPosition.clone() : new com.jme3.math.Vector3f(25.5f, 12f, 25.5f);
    }

    public VoxelWorld getVoxelWorld() {
        return voxelWorld;
    }

    @Override
    public void update(float tpf) {
        // Block breaking with hold-to-break mechanic
        if (input != null && input.isMouseCaptured()) {
            // Check if player is looking at a block
            var pick = voxelWorld.pickFirstSolid(cam, 6f);

            if (pick.isPresent()) {
                VoxelWorld.Vector3i cell = pick.get().cell;
                byte blockId = voxelWorld.getBlock(cell.x, cell.y, cell.z);
                float hardness = voxelWorld.getPalette().get(blockId).getHardness();

                // If player is holding break button
                if (input.consumeBreakRequested()) {
                    // Check if this is the same block we were breaking
                    if (targetBlock != null &&
                        targetBlock.x == cell.x &&
                        targetBlock.y == cell.y &&
                        targetBlock.z == cell.z) {
                        // Continue breaking the same block
                        breakProgress += tpf;

                        // Show progress (optional - you can add visual feedback here)
                        if (breakProgress < hardness) {
                            float progress = (breakProgress / hardness) * 100f;
                            if ((int)(progress / 10) != (int)((breakProgress - tpf) / hardness * 10)) {
                                System.out.println("Breaking " + voxelWorld.getPalette().get(blockId).getName() +
                                                 ": " + (int)progress + "%");
                            }
                        }

                        // Block is fully broken
                        if (breakProgress >= hardness) {
                            if (voxelWorld.breakAt(cell.x, cell.y, cell.z)) {
                                System.out.println("✓ Block broken!");
                                voxelWorld.rebuildDirtyChunks(physicsSpace);
                                playerAppState.refreshPhysics();
                            }
                            // Reset breaking state
                            targetBlock = null;
                            breakProgress = 0.0f;
                        }
                    } else {
                        // Started breaking a new block
                        targetBlock = cell;
                        breakProgress = tpf;
                        System.out.println("Started breaking " + voxelWorld.getPalette().get(blockId).getName() +
                                         " (hardness: " + hardness + "s)");
                    }
                } else {
                    // Player released break button - reset progress
                    if (targetBlock != null) {
                        System.out.println("✗ Breaking cancelled");
                        targetBlock = null;
                        breakProgress = 0.0f;
                    }
                }
            } else {
                // Not looking at any block - reset progress
                if (targetBlock != null) {
                    targetBlock = null;
                    breakProgress = 0.0f;
                }
            }
        }

        if (input != null && input.consumeToggleShadingRequested()) {
            voxelWorld.toggleRenderDebug();
        }
    }

    @Override
    protected void cleanup(Application app) {
        if (worldNode != null) {
            // Remove all physics controls under worldNode
            worldNode.depthFirstTraversal(spatial -> {
                RigidBodyControl rbc = spatial.getControl(RigidBodyControl.class);
                if (rbc != null) {
                    physicsSpace.remove(rbc);
                    spatial.removeControl(rbc);
                }
            });
            worldNode.removeFromParent();
            worldNode = null;
        }
    }

    @Override
    protected void onEnable() { }

    @Override
    protected void onDisable() { }
}
