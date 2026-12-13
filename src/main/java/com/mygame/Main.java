package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.export.binary.BinaryLoader;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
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
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.control.CameraControl;
import com.jme3.scene.mesh.IndexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;
import com.jme3.util.BufferUtils;
import java.nio.FloatBuffer;
import java.util.HashMap;

/**
 * This is the Main Class of your Game. You should only do initialization here.
 * Move your Logic into AppStates or Controls
 * @author normenhansen
 */
public class Main extends SimpleApplication {

    // Define the offset relative to the camera (X = right, Y = up, Z = forward in jME3)
//private final Vector3f localOffset = new Vector3f(0.5f, -0.3f, 5.5f);
//private final Vector3f worldPos = new Vector3f(1,0,-1);
//public CameraNode camNode;
//public CurrencySurface surface;
    
    // Fields in Main
    public CurrencySurface analogHubRed;
    public CurrencySurface analogHubGreen;
    public CurrencySurface analogHubBlue;

    public CurrencySurface analogStickRed;
    public CurrencySurface analogStickGreen;
    public CurrencySurface analogStickBlue;

// Camera-relative positions near bottom of screen (X = right, Y = up, Z = forward in jME3)
    private final Vector3f hubRedLocalPos = new Vector3f(-0.45f, -0.42f, 1.8f);
    private final Vector3f hubGreenLocalPos = new Vector3f(0.00f, -0.42f, 1.8f);
    private final Vector3f hubBlueLocalPos = new Vector3f(0.45f, -0.42f, 1.8f);

    private final float hubSize = 0.28f;
    private final float stickSize = 0.11f;
    private final float cameraMoveSpeed = 4.0f;

    private CurrencySurface activeStick = null;
    
    // Offset in camera-local space: right +0.4, down -0.3, forward +1.5
    private final Vector3f localOffset = new Vector3f(0.4f, -0.3f, 1.5f);
 
    public CurrencySurface surface;
    
//    public CurrencySurface blueHub;
//    public CurrencySurface blueAnalog;
    
//    public GameShopDoc doc;
////    public GameShopDoc selector;
////    public GameShopDoc buttons;
//    
//    public GameShopDoc create;
//    public GameShopDoc mesh;
//    public GameShopDoc atmsMode;
//    public GameShopDoc animate;
//    public GameShopDoc save;
//    
//    public GameShopDoc createUI;
//    public GameShopDoc meshUI;
//    public GameShopDoc atmsUI;
//    public GameShopDoc animateUI;
//    public GameShopDoc saveUI;
    
    public CurrencyMesh superCube;
    
    
    
    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setResolution(700, 400);
        settings.setFullscreen(false); // false = windowed (default), true = fullscreen
        settings.setTitle("My Game");

