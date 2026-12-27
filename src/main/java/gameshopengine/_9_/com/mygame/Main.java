package gameshopengine._9_.com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.export.binary.BinaryLoader;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Ray;
import com.jme3.math.Triangle;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.math.Vector4f;
import com.jme3.renderer.RenderManager;
import com.jme3.scene.CameraNode;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.control.CameraControl;
import com.jme3.scene.control.CameraControl.ControlDirection;
import com.jme3.scene.mesh.IndexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;
import com.jme3.util.BufferUtils;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;

/**
 * This is the Main Class of your Game. You should only do initialization here.
 * Move your Logic into AppStates or Controls
 * @author normenhansen
 */
public class Main extends SimpleApplication {

    // Define the offset relative to the camera (X = right, Y = up, Z = forward in jME3)
//private final Vector3f localOffset = new Vector3f(0.5f, -0.3f, 5.5f);
//private final Vector3f worldPos = new Vector3f(1,0,-1);
public CameraNode camNode;
//public CurrencySurface surface;
    
    
    
    // Offset in camera-local space: right +0.4, down -0.3, forward +1.5
    private final Vector3f localOffset = new Vector3f(0.4f, -0.3f, 1.5f);
 
    public CurrencySurface surface;
    
    public GameShopDoc doc;
    
    public CurrencySurface redAnalogHub;
    public CurrencySurface greenAnalogHub;
    public CurrencySurface blueAnalogHub;
    
    public CurrencySurface redAnalogStick;
    public CurrencySurface greenAnalogStick;
    public CurrencySurface blueAnalogStick;
    
    public CurrencyMesh superCube;
    
    public boolean isHoldingClick;
    
    public Main(){
    
    }
    
    
    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setResolution(700, 400);
        settings.setFullscreen(true); // false = windowed (default), true = fullscreen
        settings.setTitle("My Game");

        Main app = new Main();
        app.setSettings(settings);
        app.setShowSettings(false); // skip the startup settings dialog if desired
        app.start();
    }
    
    private final ActionListener clickActionListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (isPressed){
            
                isHoldingClick = true;
                System.out.println("Down");
                App.clickNames.add(name);
               
            }
//            if (name.equals("ClickMesh") && isPressed) {
//                pickMeshAtCursor(true);
//                isHoldingClick = true;
//            } else 
                if (!isPressed){
            
                    isHoldingClick = false;
                   System.out.println("Up");
                   if (App.clickNames.contains(name)){
                   
                       App.clickNames.remove(name);
                   }
                   App.player.bake();
            }
        }
    };
    
    
    
    private final AnalogListener clickAnalogListener = new AnalogListener() {
//        @Override
//        public void onAction(String name, boolean isPressed, float tpf) {
//            if (name.equals("ClickMesh") && isPressed) {
//                pickMeshAtCursor();
//            }
//        }

        @Override
        public void onAnalog(String name, float value, float tpf) {
        //    throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
      //  if (App.analogTPF >= 0.25f){
        if (name.equals("ClickMesh")) {
                pickMeshAtCursor(false);
            
        }
     //   }
//        App.analogTPF += tpf;
//        if (App.analogTPF >= 0.25f){
//        
//            App.analogTPF = 0;
//         
//         }           
        
        }
    };

    @Override
    public void simpleInitApp() {
        
        App app = new App(this);
        checkRAM();
        
      
        assetManager.registerLoader(BinaryLoader.class, "atms");
        
        App.clickNames = new HashSet<>();
         
        this.viewPort.setBackgroundColor(ColorRGBA.Green);
       // this.setDisplayStatView(false);
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
        
        // Bind left mouse click
        inputManager.addMapping("ClickMesh", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addListener(clickActionListener, "ClickMesh");
        
        inputManager.addListener(clickAnalogListener, "ClickMesh");
        
        inputManager.addMapping("Shift", new KeyTrigger(KeyInput.KEY_LSHIFT));
        inputManager.addListener(clickActionListener, "Shift");

        inputManager.addListener(clickAnalogListener, "Shift");
        //System.out.println("DeCasteljaus " + CurrencySurface.deCasteljaus(new Vector3f[]{new Vector3f(0,0,0), new Vector3f(1,0,0), new Vector3f(2,2,0), new Vector3f(3,1,0)}, 0.5f));
        
        ATMS atms = new ATMS(App.atmsSizeGameShopPlayer);
        // Loads "assets/Data/level1.sav"
//        ATMS loadAtms = (ATMS) assetManager.loadAsset("ATMS/Fonts/Default/L.font.atms");
//
//        atms.data = loadAtms.data;
        //atms.clear((byte)0, (byte)0, (byte)255, (byte)255);
        //atms.drawCircle(128, 128, 64, (byte)255, (byte)255, (byte)255, (byte)255);
       atms.update();
       
                       Vector3f[] corners = new Vector3f[8];
                corners[CurrencyMesh.BOTTOMLEFTBACK] = new Vector3f(-1,-1,-1);
                corners[CurrencyMesh.BOTTOMLEFTFRONT] = new Vector3f(-1,-1,1);
                corners[CurrencyMesh.BOTTOMRIGHTBACK] = new Vector3f(1,-1,-1);
                corners[CurrencyMesh.BOTTOMRIGHTFRONT] = new Vector3f(1,-1,1);
                corners[CurrencyMesh.TOPLEFTBACK] = new Vector3f(-1,1,-1);//
                corners[CurrencyMesh.TOPLEFTFRONT] = new Vector3f(-1,1,1);
                corners[CurrencyMesh.TOPRIGHTBACK] = new Vector3f(1,1,-1);
                corners[CurrencyMesh.TOPRIGHTFRONT] = new Vector3f(1,1,1);
                
                superCube = new CurrencyMesh(CurrencyMesh.genSurfaces(corners), "SuperCube");
//                {
//                
//                    @Override
//                    public void onClick(Vector2f uv){
//                    
//                        super.onClick(uv);
//                        System.out.println("Click");
//                    }
//                };
                //superCube.bake(true, false);
 
//<<<<<<< HEAD
              GameShopPlayer player = new GameShopPlayer(new CurrencyMesh[]{superCube}, "SuperCube");
               
//<<<<<<< HEAD
//<<<<<<< HEAD
//               
//               Vector3f[] corners1 = new Vector3f[8];
//        corners1[CurrencyMesh.BOTTOMLEFTBACK] = new Vector3f(-1, -1, 2);
//        corners1[CurrencyMesh.BOTTOMLEFTFRONT] = new Vector3f(-1, -1, 4);
//        corners1[CurrencyMesh.BOTTOMRIGHTBACK] = new Vector3f(1, -1, 2);
//        corners1[CurrencyMesh.BOTTOMRIGHTFRONT] = new Vector3f(1, -1, 4);
//        corners1[CurrencyMesh.TOPLEFTBACK] = new Vector3f(-1, 1, 2);//
//        corners1[CurrencyMesh.TOPLEFTFRONT] = new Vector3f(-1, 1, 4);
//        corners1[CurrencyMesh.TOPRIGHTBACK] = new Vector3f(1, 1, 2);
//        corners1[CurrencyMesh.TOPRIGHTFRONT] = new Vector3f(1, 1, 4);
//
//        CurrencyMesh superCube1 = new CurrencyMesh(CurrencyMesh.genSurfaces(corners1), "SuperCube1") {
//
//            @Override
//            public void onClick(Vector2f uv) {
//
//                super.onClick(uv);
//                System.out.println("Click");
//            }
//        };
//        
//        player.addCurrencyMesh(superCube1);
         
        player.bake();
        player.genMarkerGeometries();
        
        App.player = player;
        
        for (CurrencyMesh c: player.meshes.sequencedValues()){
        
            c.hideMarkerGeometries();
        } 
        
//=======
//>>>>>>> parent of abe1e81 (GameShopPlayer Complete.  Moving On To 3D Modeler)
//=======
//>>>>>>> parent of 01ff002 (Latest)
//=======
//>>>>>>> parent of 01ff002 (Latest)
                Box crossHair = new Box(0.1f, 0.1f, 0.1f);
        Geometry geom = new Geometry("CrossHair", crossHair);
        Material mat = new Material(App.app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Cyan);
        geom.setMaterial(mat);
       
        App.crossHairNode.attachChild(geom);
        geom.move(0, 0, -10);
        App.pivotNode.attachChild(App.crossHairNode);
        App.app.getRootNode().attachChild(App.pivotNode);
        
         camNode = new CameraNode("Aim", cam);

        camNode.setControlDir(ControlDirection.SpatialToCamera);

 

        App.docs.put("doc", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Doc"));
 
 
        App.docs.get("doc").words.add(new GameShopWord("CREATE", App.docs.get("doc").cursorIndex, new Vector3f(-7f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.CREATE);
                //System.out.println("GameShop Rules");
            }
        });
        App.docs.get("doc").registerWord("CREATE");
        
        App.docs.get("doc").words.add(new GameShopWord("MESH", App.docs.get("doc").cursorIndex, new Vector3f(-5f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.MESH);
                //System.out.println("GameShop Rules");
            }
        });
        App.docs.get("doc").registerWord("MESH");
        
        App.docs.get("doc").words.add(new GameShopWord("ATMS", App.docs.get("doc").cursorIndex, new Vector3f(-3f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            //
                App.selectMode(Mode.ATMS);
                //System.out.println("ATMS Rules");
            }
        });
        App.docs.get("doc").registerWord("ATMS");
        
        App.docs.get("doc").words.add(new GameShopWord("ANIMATE", App.docs.get("doc").cursorIndex, new Vector3f(-1f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.ANIMATE);
                //System.out.println("Animate Rules");
            }
        });
        App.docs.get("doc").registerWord("ANIMATE");
        
        App.docs.get("doc").words.add(new GameShopWord("SAVE", App.docs.get("doc").cursorIndex, new Vector3f(1f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.SAVE);
               // System.out.println("Save");
            }
        });
        App.docs.get("doc").registerWord("SAVE");
      
       
        
        App.docs.get("doc").words.add(new GameShopWord("LOAD", App.docs.get("doc").cursorIndex, new Vector3f(3f, 3.75f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.selectMode(Mode.LOAD);
            }
        });
        App.docs.get("doc").registerWord("LOAD");
        
        App.docs.get("doc").words.add(new GameShopWord("LOOKAT", App.docs.get("doc").cursorIndex, new Vector3f(-6.5f, -3.1f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                lookAtCurrentCurrencyMesh();
            }
        });
        App.docs.get("doc").registerWord("LOOKAT");

        App.docs.get("doc").words.add(new GameShopWord("FLATTEN", App.docs.get("doc").cursorIndex, new Vector3f(4.3f, -3.1f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                flattenCameraRotation();
            }
        });
        App.docs.get("doc").registerWord("FLATTEN");
        App.docs.get("doc").drawAllWords();

        App.docs.get("doc").bake(true);
        
        App.docs.put("create", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Create"));
 
        App.docs.get("create").words.add(new GameShopWord("NEWSUPERCUBE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Create New SuperCube");
                checkRAM();
                //
                
                Vector3f[] corners = new Vector3f[8];
                corners[CurrencyMesh.BOTTOMLEFTBACK] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(-1, -1, -1));
                corners[CurrencyMesh.BOTTOMLEFTFRONT] = App.crossHairNode.getChild(0).getWorldTranslation().add( new Vector3f(-1, -1, 1));
                corners[CurrencyMesh.BOTTOMRIGHTBACK] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(1, -1, -1));
                corners[CurrencyMesh.BOTTOMRIGHTFRONT] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(1, -1, 1));
                corners[CurrencyMesh.TOPLEFTBACK] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(-1, 1, -1));//
                corners[CurrencyMesh.TOPLEFTFRONT] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(-1, 1, 1));
                corners[CurrencyMesh.TOPRIGHTBACK] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(1, 1, -1));
                corners[CurrencyMesh.TOPRIGHTFRONT] = App.crossHairNode.getChild(0).getWorldTranslation().add(new Vector3f(1, 1, 1));

                CurrencyMesh newSuperCube = new CurrencyMesh(CurrencyMesh.genSurfaces(corners), "SuperCube_" + App.player.meshes.size());
                
