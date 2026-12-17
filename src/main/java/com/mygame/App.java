/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.math.Vector2f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import java.util.HashMap;

/**
 *
 * @author lynden
 */
public class App {
    
    public static SimpleApplication app;
    public static HashMap<Geometry, CurrencySurface> surfaceCollisions;
    public static HashMap<Geometry, CurrencyMesh> meshCollisions;
    public static HashMap<Geometry, GameShopPlayer> playerCollisions;
    public static Geometry fontGeom;
    public static HashMap<String, GameShopDoc> docs;
    public static HashMap<Mode, GameShopDoc> selectors;
    public static HashMap<Mode, GameShopDoc> buttons;
    public static Node crossHairNode;
    public static Node pivotNode;
    
    
    
    //public static HashMap<Geometry, GameShopDoc> docs;
    
    //public static FontMaker fontMaker;
    
    public App(SimpleApplication app){
        
        App.app = app;
        App.surfaceCollisions = new HashMap<>();
        App.fontGeom = new Geometry();
        App.selectors = new HashMap<>();
        App.buttons = new HashMap<>();
        App.docs = new HashMap<>();
        App.crossHairNode = new Node("CrossHairNode");
        App.pivotNode = new Node("PivotNode");
        App.pivotNode.move(0, 0, 10);
        
        App.meshCollisions = new HashMap<>();
        App.playerCollisions = new HashMap<>();
        //App.
//        App.selectMode(Mode.CREATE);
       // App.docs = new HashMap<>();
      //  App.fontMaker = new FontMaker();
    }
    
    public static void selectMode(Mode mode){
        
        for (GameShopDoc s: selectors.values()){
            
           // System.out.println(s.geom.getParent().getName());
        
            App.crossHairNode.detachChild(s.geom);
        }
        
         for (GameShopDoc b: buttons.values()){
        
            App.crossHairNode.detachChild(b.geom);
        }
    
         App.crossHairNode.attachChild(selectors.get(mode).geom);
//         App.app.getRootNode().attachChild(buttons.get(mode).geom);
              
//        if(null != mode)switch (mode) {
//            
//            case CREATE -> {
//                
//               // App.app.getRootNode().attachChild(buttons.get(mode).geom);
//               System.out.println("CREATE");
//            }
//            case MESH -> {
//                System.out.println("MESH");
//            }
//            case ATMS -> {
//            }
//            case ANIMATE -> {
//            }
//            case SAVE -> {
//            }
//            default -> {
//            }
//        }  
        
    }
    // In App.java fields:
    public static DragLock activeDragLock;

    public static class DragLock {

        public final GameShopPlayer player;
        public final CurrencyMesh cMesh;
        public final String meshKey;
        public final int faceIndex;
        public Vector2f lastLocalUv;

        public DragLock(GameShopPlayer player, CurrencyMesh cMesh, String meshKey, int faceIndex, Vector2f lastLocalUv) {
            this.player = player;
            this.cMesh = cMesh;
            this.meshKey = meshKey;
            this.faceIndex = faceIndex;
            this.lastLocalUv = lastLocalUv;
        }
    }
}