        Main app = new Main();
        app.setSettings(settings);
        app.setShowSettings(false); // skip the startup settings dialog if desired
        app.start();
    }
    
    private final ActionListener clickActionListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (name.equals("ClickMesh") && !isPressed && activeStick != null) {
                activeStick.resetStick();
                activeStick = null;
            }
            else if (name.equals("ClickMesh") && isPressed) {
                pickMeshAtCursor(true);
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
        public void onAnalog(String name, float f, float f1) {
//        //    throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
//            if (name.equals("ClickMesh") && activeStick != null) {
//                activeStick.resetStick();
//                activeStick = null;
//            }
//            else if (name.equals("ClickMesh")) {
//                pickMeshAtCursor(false);
//            }
   if (name.equals("ClickMesh")) {
                if (activeStick != null) {
                    updateActiveStickFromCursor();
                } else {
                    pickMeshAtCursor(false);
                }
            }
        }
    };

    @Override
    public void simpleInitApp() {
        
        App app = new App(this);
        
        assetManager.registerLoader(BinaryLoader.class, "atms");
        
         
        
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
        
        // Bind left mouse click
        inputManager.addMapping("ClickMesh", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addListener(clickActionListener, "ClickMesh");
        
        inputManager.addListener(clickAnalogListener, "ClickMesh");
        
        
        //System.out.println("DeCasteljaus " + CurrencySurface.deCasteljaus(new Vector3f[]{new Vector3f(0,0,0), new Vector3f(1,0,0), new Vector3f(2,2,0), new Vector3f(3,1,0)}, 0.5f));
        
        ATMS atms = new ATMS(256,256);
        // Loads "assets/Data/level1.sav"
        ATMS loadAtms = (ATMS) assetManager.loadAsset("ATMS/Fonts/Default/L.font.atms");

        atms.data = loadAtms.data;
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
                
                superCube = new CurrencyMesh(CurrencyMesh.genSurfaces(corners), "SuperCube"){
                
                    @Override
                    public void onClick(Vector2f uv){
                    
                        super.onClick(uv);
                        System.out.println("Click");
                    }
                };
                superCube.bake();
 
//        Box b = new Box(1, 1, 1);
//        Geometry geom = new Geometry("Box", b);
//
//        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
//        mat.setColor("Color", ColorRGBA.White);
//        mat.setTexture("ColorMap", atms.getTexture());
//        geom.setMaterial(mat);
        
/*
        surface = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(1,1,0)), atms, "CurrencySurface");
 
//        surface.controlPoints[6] = surface.controlPoints[6].add(new Vector3f(0,0,1));
//        surface.controlPoints[7] = surface.controlPoints[7].add(new Vector3f(0,0,1));
//        surface.controlPoints[8] = surface.controlPoints[8].add(new Vector3f(0,0,1));
        
        surface.bake();
        */

        App.docs.put("doc", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Doc"));
 
//        surface.controlPoints[6] = surface.controlPoints[6].add(new Vector3f(0,0,1));
//        surface.controlPoints[7] = surface.controlPoints[7].add(new Vector3f(0,0,1));
//        surface.controlPoints[8] = surface.controlPoints[8].add(new Vector3f(0,0,1));
        //doc.words.add(new GameShopWord(word, cursorIndex, position));
      
        App.docs.get("doc").words.add(new GameShopWord("CREATE", App.docs.get("doc").cursorIndex, new Vector3f(-7f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.CREATE);
                //System.out.println("GameShop Rules");
            }
        });
        App.docs.get("doc").registerWord("CREATE");
        
        App.docs.get("doc").words.add(new GameShopWord("MESH", App.docs.get("doc").cursorIndex, new Vector3f(-4f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.MESH);
                //System.out.println("GameShop Rules");
            }
        });
        App.docs.get("doc").registerWord("MESH");
        
        App.docs.get("doc").words.add(new GameShopWord("ATMS", App.docs.get("doc").cursorIndex, new Vector3f(-1f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            //
                App.selectMode(Mode.ATMS);
                //System.out.println("ATMS Rules");
            }
        });
        App.docs.get("doc").registerWord("ATMS");
        
        App.docs.get("doc").words.add(new GameShopWord("ANIMATE", App.docs.get("doc").cursorIndex, new Vector3f(2f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.ANIMATE);
                //System.out.println("Animate Rules");
            }
        });
        App.docs.get("doc").registerWord("ANIMATE");
        
        App.docs.get("doc").words.add(new GameShopWord("SAVE", App.docs.get("doc").cursorIndex, new Vector3f(5f, 3.75f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                App.selectMode(Mode.SAVE);
               // System.out.println("Save");
            }
        });
        App.docs.get("doc").registerWord("SAVE");
