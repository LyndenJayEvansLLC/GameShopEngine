/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import java.util.HashMap;
import java.util.HashSet;

/**
 *
 * @author lynden
 */
public class App {
    
    public static SimpleApplication app;
    public static HashMap<Geometry, MarkerGeometry> markerCollisions;
    public static HashMap<Geometry, CurrencySurface> surfaceCollisions;
    public static HashMap<Geometry, CurrencyMesh> meshCollisions;
    public static HashMap<Geometry, GameShopPlayer> playerCollisions;
    public static Geometry fontGeom;
    public static HashMap<String, GameShopDoc> docs;
    public static HashMap<Mode, GameShopDoc> selectors;
    public static HashMap<Mode, GameShopDoc> buttons;
    public static Node crossHairNode;
    public static Node pivotNode;
    public static CurrencyMesh selectedMesh;
    public static CurrencySurface selectedSurface;
    public static GameShopPlayer player;
    public static Mode mode;
    public static float analogTPF;
    
    public static HashSet<String> clickNames;
    public static MoveMode moveMode;
    public static boolean scaleMode = false;
    
    public static HashSet<MarkerGeometry> selectedMarkerGeometries;
    //public static HashMap<Geometry, GameShopDoc> docs;
    
    //public static FontMaker fontMaker;
    public static MarkerGeometry currentMarkerGeometry;
    
    public static Node atmsPivotNode;
    public static ATMSBrush atmsBrush;
    
    public App(SimpleApplication app){
        
        App.app = app;
        App.surfaceCollisions = new HashMap<>();
        App.fontGeom = new Geometry();
        App.selectors = new HashMap<>();
        App.buttons = new HashMap<>();
        App.docs = new HashMap<>();
        App.crossHairNode = new Node("CrossHairNode");
        //App.crossHairNode.move(0, 0, -10);
        App.pivotNode = new Node("PivotNode");
        App.pivotNode.move(0, 0, 10);
        
        App.meshCollisions = new HashMap<>();
        App.playerCollisions = new HashMap<>();
        App.markerCollisions = new HashMap<>();
        
        App.clickNames = new HashSet<>();
        App.selectedMarkerGeometries = new HashSet<>();
        
        App.atmsPivotNode = new Node("ATMSPivotNode");
        App.atmsBrush = new ATMSBrush();
//        App.selectMode(Mode.CREATE);
       // App.docs = new HashMap<>();
      //  App.fontMaker = new FontMaker();
    }
    
    public static void selectMode(Mode mode){
        App.mode = mode;
        for (GameShopDoc s : selectors.values()) {
            App.crossHairNode.detachChild(s.geom);
        }
        for (GameShopDoc b : buttons.values()) {
            App.crossHairNode.detachChild(b.geom);
        }
        App.crossHairNode.attachChild(selectors.get(mode).geom);

// MarkerGeometries: hidden in ATMS mode, visible in CREATE and MESH modes for selectedMesh
        if (App.player != null) {
            for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                c.hideMarkerGeometries();
            }
        }
        if ((mode == Mode.CREATE || mode == Mode.MESH) && App.selectedMesh != null) {
            App.selectedMesh.showMarkerGeometries();
        }

// PivotNode ATMS panels: only attached in ATMS mode
        if (mode == Mode.ATMS) {
            if (App.atmsPivotNode.getParent() != App.pivotNode) {
                App.pivotNode.attachChild(App.atmsPivotNode);
            }
        } else {
            App.pivotNode.detachChild(App.atmsPivotNode);
        }
//        App.mode = mode;
//        for (GameShopDoc s: selectors.values()){
//            
//           // System.out.println(s.geom.getParent().getName());
//        
//            App.crossHairNode.detachChild(s.geom);
//        }
//        
//         for (GameShopDoc b: buttons.values()){
//        
//            App.crossHairNode.detachChild(b.geom);
//        }
//    
//         App.crossHairNode.attachChild(selectors.get(mode).geom);
////         App.app.getRootNode().attachChild(buttons.get(mode).geom);
//              
////        if(null != mode)switch (mode) {
////            
////            case CREATE -> {
////                
////               // App.app.getRootNode().attachChild(buttons.get(mode).geom);
////               System.out.println("CREATE");
////            }
////            case MESH -> {
////                System.out.println("MESH");
////            }
////            case ATMS -> {
////            }
////            case ANIMATE -> {
////            }
////            case SAVE -> {
////            }
////            default -> {
////            }
////        }  
        
    }
    
    public static void selectMesh(CurrencyMesh mesh){
    
        for (CurrencyMesh c: App.player.meshes.sequencedValues()){
        
            c.hideMarkerGeometries();
        }
        
        App.selectedMesh = mesh;
        App.selectedMesh.showMarkerGeometries();
        
        
    }
    
    public static void selectSurface(CurrencySurface surface){
    
//        for (CurrencySurface s : App.player.meshes.sequencedValues()) {
//
//            c.hideMarkerGeometries();
//        }

        App.selectedSurface = surface;
      //  App.selectedMesh.showMarkerGeometries();

    }
    
    public static boolean range(float input, float a, float b){
    
        if (input >= a || input <= b){
        
            return true;
        }
        
        return false;
    }
    
}