//                {
//
//                    @Override
//                    public void onClick(Vector2f uv) {
//
//                        super.onClick(uv);
//                        System.out.println("Click");
//                    }
//                };
                
                App.player.addCurrencyMesh(newSuperCube);
                for (CurrencyMesh c : App.player.meshes.sequencedValues()) {

                    c.hideMarkerGeometries();
                }
                App.player.bake();
                App.player.genMarkerGeometries();
                if (App.mode == Mode.CREATE) {
                    App.selectMesh(newSuperCube);
                }
                  
            }
        });
        
        App.docs.get("create").registerWord("NEWSUPERCUBE");
        
        //  
        
        App.docs.get("create").words.add(new GameShopWord("DESELECT", App.docs.get("create").cursorIndex, new Vector3f(-7f, 0.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.deselectAllMarkerGeometries();
            }
        });
        App.docs.get("create").registerWord("DESELECT");
        
        App.docs.get("create").words.add(new GameShopWord("NEWPLANE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Create New Plane");
            }
        });
        App.docs.get("create").registerWord("NEWPLANE");
        
          
        //
//        
//        App.docs.get("create").words.add(new GameShopWord("NEWEYES", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Create New Eyes");
//            }
//        });
//        App.docs.get("create").registerWord("NEWEYES");
//        
//           
        //
        
        
//        App.docs.get("create").words.add(new GameShopWord("DUPLICATE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.5f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Duplicate");
//            }
//        });
//        App.docs.get("create").registerWord("DUPLICATE");
//        
//        
//        //
//        
//        
//        App.docs.get("create").words.add(new GameShopWord("DELETE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Delete");
//            }
//        });
//        App.docs.get("create").registerWord("DELETE");
//     
        App.docs.get("create").words.add(new GameShopWord("NEWEYES", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.0f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                System.out.println("Create New Eyes");
                checkRAM();
                Vector3f center = App.crossHairNode.getChild(0).getWorldTranslation();
                EyesMesh newEyes = new EyesMesh(center, 1.0f, "EyesMesh_" + App.player.meshes.size());

                App.player.addCurrencyMesh(newEyes);
                for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                    c.hideMarkerGeometries();
                }
                App.player.bake();
                App.player.genMarkerGeometries();
                if (App.mode == Mode.CREATE) {
                    App.selectMesh(newEyes);
                }
//                Vector3f center = App.crossHairNode.getChild(0).getWorldTranslation();
//                Vector3f[] corners = new Vector3f[8];
//                corners[CurrencyMesh.BOTTOMLEFTBACK] = center.add(new Vector3f(-2, -2, 0));
//                corners[CurrencyMesh.BOTTOMLEFTFRONT] = center.add(new Vector3f(2, -2, 0));
//                corners[CurrencyMesh.BOTTOMRIGHTBACK] = center.add(new Vector3f(-2, 2, 0));
//                corners[CurrencyMesh.BOTTOMRIGHTFRONT] = center.add(new Vector3f(2, 2, 0));
//                corners[CurrencyMesh.TOPLEFTBACK] = center.add(new Vector3f(4, -2, -0));
//                corners[CurrencyMesh.TOPLEFTFRONT] = center.add(new Vector3f(6, -2, 0));
//                corners[CurrencyMesh.TOPRIGHTBACK] = center.add(new Vector3f(4, 2, 0));
//                corners[CurrencyMesh.TOPRIGHTFRONT] = center.add(new Vector3f(6, 2, 0));
//
//                CurrencySurface[] eyeSurfaces = CurrencyMesh.genEyeSurfaces(corners, 1f, -1f);
//                CurrencyMesh newEyesCube = new CurrencyMesh(eyeSurfaces, "EyeCube_" + App.player.meshes.size());
//
//                App.player.addCurrencyMesh(newEyesCube);
//                for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
//                    c.hideMarkerGeometries();
//                }
//                App.player.bake();
//                App.player.genMarkerGeometries();
//                if (App.mode == Mode.CREATE) {
//                    App.selectMesh(newEyesCube);
//                }
//            }
            }});
        App.docs.get("create").registerWord("NEWEYES");
        
        App.docs.get("create").words.add(new GameShopWord("DUPLICATE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                if (App.selectedMesh == null || App.player == null) {
                    return;
                }
                System.out.println("Duplicate " + App.selectedMesh.address);
                checkRAM();

                Vector3f crosshairPos = App.crossHairNode.getChild(0).getWorldTranslation();
                String copyName = App.selectedMesh.address + "_Copy_" + App.player.meshes.size();
                CurrencyMesh copy = App.selectedMesh.duplicateAt(crosshairPos, copyName);
                if (copy == null) {
                    return;
                }

                App.player.addCurrencyMesh(copy);
                for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                    c.hideMarkerGeometries();
                }
                App.player.bake();
                App.player.genMarkerGeometries();
                if (App.mode == Mode.CREATE) {
                    App.selectMesh(copy);
                }
            }
        });
        App.docs.get("create").registerWord("DUPLICATE");

        App.docs.get("create").words.add(new GameShopWord("DELETE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.0f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                if (App.selectedMesh == null || App.player == null) {
                    return;
                }
                CurrencyMesh toDelete = App.selectedMesh;
                System.out.println("Delete " + toDelete.address);

                App.deselectAllMarkerGeometries();
                boolean removed = App.player.removeCurrencyMesh(toDelete);
                if (!removed) {
                    return;
                }

                CurrencyMesh nextSelection = App.player.meshes.isEmpty()
                        ? null
                        : App.player.meshes.sequencedValues().iterator().next();
                App.selectMesh(nextSelection);
            }
        });
        App.docs.get("create").registerWord("DELETE");
        
        App.docs.get("create").words.add(new GameShopWord("NEWPLANE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                System.out.println("Create New Plane");
                checkRAM();

                Vector3f center = App.crossHairNode.getChild(0).getWorldTranslation();
                PlaneMesh newPlane = new PlaneMesh(center, 2.0f, 0.0f, "PlaneMesh_" + App.player.meshes.size());

                App.player.addCurrencyMesh(newPlane);
                for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                    c.hideMarkerGeometries();
                }
                App.player.bake();
                App.player.genMarkerGeometries();
                if (App.mode == Mode.CREATE) {
                    App.selectMesh(newPlane);
                }
            }
        });
        App.docs.get("create").registerWord("NEWPLANE");