//        doc.registerWord("WAS", new Vector3f(-3f, 3f, 0f));
//        doc.registerWord("HERE", new Vector3f(-2f, 2f, 0f));
//        doc.registerWord("COSIGNED", new Vector3f(-1f, 1f, 0f));
//        doc.registerWord("RUNE", new Vector3f(0f, 0, 0f));
//        doc.registerWord("AND", new Vector3f(1f, -1f, 0f));
//        doc.registerWord("LYNDENJAYEVANS", new Vector3f(2f, -2f, 0f));
       
        App.docs.get("doc").drawAllWords();
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("doc").bake();
        
        App.docs.put("create", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Create"));
 
        App.docs.get("create").words.add(new GameShopWord("NEWSUPERCUBE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Create New SuperCube");
                

//                CurrencySurface currencySurface = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "NewSurface");
//                
//                currencySurface.bake();
            }
        });
        
        App.docs.get("create").registerWord("NEWSUPERCUBE");
        
        //  
        
        App.docs.get("create").words.add(new GameShopWord("NEWPLANE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Create New Plane");
            }
        });
        App.docs.get("create").registerWord("NEWPLANE");
        
          
        //
        
        App.docs.get("create").words.add(new GameShopWord("NEWEYES", App.docs.get("create").cursorIndex, new Vector3f(-7f, 2.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Create New Eyes");
            }
        });
        App.docs.get("create").registerWord("NEWEYES");
        
           
        //
        
        
        App.docs.get("create").words.add(new GameShopWord("DUPLICATE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Duplicate");
            }
        });
        App.docs.get("create").registerWord("DUPLICATE");
        
        
        //
        
        
        App.docs.get("create").words.add(new GameShopWord("DELETE", App.docs.get("create").cursorIndex, new Vector3f(-7f, 1.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                System.out.println("Delete");
            }
        });
        App.docs.get("create").registerWord("DELETE");
     
        
         App.docs.get("create").drawAllWords();
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("create").bake();
        
          
        //
        
        
        App.docs.put("mesh", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Mesh"));
 
        App.docs.get("mesh").words.add(new GameShopWord("ROW", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("ROW");
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("COLUMN", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 2.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("COLUMN");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("ALL", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 2.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("ALL");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("CIRCLE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("CIRCLE");
        
        
        // 
        
        App.docs.get("mesh").words.add(new GameShopWord("SPHERE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, 1.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("SPHERE");
       
        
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
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("X");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("Y", App.docs.get("mesh").cursorIndex, new Vector3f(-6f, -0.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("Y");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("Z", App.docs.get("mesh").cursorIndex, new Vector3f(-5.5f, -0.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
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
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("X", App.docs.get("mesh").cursorIndex, new Vector3f(-6.5f, -1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("X");
        
        
        //
        
         App.docs.get("mesh").words.add(new GameShopWord("Y", App.docs.get("mesh").cursorIndex, new Vector3f(-6f, -1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("Y");
        
          App.docs.get("mesh").words.add(new GameShopWord("Z", App.docs.get("mesh").cursorIndex, new Vector3f(-5.5f, -1.5f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Mesh Things");
            }
        });
        App.docs.get("mesh").registerWord("Z");
        
          App.docs.get("mesh").words.add(new GameShopWord("SCALE", App.docs.get("mesh").cursorIndex, new Vector3f(-7f, -2.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.MESH);
                System.out.println("Scale");
            }
        });
        App.docs.get("mesh").registerWord("SCALE");
        
        //
        
         App.docs.get("mesh").drawAllWords();
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("mesh").bake();
        
          App.docs.put("atms", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "ATMS"));
 
        App.docs.get("atms").words.add(new GameShopWord("ATMSSTUFFHERE", App.docs.get("atms").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.ATMS);
                System.out.println("ATMS Stuff");
            }
        });
        App.docs.get("atms").registerWord("ATMSSTUFFHERE");
        
        
         App.docs.get("atms").drawAllWords();
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("atms").bake();
        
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
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("animate").bake();
        
          App.docs.put("save", new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Save"));
 
        App.docs.get("save").words.add(new GameShopWord("SAVESTUFFHERE", App.docs.get("save").cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
        
            @Override
            public void onClick(Vector2f uv){
            
                //App.selectMode(Mode.ATMS);
                System.out.println("Save Stuff");
            }
        });
        App.docs.get("save").registerWord("SAVESTUFFHERE");
        
        
         App.docs.get("save").drawAllWords();
      //  doc.moveCharOffsetToWordPosition();
//        for (GameShopChar c: doc.charPool){
//        System.out.println(c.character);
//        }
//        for (Vector4f v: doc.characterTexCoordMap.values()){
//        System.out.println(v);
//        }
 
        App.docs.get("save").bake();
        
        
//          create = new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Create");
// 
//        create.words.add(new GameShopWord("CREATESTUFFHERE", doc.cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Create Things");
//            }
//        });
//        create.registerWord("CREATESTUFFHERE");
//        
//        
//         create.drawAllWords();
//      //  doc.moveCharOffsetToWordPosition();
////        for (GameShopChar c: doc.charPool){
////        System.out.println(c.character);
////        }
////        for (Vector4f v: doc.characterTexCoordMap.values()){
////        System.out.println(v);
////        }
// 
//        create.bake();
//        
//          create = new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Create");
// 
//        create.words.add(new GameShopWord("CREATESTUFFHERE", doc.cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Create Things");
//            }
//        });
//        create.registerWord("CREATESTUFFHERE");
//        
//        
//         create.drawAllWords();
//      //  doc.moveCharOffsetToWordPosition();
////        for (GameShopChar c: doc.charPool){
////        System.out.println(c.character);
////        }
////        for (Vector4f v: doc.characterTexCoordMap.values()){
////        System.out.println(v);
////        }
// 
//        create.bake();
//        
//          create = new GameShopDoc(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(4,4,0)), atms, "Create");
// 
//        create.words.add(new GameShopWord("CREATESTUFFHERE", doc.cursorIndex, new Vector3f(-7f, 3.0f, 0f)){
//        
//            @Override
//            public void onClick(Vector2f uv){
//            
//                System.out.println("Create Things");
//            }
//        });
//        create.registerWord("CREATESTUFFHERE");
//        
//        
//         create.drawAllWords();
//      //  doc.moveCharOffsetToWordPosition();
////        for (GameShopChar c: doc.charPool){
////        System.out.println(c.character);
////        }
////        for (Vector4f v: doc.characterTexCoordMap.values()){
////        System.out.println(v);
////        }
// 
       //create.bake();
        
        App.selectors.put(Mode.CREATE, App.docs.get("create"));
        App.selectors.put(Mode.ATMS, App.docs.get("atms"));
        App.selectors.put(Mode.MESH, App.docs.get("mesh"));
        App.selectors.put(Mode.ANIMATE, App.docs.get("animate"));
        App.selectors.put(Mode.SAVE, App.docs.get("save"));
        
        App.selectMode(Mode.CREATE);
        
        //App.app.getRootNode().detachAllChildren();
        //App.selectors.put("Save", save);
        //doc.geom.scale(1.1f);
        //doc.geom.scale(10);
        
        
//        CurrencySurface surface1 = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(3, 0, 0), new Vector3f(4, 1, 0)), atms, "CurrencySurface1");

       // surface1.bake();
        //rootNode.attachChild(surface.geom);
        
       // App.fontGeom = doc.geom;
        
        //surface.geom.setLocalScale(100);
        
        //surface.geom.setLocalTranslation(100, 100, 0);
        
       // guiNode.attachChild(surface.geom);
        
        
//        ATMS atmsForward = new ATMS(256,256);
//        
//        atmsForward.clear((byte)0, (byte)255, (byte)0, (byte)255);
//        //atms.drawCircle(128, 128, 64, (byte)255, (byte)255, (byte)255, (byte)255);
//        atmsForward.update();
//        
//        ATMS atmsBackward = new ATMS(256,256);
//        atmsBackward.clear((byte)255, (byte)0, (byte)0, (byte)255);
//        //atms.drawCircle(128, 128, 64, (byte)255, (byte)255, (byte)255, (byte)255);
//        atmsBackward.update();
        
        
//        CurrencySurface forward = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(0,0,0), new Vector3f(1,1,0)), atmsForward, "Forward");
// 
//        forward.bake();
//        
//        CurrencySurface backward = new CurrencySurface(CurrencySurface.genSurfaceVectors(new Vector3f(0, 0, 0), new Vector3f(1, 1, 0)), atmsBackward, "Backward");
//
//        backward.bake();
        
//        rootNode.attachChild(forward.geom);
//        rootNode.attachChild(backward.geom);
//        
//        forward.geom.move(1, -1, 0);
//        backward.geom.move(-1,-1, 0);
        
        
//        GameShopDoc doc = new GameShopDoc("Document");
//        doc.bake();
//
//        CameraNode camNode = new CameraNode("CamNode", cam);
//        camNode.setControlDir(CameraControl.ControlDirection.SpatialToCamera);
//        rootNode.attachChild(camNode);
//        camNode.attachChild(doc.geom);
////        camNode.attachChild(surface.geom);
//        doc.geom.setLocalTranslation(0, 0, 0);
//        doc.geom.move(0, 0, 5);
//        doc.geom.rotate(0, FastMath.DEG_TO_RAD * 180, 0);
//        doc.geom.move(0, 0, 0);
//        //camNode.setLocalTranslation(0, 0, -10);
//       //camNode.lookAt(new Vector3f(0, 0, -10), Vector3f.UNIT_Y);
//        camNode.lookAt(new Vector3f(0,0,5), Vector3f.UNIT_Y);

        
        
//        camNode.attachChild(surface1.geom);
//        surface1.geom.setLocalTranslation(0, 0, 0);
//        surface1.geom.move(0, 0, 5);

    initAnalogSticks();
        // rootNode.attachChild(geom);
       //System.out.println(geom.getLocalTranslation());
       //System.out.println(surface.geom.getLocalTranslation());
    }
    
    private void pickMeshAtCursor(boolean click) {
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

        if (results.size() > 0) {
        CollisionResult closest = results.getClosestCollision();
        Geometry hitGeom = closest.getGeometry();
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
        
            superCube.onClick(new Vector2f(u,v));
            App.surfaceCollisions.get(hitGeom).onClick(new Vector2f(u, v));
        
        } else {
        
            App.surfaceCollisions.get(hitGeom).onDrag(new Vector2f(u, v));
      
            
        }
    }

        // 4. Inspect the closest hit
//        if (results.size() > 0) {
//            CollisionResult closest = results.getClosestCollision();
//            Geometry hitGeometry = closest.getGeometry();
//            Vector3f worldHitPoint = closest.getContactPoint();
//            Vector3f hitNormal = closest.getContactNormal();
//            float distance = closest.getDistance();
//            
//            System.out.println("UV Surface Collision: " + App.surfaceCollisions.get(hitGeometry).getSurfacePoint(worldHitPoint, closest.getTriangle(new Triangle())));
//
//            System.out.println("Hit mesh: " + hitGeometry.getName());
//            System.out.println("World hit point: " + worldHitPoint);
////            System.out.println("Surface normal: " + hitNormal);
////            System.out.println("Distance from ray origin: " + distance);
//        }
    }

    

    @Override
    public void simpleUpdate(float tpf) {
        
        updateAnalogSticksAndCamera(tpf);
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
    
    private void initAnalogSticks() {
        Vector3f[] hubQuad = CurrencySurface.genSurfaceVectors(
                new Vector3f(-hubSize * 0.5f, -hubSize * 0.5f, 0f),
                new Vector3f(hubSize * 0.5f, hubSize * 0.5f, 0f)
        );
        Vector3f[] stickQuad = CurrencySurface.genSurfaceVectors(
                new Vector3f(-stickSize * 0.5f, -stickSize * 0.5f, 0f),
                new Vector3f(stickSize * 0.5f, stickSize * 0.5f, 0f)
        );

        // 1. Three white hubs
        analogHubRed = new CurrencySurface(hubQuad, null, "analogHubRed");
        analogHubRed.setCircleATMS((byte) 255, (byte) 255, (byte) 255, (byte) 140, 110);
        analogHubRed.bake();

        analogHubGreen = new CurrencySurface(hubQuad, null, "analogHubGreen");
        analogHubGreen.setCircleATMS((byte) 255, (byte) 255, (byte) 255, (byte) 140, 110);
        analogHubGreen.bake();

        analogHubBlue = new CurrencySurface(hubQuad, null, "analogHubBlue");
        analogHubBlue.setCircleATMS((byte) 255, (byte) 255, (byte) 255, (byte) 140, 110);
        analogHubBlue.bake();

        // 2. Three colored sticks (Red, Green, Blue)
        analogStickRed = new CurrencySurface(stickQuad, null, "analogStickRed") {
            @Override
            public void onClick(Vector2f uv) {
                activeStick = this;
                updateStickOffset(uv, hubSize * 0.35f);
            }

            @Override
            public void onDrag(Vector2f uv) {
                if (activeStick == this) {
                    updateStickOffset(uv, hubSize * 0.35f);
                }
            }
        };
        analogStickRed.setCircleATMS((byte) 255, (byte) 30, (byte) 30, (byte) 255, 85);
        analogStickRed.bake();

        analogStickGreen = new CurrencySurface(stickQuad, null, "analogStickGreen") {
            @Override
            public void onClick(Vector2f uv) {
                activeStick = this;
                updateStickOffset(uv, hubSize * 0.35f);
            }

            @Override
            public void onDrag(Vector2f uv) {
                if (activeStick == this) {
                    updateStickOffset(uv, hubSize * 0.35f);
                }
            }
        };
        analogStickGreen.setCircleATMS((byte) 30, (byte) 255, (byte) 30, (byte) 255, 85);
        analogStickGreen.bake();

        analogStickBlue = new CurrencySurface(stickQuad, null, "analogStickBlue") {
            @Override
            public void onClick(Vector2f uv) {
                activeStick = this;
                updateStickOffset(uv, hubSize * 0.35f);
            }

            @Override
            public void onDrag(Vector2f uv) {
                if (activeStick == this) {
                    updateStickOffset(uv, hubSize * 0.35f);
                }
            }
        };
        analogStickBlue.setCircleATMS((byte) 30, (byte) 80, (byte) 255, (byte) 255, 85);
        analogStickBlue.bake();
    }
    
    private void updateAnalogSticksAndCamera(float tpf) {
        Vector3f camPos = cam.getLocation();
        Quaternion camRot = cam.getRotation();

        // Apply omnidirectional stick offsets to camera axes
        Vector3f delta = new Vector3f();

        // Red stick -> XZ axis
        delta.x += analogStickRed.analogInput.x;
        delta.z += analogStickRed.analogInput.y;

        // Green stick -> YZ axis
        delta.y += analogStickGreen.analogInput.y;
        delta.z += analogStickGreen.analogInput.x;

        // Blue stick -> XY axis
        delta.x += analogStickBlue.analogInput.x;
        delta.y += analogStickBlue.analogInput.y;

        if (delta.lengthSquared() > 0.0001f) {
            cam.setLocation(camPos.addLocal(delta.mult(cameraMoveSpeed * tpf)));
            camPos = cam.getLocation();
        }

        // Position hubs with camera
        Vector3f redHubWorld = camPos.add(camRot.mult(hubRedLocalPos));
        Vector3f greenHubWorld = camPos.add(camRot.mult(hubGreenLocalPos));
        Vector3f blueHubWorld = camPos.add(camRot.mult(hubBlueLocalPos));

        placeWithCamera(analogHubRed, redHubWorld, camRot, new Vector3f(0, 0, 0));
        placeWithCamera(analogHubGreen, greenHubWorld, camRot, new Vector3f(0, 0, 0));
        placeWithCamera(analogHubBlue, blueHubWorld, camRot, new Vector3f(0, 0, 0));

        // Position sticks slightly in front of their hubs (+0.02f along local Z) with stick displacement
        float maxOffset = hubSize * 0.35f;
        placeWithCamera(analogStickRed, redHubWorld, camRot,
                new Vector3f(analogStickRed.analogInput.x * maxOffset, analogStickRed.analogInput.y * maxOffset, 0.02f));
        placeWithCamera(analogStickGreen, greenHubWorld, camRot,
                new Vector3f(analogStickGreen.analogInput.x * maxOffset, analogStickGreen.analogInput.y * maxOffset, 0.02f));
        placeWithCamera(analogStickBlue, blueHubWorld, camRot,
                new Vector3f(analogStickBlue.analogInput.x * maxOffset, analogStickBlue.analogInput.y * maxOffset, 0.02f));
    }

    private void placeWithCamera(CurrencySurface surface, Vector3f hubWorldPos, Quaternion camRot, Vector3f localStickOffset) {
        if (surface == null || surface.geom == null) {
            return;
        }
        surface.geom.setLocalTranslation(hubWorldPos.add(camRot.mult(localStickOffset)));
        surface.geom.setLocalRotation(camRot);
    }
    
    private void updateActiveStickFromCursor() {
        if (activeStick == null || activeStick.geom == null) {
            return;
        }

        Vector2f cursor2d = inputManager.getCursorPosition();
        Vector3f rayOrigin = cam.getWorldCoordinates(cursor2d, 0f);
        Vector3f farPoint = cam.getWorldCoordinates(cursor2d, 1f);
        Vector3f rayDir = farPoint.subtract(rayOrigin).normalizeLocal();

        // Plane facing the camera passing through the active stick's center
        Vector3f stickCenter = activeStick.geom.getWorldTranslation();
        Vector3f planeNormal = cam.getDirection().negate().normalizeLocal();
        float denom = rayDir.dot(planeNormal);
        if (Math.abs(denom) < 1e-5f) {
            return;
        }

        float t = stickCenter.subtract(rayOrigin).dot(planeNormal) / denom;
        if (t < 0f) {
            return;
        }

        Vector3f worldHit = rayOrigin.add(rayDir.mult(t));
        // Convert hit point into local space of the stick quad (-stickSize/2 .. +stickSize/2 -> UV 0..1)
        Vector3f localHit = activeStick.geom.worldToLocal(worldHit, null);
        float u = (localHit.x / stickSize) + 0.5f;
        float v = (localHit.y / stickSize) + 0.5f;

        activeStick.onDrag(new Vector2f(u, v));
    }

}