//        ```[cite:
//        3
//        , 6, 7]
//
//### Key Details
//        * **Flat XZ layout:
//         * * Every tile uses `start.y == end.y == center.y
//        `, keeping the 2×3 grid flat on the XZ plane without vertical walls[cite
//        : 4, 5].
//* **Independent ATMS & control points
//        :** Each tile gets its own cloned `Vector3f[]` and `ATMS` copy
//        , so all 6 slots remain separate in the ATMS tab[cite: 2, 4, 5].
//
//<FollowUp 
//        label = "Want adjacent 2x3 plane tiles to share edge MarkerGeometry handles like a welded sheet?" query = "Yes, weld adjacent edge control points in PlaneMesh.genMarkerGeometries() so neighboring tiles share one MarkerGeometry along seams." /
//                >
         App.docs.get("create").drawAllWords();
   
 
        App.docs.get("create").bake(true);
 
        App.docs.put("mesh", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Mesh"));
 
        App.docs.get("mesh").words.add(new GameShopWord("ROW", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                //System.out.println("Mesh Things");
//                for (MarkerGeometry m: App.selectedMarkerGeometries){
//                 
//                }

                  App.selectedMesh.selectRow();
            }
        });
        App.docs.get("mesh").registerWord("ROW");
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("COLUMN", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 2.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
                App.selectedMesh.selectColumn();
            }
        });
        App.docs.get("mesh").registerWord("COLUMN");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("ALL", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 2.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                //System.out.println("Mesh Things");
                App.selectedMesh.selectAll();
            }
        });
        App.docs.get("mesh").registerWord("ALL");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("CIRCLE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                if (App.selectedMarkerGeometries.size() == 16){
                
               System.out.println("Circle");
                    App.selectedMesh.makeCircle();
                    App.player.bake();
                }
                
                //App.selectMode(Mode.MESH);
                //System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("CIRCLE");
        
        
        // 
        
        App.docs.get("mesh").words.add(new GameShopWord("SPHERE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 1.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                if (App.selectedMarkerGeometries.size() == 98) {
                    App.selectedMesh.makeSphere();
                    App.player.bake();
                }
                //App.selectMode(Mode.MESH);
                //System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("SPHERE");
       
        App.docs.get("mesh").words.add(new GameShopWord("RANGE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 0.5f, 0f)) {

            @Override
            public void onClick(Vector2f uv) {

                App.selectedMesh.selectRange();
 //                if (App.selectedMarkerGeometries.size() == 98) {
//                    App.selectedMesh.makeSphere();
//                    App.player.bake();
//                }
                //App.selectMode(Mode.MESH);
                //System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("RANGE");
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("MOVE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
         //System.out.println(App.docs.get("mesh").cursorIndex);
        App.docs.get("mesh").registerWord("MOVE");
        //  System.out.println(App.docs.get("mesh").cursorIndex);
       
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("X", App.docs.get("mesh").cursorIndex, new Vector3f(-6.5f, -0.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            App.scaleMode = false;
                //App.selectMode(Mode.MESH);
                System.out.println("Move X");
                App.moveMode = MoveMode.X;
            }
        });
        App.docs.get("mesh").registerWord("X");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("Y", App.docs.get("mesh").cursorIndex, new Vector3f(-6f, -0.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
                System.out.println("Move Y");
                App.scaleMode = false;
                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
                App.moveMode = MoveMode.Y;
            }
        });
        App.docs.get("mesh").registerWord("Y");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("Z", App.docs.get("mesh").cursorIndex, new Vector3f(-5.5f, -0.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
                System.out.println("Move Z");
                App.scaleMode = false;
                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
                App.moveMode = MoveMode.Z;
            }
        });
        App.docs.get("mesh").registerWord("Z");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("FLIP", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, -1.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("FLIP");
        
        App.docs.get("mesh").words.add(new GameShopWord("X", App.docs.get("mesh").cursorIndex, new Vector3f(-6.5f, -1.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                if (App.selectedMesh != null) {
                    App.selectedMesh.flip(CurrencyMesh.FlipAxis.X);
                    App.player.bake();
                }
            }
        });
        App.docs.get("mesh").registerWord("X");

        App.docs.get("mesh").words.add(new GameShopWord("Y", App.docs.get("mesh").cursorIndex, new Vector3f(-6f, -1.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                if (App.selectedMesh != null) {
                    App.selectedMesh.flip(CurrencyMesh.FlipAxis.Y);
                    App.player.bake();
                }
            }
        });
        App.docs.get("mesh").registerWord("Y");

        App.docs.get("mesh").words.add(new GameShopWord("Z", App.docs.get("mesh").cursorIndex, new Vector3f(-5.5f, -1.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                if (App.selectedMesh != null) {
                    App.selectedMesh.flip(CurrencyMesh.FlipAxis.Z);
                    App.player.bake();
                }
            }
        });
        App.docs.get("mesh").registerWord("Z");
        //
        
//         App.docs.get("mesh").words.add(new GameShopWord("X", App.docs.get("mesh").cursorIndex, new Vector3f(-6.5f, -1.5f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
//            }
//        });
//        App.docs.get("mesh").registerWord("X");
//        
//        
//        //
//        
//         App.docs.get("mesh").words.add(new GameShopWord("Y", App.docs.get("mesh").cursorIndex, new Vector3f(-6f, -1.5f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
//            }
//        });
//        App.docs.get("mesh").registerWord("Y");
//        
//          App.docs.get("mesh").words.add(new GameShopWord("Z", App.docs.get("mesh").cursorIndex, new Vector3f(-5.5f, -1.5f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                //App.selectMode(Mode.MESH);
//                System.out.println("Mesh Things");
//            }
//        });
//        App.docs.get("mesh").registerWord("Z");
        
          App.docs.get("mesh").words.add(new GameShopWord("SCALE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, -2.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
                App.scaleMode = true;
                App.moveMode = MoveMode.NONE;
//                App.scaleMode = !App.scaleMode;
//                System.out.println("Scale Mode: " + App.scaleMode);
                //App.selectMode(Mode.MESH);
                //System.out.println("Scale");
            }
        });
        App.docs.get("mesh").registerWord("SCALE");
        
        //
        
         App.docs.get("mesh").drawAllWords();
 
 
        App.docs.get("mesh").bake(true);
        
//          App.docs.put("atms", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "ATMS"));
// 
//        App.docs.get("atms").words.add(new GameShopWord("ATMSSTUFFHERE", App.docs.get("atms").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                //App.selectMode(Mode.ATMS);
//                System.out.println("ATMS Stuff");
//            }
//        });
//        App.docs.get("atms").registerWord("ATMSSTUFFHERE");
        
        
       //  App.docs.get("atms").drawAllWords();
   
       
       // App.docs.get("atms").bake(true);
        
        // --- GameShopDoc section labels for ATMS Mode ---
        App.docs.put("atms", new GameShopDoc(
                CurrencySurface.genSurfaceVectors(new Vector3f(0, 0, 0), new Vector3f(4, 4, 0)),
                atms,
                "ATMS"));

        GameShopDoc atmsDoc = App.docs.get("atms");
        addDocWord(atmsDoc, "LEFTBRUSH", new Vector3f(-7.0f, 3.1f, 0f), null);
        addDocWord(atmsDoc, "CIRCLE", new Vector3f(-7.0f, 2.2f, 0f), uv -> App.atmsBrush.setShape(ATMSBrush.Shape.CIRCLE));
        addDocWord(atmsDoc, "SQUARE", new Vector3f(-7.0f, 1.7f, 0f), uv -> App.atmsBrush.setShape(ATMSBrush.Shape.SQUARE));
      //  addDocWord(atmsDoc, "COLOR", new Vector3f(-7.0f, 1.2f, 0f), null);
        addDocWord(atmsDoc, "SIZE", new Vector3f(-7.0f, 1.2f, 0f), null);
        addDocWord(atmsDoc, "RED", new Vector3f(-7.0f, 0.7f, 0f), null);
        addDocWord(atmsDoc, "GREEN", new Vector3f(-7.0f, 0.1f, 0f), null);
        addDocWord(atmsDoc, "BLUE", new Vector3f(-7.0f, -0.5f, 0f), null);
        addDocWord(atmsDoc, "ALPHA", new Vector3f(-7.0f, -1.1f, 0f), null);

        addDocWord(atmsDoc, "RIGHTSIDES", new Vector3f(4.2f, 3.1f, 0f), null);
        addDocWord(atmsDoc, "FRONT", new Vector3f(4.2f, 2.5f, 0f), null);
        addDocWord(atmsDoc, "BACK", new Vector3f(4.2f, 1.5f, 0f), null);
        addDocWord(atmsDoc, "LEFT", new Vector3f(4.2f, 0.5f, 0f), null);
        addDocWord(atmsDoc, "RIGHT", new Vector3f(4.2f, -0.5f, 0f), null);
        addDocWord(atmsDoc, "TOP", new Vector3f(4.2f, -1.5f, 0f), null);
        addDocWord(atmsDoc, "BOTTOM", new Vector3f(4.2f, -2.5f, 0f), null);

        atmsDoc.drawAllWords();
        atmsDoc.bake(true);

       App.atmsBrush = new ATMSBrush();
        // --- PivotNode ATMS UI (Left: Brush + RGBA sliders, Right: 6 Mesh Sides) ---
        App.brushPreviewPanel = new CurrencySurface(
                CurrencySurface.genSurfaceVectors(new Vector3f(-4.5f, 2.2f, 0f), new Vector3f(-3.3f, 3.4f, 0f)),
                App.atmsBrush.brushPreview,
                "ATMS Brush Preview");
        App.brushPreviewPanel.bake(true);
        App.atmsBrushPreviewSurface = App.brushPreviewPanel;
        App.atmsPivotNode.attachChild(App.brushPreviewPanel.geom);

        App.atmsPivotNode.attachChild(createSizeSliderSurface(-4.8f, 1.05f, -2.8f, 1.35f, App.atmsBrush.sizeSlider));
        App.atmsPivotNode.attachChild(createSliderSurface("RED", -4.8f, 0.55f, -2.8f, 0.85f, App.atmsBrush.redSlider));
        App.atmsPivotNode.attachChild(createSliderSurface("GREEN", -4.8f, -0.05f, -2.8f, 0.25f, App.atmsBrush.greenSlider));
        App.atmsPivotNode.attachChild(createSliderSurface("BLUE", -4.8f, -0.65f, -2.8f, -0.35f, App.atmsBrush.blueSlider));
        App.atmsPivotNode.attachChild(createSliderSurface("ALPHA", -4.8f, -1.25f, -2.8f, -0.95f, App.atmsBrush.alphaSlider));

        String[] sideNames = {"FRONT", "BACK", "LEFT", "RIGHT", "TOP", "BOTTOM"};
        int[] sideIds = {
            CurrencyMesh.FRONT, CurrencyMesh.BACK, CurrencyMesh.LEFT,
            CurrencyMesh.RIGHT, CurrencyMesh.TOP, CurrencyMesh.BOTTOM
        };

        float panelSize = 1.70f; // 2x width & 2x height (4x area vs. 0.85f)
        float colGap = 0.35f;
        float rowGap = 0.30f;
        float col0X = 2.1f;
        float col1X = col0X + panelSize + colGap;
        float topStartY = 3.1f;

        for (int i = 0; i < sideNames.length; i++) {
            final int side = sideIds[i];
            int col = i / 3; // 0: FRONT, BACK, LEFT | 1: RIGHT, TOP, BOTTOM
            int row = i % 3; // 0, 1, 2 (top to bottom)

            float xMin = (col == 0) ? col0X : col1X;
            float xMax = xMin + panelSize;
            float yTop = topStartY - (row * (panelSize + rowGap));
            float yBot = yTop - panelSize;

            ATMS panelCanvas = new ATMS(App.atmsSizeCurrencySurface);
            CurrencySurface sidePanel = new CurrencySurface(
                    CurrencySurface.genSurfaceVectors(new Vector3f(xMin, yBot, 0f), new Vector3f(xMax, yTop, 0f)),
                    panelCanvas,
                    "ATMS Side " + sideNames[i]) {
                @Override
                public void onClick(Vector2f uv) {
                    paintSidePanel(side, uv);
                }

                @Override
                public void onDrag(Vector2f uv) {
                    paintSidePanel(side, uv);
                }
            };
            sidePanel.bake(true);
            App.atmsSidePanels[side] = sidePanel;
            App.atmsPivotNode.attachChild(sidePanel.geom);
        }
//        String[] sideNames = {"FRONT", "BACK", "LEFT", "RIGHT", "TOP", "BOTTOM"};
//        int[] sideIds = {
//            CurrencyMesh.FRONT, CurrencyMesh.BACK, CurrencyMesh.LEFT,
//            CurrencyMesh.RIGHT, CurrencyMesh.TOP, CurrencyMesh.BOTTOM
//        };
//
//        for (int i = 0; i < sideNames.length; i++) {
//            final int side = sideIds[i];
//            float yTop = 3.1f - (i * 1.05f);
//            float yBot = yTop - 0.85f;
//            CurrencyMesh activeMesh = (App.selectedMesh != null) ? App.selectedMesh : superCube;
//            ATMS initialSideAtms = activeMesh.surfaces[side].atms;
//            ATMS panelCanvas = new ATMS(App.atmsSizeCurrencySurface);
//            CurrencySurface sidePanel = new CurrencySurface(
//                    CurrencySurface.genSurfaceVectors(new Vector3f(3.0f, yBot, 0f), new Vector3f(3.85f, yTop, 0f)),
//                    panelCanvas,
//                    "ATMS Side " + sideNames[i]) {
//                @Override
//                public void onClick(Vector2f uv) {
//                    paintSidePanel(side, uv);
//                }
//
//                @Override
//                public void onDrag(Vector2f uv) {
//                    paintSidePanel(side, uv);
//                }
//            };
//            sidePanel.bake(true);
//            App.atmsSidePanels[side] = sidePanel;
//            App.atmsPivotNode.attachChild(sidePanel.geom);
//            CurrencySurface sidePanel = new CurrencySurface(
//                    CurrencySurface.genSurfaceVectors(new Vector3f(3.0f, yBot, 0f), new Vector3f(3.85f, yTop, 0f)),
//                    initialSideAtms,
//                    "ATMS Side " + sideNames[i]) {
//                @Override
//                public void onClick(Vector2f uv) {
//                    paintSidePanel(side, uv);
////                    this.atms.update();
////                    this.bake(false);
//                }
//
//                @Override
//                public void onDrag(Vector2f uv) {
//                    paintSidePanel(side, uv);
////                    this.atms.update();
////                    this.bake(false);
//                }
//            };
//            sidePanel.bake(true);
//            App.atmsPivotNode.attachChild(sidePanel.geom);
//        }
          App.docs.put("animate", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Animate"));
 
        App.docs.get("animate").words.add(new GameShopWord("ANIMATESTUFFHERE", App.docs.get("animate").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
               // App.selectMode(Mode.ANIMATE);
                System.out.println("Animate Stuff");
            }
        });
        App.docs.get("animate").registerWord("ANIMATESTUFFHERE");
        
        
         App.docs.get("animate").drawAllWords();
  
 
        App.docs.get("animate").bake(true);
        
          App.docs.put("save", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Save"));
 
//        App.docs.get("save").words.add(new GameShopWord("SAVESTUFFHERE", App.docs.get("save").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                //App.selectMode(Mode.ATMS);
//                System.out.println("Save Stuff");
//            }
//        });
//        App.docs.get("save").registerWord("SAVESTUFFHERE");
        
        
        // App.docs.get("save").drawAllWords();
 
 
        //App.docs.get("save").bake(true);
   
     
        GameShopDoc saveDoc = new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0, 0, 0), new Vector3f(4, 4, 0)), atms, "Save");
        App.docs.put("save", saveDoc);

        addDocWord(saveDoc, "SAVECURRENCYSURFACES", new Vector3f(-7f, 3.0f, 0f), uv -> App.saveLoadManager.saveCurrencySurfaces());
        addDocWord(saveDoc, "SAVEATMS", new Vector3f(-7f, 2.3f, 0f), uv -> App.saveLoadManager.saveATMS());
        addDocWord(saveDoc, "SAVECURRENCYMESHES", new Vector3f(-7f, 1.6f, 0f), uv -> App.saveLoadManager.saveCurrencyMeshes());
        addDocWord(saveDoc, "SAVEGAMESHOPPLAYER", new Vector3f(-7f, 0.9f, 0f), uv -> App.saveLoadManager.saveGameShopPlayer());
        addDocWord(saveDoc, "SAVEALL", new Vector3f(-7f, 0.2f, 0f), uv -> App.saveLoadManager.saveAll());

        saveDoc.drawAllWords();
        saveDoc.bake(true);
        
        
        App.selectors.put(Mode.CREATE, App.docs.get("create"));
        App.selectors.put(Mode.ATMS, App.docs.get("atms"));
        App.selectors.put(Mode.MESH, App.docs.get("mesh"));
        App.selectors.put(Mode.ANIMATE, App.docs.get("animate"));
        App.selectors.put(Mode.SAVE, App.docs.get("save"));
        App.selectors.put(Mode.LOAD, buildLoadDoc(atms));

        
        App.crossHairNode.attachChild(App.docs.get("doc").geom);
        for (GameShopDoc docs: App.selectors.values()){
        
            
 
            App.crossHairNode.attachChild(docs.geom);
        }
   
       
        
       ATMS whiteCircle = new ATMS(256,256);
       whiteCircle.drawCircle(128, 128, 128, (byte)255, (byte)255, (byte)255, (byte)128);
       whiteCircle.update();
       
       redAnalogHub = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(-4f,-4f,-1), new Vector3f(-2f, -2f,-1)), whiteCircle, "Red Analog Hub"){
           @Override
           public void onDrag(Vector2f uv) {
//            //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Dragged Red Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
               //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
               float speed = 0.01f;
               float strafeInput = uv.x - 0.5f;   // right (+), left (-)
               float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

               // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
               Vector3f forward = cam.getDirection().clone();
               forward.y = 0f;
               if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                   forward.normalizeLocal();
               } else {
                   forward.set(0f, 0f, -1f);
               }

               // Camera right vector in a right-handed Y-up space
               Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();

               Vector3f moveDelta = right.mult(strafeInput * speed)
                       .addLocal(forward.mult(forwardInput * speed));

             //  App.crossHairNode.move(moveDelta);
               App.pivotNode.move(moveDelta);
               redAnalogStick.geom.setLocalTranslation(redAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

           }

            @Override
            public void onClick(Vector2f uv) {
              //  super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Clicked Red Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
                //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
                float speed = 0.01f;
                float strafeInput = uv.x - 0.5f;   // right (+), left (-)
                float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

                // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
                Vector3f forward = cam.getDirection().clone();
                forward.y = 0f;
                if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                    forward.normalizeLocal();
                } else {
                    forward.set(0f, 0f, -1f);
                }

                // Camera right vector in a right-handed Y-up space
                Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();

                Vector3f moveDelta = right.mult(strafeInput * speed)
                        .addLocal(forward.mult(forwardInput * speed));

             //   App.crossHairNode.move(moveDelta);
                App.pivotNode.move(moveDelta);
                redAnalogStick.geom.setLocalTranslation(redAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

            }
           
           
       };
       redAnalogHub.bake(true);
       greenAnalogHub = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(-1f, -4f, -1), new Vector3f(1f, -2f, -1)), whiteCircle, "Green Analog Hub"){
            @Override
            public void onDrag(Vector2f uv) {
//            //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Dragged Green Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
                //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
                float speed = 0.01f;
                float strafeInput = uv.x - 0.5f;   // right (+), left (-)
                float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

                // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
                Vector3f forward = cam.getDirection().clone();
                forward.y = 0f;
                if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                    forward.normalizeLocal();
                } else {
                    forward.set(0f, 0f, -1f);
                }

                // Camera right vector in a right-handed Y-up space
                Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();
                Vector3f up = forward.cross(Vector3f.UNIT_X).normalizeLocal();
                Vector3f moveDelta = up.mult(strafeInput * speed)
                        .addLocal(forward.mult(forwardInput * speed));

               // Vector3f finalMoveDelta = moveDelta.mult(-10f);
                
                Vector3f finalMoveDelta = new Vector3f().add(moveDelta.mult(10));
                App.pivotNode.rotate(forwardInput * speed, strafeInput * -speed, 0);

                //App.crossHairNode.rotate(finalMoveDelta.x, finalMoveDelta.y, finalMoveDelta.z);
                greenAnalogStick.geom.setLocalTranslation(greenAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

            }

            @Override
            public void onClick(Vector2f uv) {
                //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Clicked Green Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
                //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
                float speed = 0.01f;
                float strafeInput = uv.x - 0.5f;   // right (+), left (-)
                float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

                // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
                Vector3f forward = cam.getDirection().clone();
                forward.y = 0f;
                if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                    forward.normalizeLocal();
                } else {
                    forward.set(0f, 0f, -1f);
                }

                // Camera right vector in a right-handed Y-up space
                Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();
                Vector3f up = forward.cross(Vector3f.UNIT_X).normalizeLocal();
                Vector3f moveDelta = up.mult(strafeInput * speed)
                        .addLocal(forward.mult(forwardInput * speed));

                //App.crossHairNode.move(moveDelta.mult(-1));
                Vector3f finalMoveDelta = new Vector3f().add(moveDelta.mult(10));
                //App.crossHairNode.rotate(strafeInput * speed, forwardInput * speed, 0);
                App.pivotNode.rotate(forwardInput * speed, strafeInput * -speed, 0);

                greenAnalogStick.geom.setLocalTranslation(greenAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

            }

        };
       greenAnalogHub.bake(true);
       blueAnalogHub = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(2f, -4f, -1), new Vector3f(4f, -2f, -1)), whiteCircle, "Blue Analog Hub"){
           @Override
           public void onDrag(Vector2f uv) {
//            //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Dragged Blue Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
               //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
               float speed = 0.01f;
               float strafeInput = uv.x - 0.5f;   // right (+), left (-)
               float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

               // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
               Vector3f forward = cam.getDirection().clone();
               forward.y = 0f;
               if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                   forward.normalizeLocal();
               } else {
                   forward.set(0f, 0f, -1f);
               }

               // Camera right vector in a right-handed Y-up space
               Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();

               Vector3f up = forward.cross(Vector3f.UNIT_X).normalizeLocal();

               Vector3f moveDelta = right.mult(strafeInput * speed)
                       .addLocal(up.mult(forwardInput * -speed));

               //App.crossHairNode.move(moveDelta);
               App.pivotNode.move(moveDelta);
               blueAnalogStick.geom.setLocalTranslation(blueAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

           }

            @Override
            public void onClick(Vector2f uv) {
              //  super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                //    super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Clicked Blue Analog" + uv);
//                App.crossHairNode.move((uv.x - 0.5f) * 0.01f, 0, (uv.y - 0.5f) * 0.01f);
                //redAnalogStick.geom.move(uv.x - 0.5f, 0, uv.y - 0.5f);
                float speed = 0.01f;
                float strafeInput = uv.x - 0.5f;   // right (+), left (-)
                float forwardInput = (uv.y - 0.5f); // up on stick -> forward (+)

                // Flatten camera forward onto XZ plane so pitch doesn't push movement into the ground/sky
                Vector3f forward = cam.getDirection().clone();
                forward.y = 0f;
                if (forward.lengthSquared() > FastMath.FLT_EPSILON) {
                    forward.normalizeLocal();
                } else {
                    forward.set(0f, 0f, -1f);
                }

                // Camera right vector in a right-handed Y-up space
                Vector3f right = forward.cross(Vector3f.UNIT_Y).normalizeLocal();
                Vector3f up = forward.cross(Vector3f.UNIT_X).normalizeLocal();

                Vector3f moveDelta = right.mult(strafeInput * speed)
                        .addLocal(up.mult(forwardInput * -speed));

               // App.crossHairNode.move(moveDelta);
                App.pivotNode.move(moveDelta);
                blueAnalogStick.geom.setLocalTranslation(blueAnalogHub.geom.getLocalTranslation().add(new Vector3f(strafeInput, forwardInput * 1, 0)));//.move(strafeInput * speed, forwardInput * -speed, 0);

            }
           
           
       };
       blueAnalogHub.bake(true);
       
         ATMS redCircle = new ATMS(256, 256);
        redCircle.drawCircle(128, 128, 128, (byte) 255, (byte) 0, (byte) 0, (byte) 128);
        redCircle.update();

        redAnalogStick = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(-3.5f, -3.5f, -1), new Vector3f(-2.5f, -2.5f, -1)), redCircle, "Red Analog Stick");
        redAnalogStick.bake(true);
        
        ATMS greenCircle = new ATMS(256, 256);
        greenCircle.drawCircle(128, 128, 128, (byte) 0, (byte) 255, (byte) 0, (byte) 128);
        greenCircle.update();
        
        greenAnalogStick = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(-0.5f, -3.5f, -1), new Vector3f(0.5f, -2.5f, -1)), greenCircle, "Green Analog Stick");
        greenAnalogStick.bake(true);
        
        ATMS blueCircle = new ATMS(256, 256);
        blueCircle.drawCircle(128, 128, 128, (byte) 0, (byte) 0, (byte) 255, (byte) 128);
        blueCircle.update();
        
        blueAnalogStick = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(2.5f, -3.5f, -1), new Vector3f(3.5f, -2.5f, -1)), blueCircle, "Blue Analog Stick");
        blueAnalogStick.bake(true);
        
        float[] eulerAngles = new float[3];
        cam.getRotation().toAngles(eulerAngles);
        
        float[] analogEulerAngles = new float[3];
        greenAnalogStick.geom.getLocalRotation().toAngles(analogEulerAngles);
//        System.out.println("Cam Location " + cam.getLocation());
//        System.out.println("Cam Direction " + cam.getDirection());
//        System.out.println("Cam Rotation x:" +  eulerAngles[0] * FastMath.RAD_TO_DEG + "degrees y:" + eulerAngles[1] * FastMath.RAD_TO_DEG + "degrees z:" + eulerAngles[2] * FastMath.RAD_TO_DEG);
//        System.out.println("CurrencySurface Location " + greenAnalogStick.geom.getLocalTranslation());
//        System.out.println("CurrencySurface Rotation x:" + analogEulerAngles[0] * FastMath.RAD_TO_DEG + "degrees y:" + analogEulerAngles[1] * FastMath.RAD_TO_DEG + "degrees z:" + analogEulerAngles[2] * FastMath.RAD_TO_DEG);
//        
System.out.println("Pivot Node " + App.pivotNode.getLocalTranslation());
System.out.println("CrossHair Node " + App.crossHairNode.getLocalTranslation());

       // App.surfaceCollisions.put(redAnalogHub.geom, redAnalogHub);
         
       App.crossHairNode.attachChild(camNode);
        
       App.crossHairNode.attachChild(redAnalogStick.geom);
       App.crossHairNode.attachChild(greenAnalogStick.geom);
       App.crossHairNode.attachChild(blueAnalogStick.geom);
       
        App.crossHairNode.attachChild(redAnalogHub.geom);
        App.crossHairNode.attachChild(greenAnalogHub.geom);
        App.crossHairNode.attachChild(blueAnalogHub.geom);

// Offset behind and above the player, then aim toward the player
        camNode.setLocalTranslation(new Vector3f(0f, 0f, 10f));
        camNode.lookAt(App.crossHairNode.getWorldTranslation(), Vector3f.UNIT_Y);
   
        App.selectMode(Mode.CREATE);
        checkRAM();
        for (Geometry g: App.surfaceCollisions.keySet()){
        
            System.out.println(g.getName());
        }
        
//        System.out.println("Meshes" + App.player.meshes.firstEntry().getValue().);
    }
    
    public CollisionResult includeClosestGeometry(CollisionResults results){
   
        CollisionResults tempResults = new CollisionResults();
        int tempIndex = 0;
        // System.out.println("Results " + results.size());
       
        if (results.size() > 0){
            for (int i = 0; i < results.size(); i++){
            
                if (App.surfaceCollisions.containsKey(results.getCollision(i).getGeometry())){
                
                    //tempResults.
                    //CollisionResult result = new CollisionResult(results.getCollision(i).getContactPoint(),results.getCollision(i).getDistance());
                    tempResults.addCollision(results.getCollision(i));
                } 
                
                if (App.meshCollisions.containsKey(results.getCollision(i).getGeometry())) {

                    //tempResults.
                    //CollisionResult result = new CollisionResult(results.getCollision(i).getContactPoint(),results.getCollision(i).getDistance());
                    tempResults.addCollision(results.getCollision(i));
                }
                
                if (App.playerCollisions.containsKey(results.getCollision(i).getGeometry())) {

                    //tempResults.
                    //CollisionResult result = new CollisionResult(results.getCollision(i).getContactPoint(),results.getCollision(i).getDistance());
                    tempResults.addCollision(results.getCollision(i));
                }
                if (App.markerCollisions.containsKey(results.getCollision(i).getGeometry())) {

                    //tempResults.
                    //CollisionResult result = new CollisionResult(results.getCollision(i).getContactPoint(),results.getCollision(i).getDistance());
                    tempResults.addCollision(results.getCollision(i));
                }
            }
//        CollisionResult closest = results.getClosestCollision();
//        Geometry hitGeom = closest.getGeometry();
//        if (!App.surfaceCollisions.containsKey(hitGeom)){
//        
//            results.
//        }
        }
        
       // System.out.println("TempResults " + tempResults.size());
        return tempResults.getClosestCollision();
    }
    
    private void pickMeshAtCursor(boolean click) {
        //System.out.println("Clicking");
        // 1. Get current 2D mouse position in screen pixels
        Vector2f click2d = inputManager.getCursorPosition();

        // 2. Convert screen coordinates (with z=0 near plane, z=1 far plane) into 3D world space
        Vector3f click3d = cam.getWorldCoordinates(new Vector2f(click2d.x, click2d.y), 0f).clone();
        Vector3f farPoint = cam.getWorldCoordinates(new Vector2f(click2d.x, click2d.y), 1f);
        Vector3f direction = farPoint.subtractLocal(click3d).normalizeLocal();

        // 3. Build the ray and check collisions against rootNode (or a specific Node/Geometry)
        Ray ray = new Ray(click3d, direction);
        
        CollisionResults results = new CollisionResults();
       
        rootNode.collideWith(ray, results);

       // System.out.println(results.size());
        if (results.size() > 0) {
        CollisionResult closest = includeClosestGeometry(results); //results.getClosestCollision();
        if (closest == null){
        
            return;
        }
        Geometry hitGeom = closest.getGeometry();
        
        //System.out.println(hitGeom.getName());
        Mesh hitMesh = hitGeom.getMesh();
        int triIndex = closest.getTriangleIndex();

        // 3. Get the 3 vertex indices of the hit triangle
        IndexBuffer ib = hitMesh.getIndexBuffer();
        int i0 = ib.get(triIndex * 3);
        int i1 = ib.get(triIndex * 3 + 1);
        int i2 = ib.get(triIndex * 3 + 2);

        // 4. Get vertex positions in Local Space
        FloatBuffer posBuf = hitMesh.getFloatBuffer(VertexBuffer.Type.Position);
        Vector3f v0 = new Vector3f();
        Vector3f v1 = new Vector3f();
        Vector3f v2 = new Vector3f();
        BufferUtils.populateFromBuffer(v0, posBuf, i0);
        BufferUtils.populateFromBuffer(v1, posBuf, i1);
        BufferUtils.populateFromBuffer(v2, posBuf, i2);

        // 5. Convert world contact point to Local Space
        Vector3f localContact = hitGeom.worldToLocal(closest.getContactPoint(), null);

        // 6. Compute barycentric weights (stored in x, y, z of baryCoords)
        Vector3f baryCoords = getBarycentric(localContact, v0, v1, v2);

        // 7. Fetch the 3 UV coordinates from TexCoord buffer
        FloatBuffer uvBuf = hitMesh.getFloatBuffer(VertexBuffer.Type.TexCoord2);
        Vector2f uv0 = new Vector2f();
        Vector2f uv1 = new Vector2f();
        Vector2f uv2 = new Vector2f();
        BufferUtils.populateFromBuffer(uv0, uvBuf, i0);
        BufferUtils.populateFromBuffer(uv1, uvBuf, i1);
        BufferUtils.populateFromBuffer(uv2, uvBuf, i2);

       

        // 8. Interpolate final UV: (uv0 * bary.x) + (uv1 * bary.y) + (uv2 * bary.z)
        float u = uv0.x * baryCoords.x + uv1.x * baryCoords.y + uv2.x * baryCoords.z;
        float v = uv0.y * baryCoords.x + uv1.y * baryCoords.y + uv2.y * baryCoords.z;

       // System.out.println("UV " + new Vector2f(u, v));
        
        if (click){
        
            //superCube.onClick(new Vector2f(u,v));
            if (App.markerCollisions.containsKey(hitGeom)) {
                App.markerCollisions.get(hitGeom).onClick(new Vector2f(u, v));
            }
            else if (App.surfaceCollisions.containsKey(hitGeom)){
            App.surfaceCollisions.get(hitGeom).onClick(new Vector2f(u, v));
            } 
            else if (App.meshCollisions.containsKey(hitGeom)){
            App.meshCollisions.get(hitGeom).onClick(new Vector2f(u, v));

            } 
            else if (App.playerCollisions.containsKey(hitGeom)) {
                App.playerCollisions.get(hitGeom).onClick(new Vector2f(u, v));

            }
        } else {
            if (App.markerCollisions.containsKey(hitGeom)) {
                App.markerCollisions.get(hitGeom).onDrag(new Vector2f(u, v));
            }
            else if (App.surfaceCollisions.containsKey(hitGeom)) {
                App.surfaceCollisions.get(hitGeom).onDrag(new Vector2f(u, v));
            } 
            else if (App.meshCollisions.containsKey(hitGeom)) {
                App.meshCollisions.get(hitGeom).onDrag(new Vector2f(u, v));

            } else if (App.playerCollisions.containsKey(hitGeom)) {
                App.playerCollisions.get(hitGeom).onDrag(new Vector2f(u, v));

            }
            
        }
    }

   
    }
    
    public void shiftClick(){
    
        //Vector2f click2d = inputManager.getCursorPosition();

        //System.out.println("CD " + cursorDerivative);
        if (App.moveMode == MoveMode.X){
        
            if (cursorDerivative.x != 0){
            
                for (MarkerGeometry m: App.selectedMarkerGeometries){
                
                    m.move(cursorDerivative.x / 100f, 0, 0);
                }
                App.player.initGameShopPlayer();
                App.player.bake();
            }  
        }
        if (App.moveMode == MoveMode.Y) {

            if (cursorDerivative.y != 0) {

                for (MarkerGeometry m : App.selectedMarkerGeometries) {

                    m.move(0, cursorDerivative.y / 100f, 0);
                }
                App.player.initGameShopPlayer();
                App.player.bake();
            }
        }
        if (App.moveMode == MoveMode.Z) {

            if (cursorDerivative.y != 0) {

                for (MarkerGeometry m : App.selectedMarkerGeometries) {

                    m.move(0, 0, cursorDerivative.y / 100f);
                }
                App.player.initGameShopPlayer();
                App.player.bake();
            }
        }
    }

    
    float tpf = 0;
    public Vector2f previousCursorPosition = null;
    public Vector2f cursorDerivative;
    @Override
    public void simpleUpdate(float tpf) {
        
        this.tpf += tpf;
        
        Vector2f current = inputManager.getCursorPosition();

        if (previousCursorPosition == null) {
            previousCursorPosition = current.clone(); // Avoids initial spike
        }
        
     
//        cursorDx = current.x - prevCursorPos.x;
//        cursorDy = current.y - prevCursorPos.y;

        // Optional: true derivative (pixels per second)
//        float velX = (tpf > 0f) ? cursorDx / tpf : 0f;
//        float velY = (tpf > 0f) ? cursorDy / tpf : 0f;

        // Always clone() because jME3 may reuse the returned Vector2f instance
        
        if (this.tpf > 0.1f){
        if (isHoldingClick){
        
            holdClick();
        }
        cursorDerivative = current.subtract(previousCursorPosition);
        previousCursorPosition.set(current);

           
        
        this.tpf = 0f;
        }
//        doc.geom.setLocalTranslation(cam.getLocation().add(cam.getDirection().mult(4)));
//        doc.geom.setLocalRotation(cam.getRotation());
//        doc.geom.rotate(0, FastMath.DEG_TO_RAD * 180, 0);
//.add(new Quaternion().fromAngleAxis(FastMath.DEG_TO_RAD * 180, Vector3f.UNIT_Y)));
        
//        Vector3f camPos = cam.getLocation();
//        Quaternion camRot = cam.getRotation();
//
//        // Rotate the local offset by the camera's orientation, then add camera position
//        Vector3f worldOffset = camRot.mult(localOffset);
//        surface.geom.setLocalTranslation(camPos.add(worldOffset));
       // surface.geom.setLocalRotation(camRot);
        
        //TODO: add update code
//         // 1. Project the local offset from cameraNode into rootNode (world) space
//    camNode.localToWorld(localOffset, worldPos);
//    surface.geom.setLocalTranslation(worldPos);
//
//    // 2. Match the cameraNode's orientation
    //surface.geom.setLocalRotation(cam.get.getWorldRotation());
    }
    
    public void holdClick(){
    
        if (App.clickNames.contains("ClickMesh") && !App.clickNames.contains("Shift")){
        
        //System.out.println(isHoldingClick);
            pickMeshAtCursor(true);
        }
        
        if (App.clickNames.contains("ClickMesh") && App.clickNames.contains("Shift")) {

            System.out.println("Pressing Shift");
            
            if (App.scaleMode) {
                scale();
            } else {
                shiftClick();
            }
           // pickMeshAtCursor(true);
        }
        
    }

    @Override
    public void simpleRender(RenderManager rm) {
        //TODO: add render code
    }
    
    public static Vector3f getBarycentric(Vector3f p, Vector3f a, Vector3f b, Vector3f c) {
    Vector3f v0 = b.subtract(a);
    Vector3f v1 = c.subtract(a);
    Vector3f v2 = p.subtract(a);

    float d00 = v0.dot(v0);
    float d01 = v0.dot(v1);
    float d11 = v1.dot(v1);
    float d20 = v2.dot(v0);
    float d21 = v2.dot(v1);

    float denom = d00 * d11 - d01 * d01;
    if (denom == 0f) {
        return new Vector3f(1, 0, 0); // Fallback for degenerate triangle
    }

    float v = (d11 * d20 - d01 * d21) / denom;
    float w = (d00 * d21 - d01 * d20) / denom;
    float u = 1.0f - v - w;

    return new Vector3f(u, v, w);
}

    public static void checkRAM() {

        Runtime rt = Runtime.getRuntime();
        long usedMB = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long allocMB = rt.totalMemory() / (1024 * 1024);
        long maxMB = rt.maxMemory() / (1024 * 1024);
        System.out.println("MemCheck" + " used=" + usedMB + " MB alloc=" + allocMB + " MB max=" + maxMB + "MB");

    }
    
    public void scale() {
        if (cursorDerivative == null || App.selectedMarkerGeometries == null || App.selectedMarkerGeometries.isEmpty()) {
            return;
        }

        // Use horizontal cursor movement to scale outward (+) or inward (-)
        float deltaInput = cursorDerivative.x;
        if (deltaInput == 0f) {
            return;
        }

        // 1. Find the average position of the selected MarkerGeometries
        Vector3f average = new Vector3f();
        int count = 0;
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            if (m == null || m.markerGeom == null) {
                continue;
            }
            average.addLocal(m.markerGeom.getLocalTranslation());
            count++;
        }
        if (count == 0) {
            return;
        }
        average.divideLocal(count);

        // 2. Compute scale factor (clamped to prevent inverting or collapsing to 0)
        float scaleFactor = 1f + (deltaInput / 100f);
        scaleFactor = FastMath.clamp(scaleFactor, 0.1f, 3f);

        // 3. Move each marker relative to the selection average
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            if (m == null || m.markerGeom == null) {
                continue;
            }
            Vector3f currentPos = m.markerGeom.getLocalTranslation();
            Vector3f offset = currentPos.subtract(average);
            Vector3f targetPos = average.add(offset.mult(scaleFactor));
            Vector3f moveDelta = targetPos.subtract(currentPos);

            m.move(moveDelta.x, moveDelta.y, moveDelta.z);
        }

        if (App.player != null) {
            App.player.initGameShopPlayer();
            App.player.bake();
        }
    }
    
    private void addDocWord(GameShopDoc doc, String word, Vector3f pos, java.util.function.Consumer<Vector2f> action) {
        doc.words.add(new GameShopWord(word, doc.cursorIndex, pos) {
            @Override
            public void onClick(Vector2f uv) {
                if (action != null) {
                    action.accept(uv);
                }
            }
        });
        doc.registerWord(word);
    }

    private com.jme3.scene.Geometry createSliderSurface(
            String channel, float x0, float y0, float x1, float y1, ATMS sliderAtms) {
        CurrencySurface slider = new CurrencySurface(
                CurrencySurface.genSurfaceVectors(new Vector3f(x0, y0, 0f), new Vector3f(x1, y1, 0f)),
                sliderAtms,
                "ATMS Slider " + channel) {
            @Override
            public void onClick(Vector2f uv) {
                App.atmsBrush.setChannelFromUv(channel, uv);
                refreshATMSValueLabels();
            }

            @Override
            public void onDrag(Vector2f uv) {
                App.atmsBrush.setChannelFromUv(channel, uv);
                refreshATMSValueLabels();
            }
        };
        slider.bake(true);
        return slider.geom;
    }

    private void paintSidePanel(int side, Vector2f uv) {
        if (App.selectedMesh == null && App.player != null && !App.player.meshes.isEmpty()) {
            App.selectedMesh = App.player.meshes.sequencedValues().iterator().next();
        }
        if (App.selectedMesh == null) {
            return;
        }
        App.atmsBrush.paintMeshSide(App.selectedMesh, side, uv);
    }
    
    private static GameShopDoc buildLoadDoc(ATMS atms) {
        GameShopDoc loadDoc = new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0, 0, 0), new Vector3f(4, 4, 0)), atms, "Load");
        App.docs.put("load", loadDoc);

        // Show up to 10 folders/files in the current directory
        java.util.List<java.io.File> page = App.saveLoadManager.getCurrentPageEntries();
        for (int i = 0; i < page.size(); i++) {
            final java.io.File entry = page.get(i);
            float y = 3.0f - (i * 0.55f);
            String label = entry.getName().replaceAll("[^A-Za-z0-9._-]", "");
            loadDoc.words.add(new GameShopWord(label, loadDoc.cursorIndex, new Vector3f(-7f, y, 0f)) {
                @Override
                public void onClick(Vector2f uv) {
                    App.saveLoadManager.setSelectedEntry(entry);
                    System.out.println("Selected: " + entry.getName());
                }
            });
            loadDoc.registerWord(label);
        }

        // 5 Buttons on the bottom right
        loadDoc.words.add(new GameShopWord("NEXT10", loadDoc.cursorIndex, new Vector3f(4.0f, -0.5f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.saveLoadManager.next10();
                refreshLoadDoc();
            }
        });
        loadDoc.registerWord("NEXT10");

        loadDoc.words.add(new GameShopWord("PREVIOUS10", loadDoc.cursorIndex, new Vector3f(4.0f, -1.1f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.saveLoadManager.previous10();
                refreshLoadDoc();
            }
        });
        loadDoc.registerWord("PREVIOUS10");

        loadDoc.words.add(new GameShopWord("OPENFOLDER", loadDoc.cursorIndex, new Vector3f(4.0f, -1.7f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.saveLoadManager.openSelectedFolder();
                refreshLoadDoc();
            }
        });
        loadDoc.registerWord("OPENFOLDER");

        loadDoc.words.add(new GameShopWord("UPFOLDER", loadDoc.cursorIndex, new Vector3f(4.0f, -2.3f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.saveLoadManager.upFolder();
                refreshLoadDoc();
            }
        });
        loadDoc.registerWord("UPFOLDER");

        loadDoc.words.add(new GameShopWord("LOADFOLDER", loadDoc.cursorIndex, new Vector3f(4.0f, -2.9f, 0f)) {
            @Override
            public void onClick(Vector2f uv) {
                App.saveLoadManager.loadSelectedFolder();
            }
        });
        loadDoc.registerWord("LOADFOLDER");

        loadDoc.drawAllWords();
        loadDoc.bake(true);
        return loadDoc;
    }

    public static void refreshLoadDoc() {
        GameShopDoc oldDoc = App.docs.get("load");
        if (oldDoc != null && oldDoc.geom != null) {
            App.crossHairNode.detachChild(oldDoc.geom);
            App.surfaceCollisions.remove(oldDoc.geom);
        }
        ATMS baseAtms = new ATMS(App.atmsSizeGameShopPlayer);
        GameShopDoc updated = buildLoadDoc(baseAtms);
        App.selectors.put(Mode.LOAD, updated);
        if (App.mode == Mode.LOAD) {
            App.crossHairNode.attachChild(updated.geom);
        }
    }
    
    private com.jme3.scene.Geometry createSizeSliderSurface(
            float x0, float y0, float x1, float y1, ATMS sliderAtms) {
        CurrencySurface slider = new CurrencySurface(
                CurrencySurface.genSurfaceVectors(new Vector3f(x0, y0, 0f), new Vector3f(x1, y1, 0f)),
                sliderAtms,
                "ATMS Slider SIZE") {
            @Override
            public void onClick(Vector2f uv) {
                App.atmsBrush.setSizeFromUv(uv);
                refreshATMSValueLabels();
            }

            @Override
            public void onDrag(Vector2f uv) {
                App.atmsBrush.setSizeFromUv(uv);
                refreshATMSValueLabels();
            }
        };
        slider.bake(true);
        return slider.geom;
    }
    
    public static void refreshATMSValueLabels() {
    if (App.app == null || App.atmsBrush == null) {
        return;
    }
    Main mainApp = (Main) App.app;
    GameShopDoc oldDoc = App.docs.get("atms");
    if (oldDoc != null && oldDoc.geom != null) {
        App.crossHairNode.detachChild(oldDoc.geom);
        App.surfaceCollisions.remove(oldDoc.geom);
    }

    ATMS baseAtms = new ATMS(App.atmsSizeGameShopPlayer);
    GameShopDoc doc = new GameShopDoc(
            CurrencySurface.genSurfaceVectors(new Vector3f(0, 0, 0), new Vector3f(4, 4, 0)),
            baseAtms,
            "ATMS");
    App.docs.put("atms", doc);

    mainApp.addDocWord(doc, "LEFTBRUSH", new Vector3f(-7.0f, 3.1f, 0f), null);
    mainApp.addDocWord(doc, "CIRCLE", new Vector3f(-7.0f, 2.2f, 0f), uv -> App.atmsBrush.setShape(ATMSBrush.Shape.CIRCLE));
    mainApp.addDocWord(doc, "SQUARE", new Vector3f(-7.0f, 1.7f, 0f), uv -> App.atmsBrush.setShape(ATMSBrush.Shape.SQUARE));

    mainApp.addDocWord(doc, "SIZE", new Vector3f(-7.0f, 1.2f, 0f), null);
    mainApp.addDocWord(doc, String.valueOf(App.atmsBrush.radiusOrSize), new Vector3f(-2.5f, 1.2f, 0f), null);

    mainApp.addDocWord(doc, "RED", new Vector3f(-7.0f, 0.7f, 0f), null);
    mainApp.addDocWord(doc, String.valueOf(App.atmsBrush.red), new Vector3f(-2.5f, 0.7f, 0f), null);

    mainApp.addDocWord(doc, "GREEN", new Vector3f(-7.0f, 0.1f, 0f), null);
    mainApp.addDocWord(doc, String.valueOf(App.atmsBrush.green), new Vector3f(-2.5f, 0.1f, 0f), null);

    mainApp.addDocWord(doc, "BLUE", new Vector3f(-7.0f, -0.5f, 0f), null);
    mainApp.addDocWord(doc, String.valueOf(App.atmsBrush.blue), new Vector3f(-2.5f, -0.5f, 0f), null);

    mainApp.addDocWord(doc, "ALPHA", new Vector3f(-7.0f, -1.1f, 0f), null);
    mainApp.addDocWord(doc, String.valueOf(App.atmsBrush.alpha), new Vector3f(-2.5f, -1.1f, 0f), null);

//    mainApp.addDocWord(doc, "RIGHTSIDES", new Vector3f(4.2f, 3.1f, 0f), null);
//    mainApp.addDocWord(doc, "FRONT", new Vector3f(4.2f, 2.5f, 0f), null);
//    mainApp.addDocWord(doc, "BACK", new Vector3f(4.2f, 1.5f, 0f), null);
//    mainApp.addDocWord(doc, "LEFT", new Vector3f(4.2f, 0.5f, 0f), null);
//    mainApp.addDocWord(doc, "RIGHT", new Vector3f(4.2f, -0.5f, 0f), null);
//    mainApp.addDocWord(doc, "TOP", new Vector3f(4.2f, -1.5f, 0f), null);
//    mainApp.addDocWord(doc, "BOTTOM", new Vector3f(4.2f, -2.5f, 0f), null);

        mainApp.addDocWord(doc, "RIGHTSIDES", new Vector3f(2.1f, 3.35f, 0f), null);

// Column 1: FRONT, BACK, LEFT
        mainApp.addDocWord(doc, "FRONT", new Vector3f(2.1f, 2.85f, 0f), null);
       mainApp.addDocWord(doc, "BACK", new Vector3f(2.1f, 0.85f, 0f), null);
        mainApp.addDocWord(doc, "LEFT", new Vector3f(2.1f, -1.15f, 0f), null);

// Column 2: RIGHT, TOP, BOTTOM
        mainApp.addDocWord(doc, "RIGHT", new Vector3f(4.15f, 2.85f, 0f), null);
        mainApp.addDocWord(doc, "TOP", new Vector3f(4.15f, 0.85f, 0f), null);
        mainApp.addDocWord(doc, "BOTTOM", new Vector3f(4.15f, -1.15f, 0f), null);
        
    doc.drawAllWords();
    doc.bake(true);

    App.selectors.put(Mode.ATMS, doc);
    if (App.mode == Mode.ATMS) {
        App.crossHairNode.attachChild(doc.geom);
    }
    
//        if (App.atmsBrushPreviewSurface != null
//                && App.atmsBrushPreviewSurface.geom != null
//                && App.atmsBrushPreviewSurface.geom.getMaterial() != null) {
//            App.atmsBrush.rebuildBrushPreview();
//            App.atmsBrushPreviewSurface.geom.getMaterial()
//                    .setTexture("ColorMap", App.atmsBrush.brushPreview.getTexture());
//        }
App.brushPreviewPanel.atms.update();
App.brushPreviewPanel.bake(false);
App.syncATMSBrushPreview();
}
    
//    private void lookAtCurrentCurrencyMesh() {
//    CurrencyMesh target = App.selectedMesh;
//    if (target == null && App.player != null && !App.player.meshes.isEmpty()) {
//        target = App.player.meshes.sequencedValues().iterator().next();
//    }
//    if (target == null) {
//        target = superCube;
//    }
//    if (target == null || target.geom == null) {
//        return;
//    }
//
//    Vector3f targetPos = (target.geom.getWorldBound() != null)
//            ? target.geom.getWorldBound().getCenter().clone()
//            : target.geom.getWorldTranslation().clone();
//
//    App.pivotNode.lookAt(targetPos, Vector3f.UNIT_Y);
//
//    // Keep camNode aligned if SpatialToCamera is driving cam each frame
////    Node parent = App.pivotNode.getParent();
////    if (parent != null) {
////        Quaternion localRot = parent.getWorldRotation().inverse().mult(App.pivotNode.getLocalRotation().);
////        App.pivotNode.setLocalRotation(localRot);
////    }
//}

    private void lookAtCurrentCurrencyMesh() {
        CurrencyMesh target = App.selectedMesh;
        if (target == null && App.player != null && !App.player.meshes.isEmpty()) {
            target = App.player.meshes.sequencedValues().iterator().next();
        }
        if (target == null) {
            target = superCube;
        }
        if (target == null || target.geom == null) {
            return;
        }

        Vector3f targetPos = (target.geom.getWorldBound() != null)
                ? target.geom.getWorldBound().getCenter().clone()
                : target.geom.getWorldTranslation().clone();

        Vector3f pivotPos = App.pivotNode.getWorldTranslation();
        Vector3f toTarget = targetPos.subtract(pivotPos);
        if (toTarget.lengthSquared() < FastMath.FLT_EPSILON) {
            return;
        }

        // Camera looks along -Z, so aim -Z toward targetPos (opposite of lookAt's +Z)
        Vector3f oppositeTarget = pivotPos.subtract(toTarget);
        App.pivotNode.lookAt(oppositeTarget, Vector3f.UNIT_Y);

        // Convert world lookAt rotation into parent-local space if pivotNode has a rotated parent
        Node parent = App.pivotNode.getParent();
        if (parent != null) {
            Quaternion localRot = parent.getWorldRotation().inverse().mult(App.pivotNode.getWorldRotation());
            App.pivotNode.setLocalRotation(localRot);
        }
    }
    
private void flattenCameraRotation() {
    // Green analog hub rotates App.pivotNode, and camNode uses ControlDirection.SpatialToCamera
    if (App.pivotNode != null) {
        App.pivotNode.setLocalRotation(new Quaternion());
    }
//    if (App.crossHairNode != null) {
//        App.crossHairNode.setLocalRotation(new Quaternion());
//    }
//    if (camNode != null) {
//        camNode.setLocalRotation(new Quaternion());
   // }
    //pivotNode.setRotation(new Quaternion());
}
}

