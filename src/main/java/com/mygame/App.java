/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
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
    
    public static Platform platform;
    
    public static Vector2f atmsSizeCurrencySurface;
    
    public static Vector2f atmsSizeGameShopPlayer;
    
    public static SaveLoadManager saveLoadManager;
    
    public static CurrencySurface brushPreviewPanel;
    public App(SimpleApplication app){
        
        App.app = app;
        
        App.platform = Platform.STEAM;

        if (App.platform == Platform.GOOGLEPLAY) {

            App.atmsSizeCurrencySurface = new Vector2f(16, 16);
            App.atmsSizeGameShopPlayer = new Vector2f(256, 256);
        } else if (App.platform == Platform.STEAM) {

            App.atmsSizeCurrencySurface = new Vector2f(256, 256);
            App.atmsSizeGameShopPlayer = new Vector2f(4096, 4096);

        }
        
        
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
     
//        App.atmsBrush = new ATMSBrush();
//        

        App.saveLoadManager = new SaveLoadManager();
      
//        App.selectMode(Mode.CREATE);
       // App.docs = new HashMap<>();
      //  App.fontMaker = new FontMaker();
    }
    
    public static void selectMode(Mode mode){
        App.mode = mode;
        
        if (mode == Mode.ATMS && App.selectedMarkerGeometries != null) {
            App.selectedMarkerGeometries.removeIf(mg -> mg == null || mg.cMesh != App.selectedMesh);
        }
        for (GameShopDoc s : selectors.values()) {
            App.crossHairNode.detachChild(s.geom);
            if (s.highlightGeom != null) {
                App.crossHairNode.detachChild(s.highlightGeom);
            }
        }

        GameShopDoc activeDoc = selectors.get(mode);
        App.crossHairNode.attachChild(activeDoc.geom);
        if (activeDoc.highlightGeom != null) {
            App.crossHairNode.attachChild(activeDoc.highlightGeom);
        }
//        for (GameShopDoc s : selectors.values()) {
//            App.crossHairNode.detachChild(s.geom);
//        }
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

//// PivotNode ATMS panels: only attached in ATMS mode
//        if (mode == Mode.ATMS) {
//            if (App.atmsPivotNode.getParent() != App.pivotNode) {
//                App.pivotNode.attachChild(App.atmsPivotNode);
//            }
//        } else {
//            App.pivotNode.detachChild(App.atmsPivotNode);
//        }
        
//        if (mode == Mode.ATMS) {
//            if (App.atmsPivotNode.getParent() != App.pivotNode) {
//                App.pivotNode.attachChild(App.atmsPivotNode);
//            }
//            CurrencyMesh active = (App.selectedMesh != null) ? App.selectedMesh : App.player.meshes.sequencedValues().iterator().next();
//            App.syncATMSSidePanels(active);
//        } else {
//            App.pivotNode.detachChild(App.atmsPivotNode);
//        }
if (mode == Mode.ATMS) {
            if (App.atmsPivotNode.getParent() != App.pivotNode) {
                App.pivotNode.attachChild(App.atmsPivotNode);
            }
            CurrencyMesh active = (App.selectedMesh != null) ? App.selectedMesh : App.player.meshes.sequencedValues().iterator().next();
            App.syncATMSSidePanels(active);
            Main.refreshATMSValueLabels();
        }        

        if (mode == Mode.LOAD) {
    App.saveLoadManager.resetToRoot();
    Main.refreshLoadDoc();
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
    public static void selectMesh(CurrencyMesh mesh) {
        if (App.player != null && App.player.meshes != null) {
            for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                c.hideMarkerGeometries();
                if (c != mesh) {
                    c.deselectMarkerGeometries();
                }
            }
        }

        // Extra safety: drop any lingering marker in selectedMarkerGeometries
        // whose cMesh is no longer the selected mesh (handles hidden/orphaned markers)
        if (App.selectedMarkerGeometries != null) {
            App.selectedMarkerGeometries.removeIf(mg -> mg == null || mg.cMesh != mesh);
        }
        if (App.currentMarkerGeometry != null && App.currentMarkerGeometry.cMesh != mesh) {
            App.currentMarkerGeometry = null;
        }

        App.selectedMesh = mesh;
        if (App.selectedMesh != null) {
            if (App.mode == Mode.CREATE || App.mode == Mode.MESH) {
                App.selectedMesh.showMarkerGeometries();
            }
            App.syncATMSSidePanels(App.selectedMesh);
        }
    }
//    public static void selectMesh(CurrencyMesh mesh){
//    
//        for (CurrencyMesh c: App.player.meshes.sequencedValues()){
//        
//            c.hideMarkerGeometries();
//        }
//        
//        App.selectedMesh = mesh;
//        App.selectedMesh.showMarkerGeometries();
//        App.syncATMSSidePanels(App.selectedMesh);
//        
//        
//    }
    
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
    
    public static CurrencySurface[] atmsSidePanels = new CurrencySurface[6];

    public static void syncATMSSidePanels(CurrencyMesh targetMesh) {
        if (targetMesh == null || targetMesh.surfaces == null || atmsSidePanels == null) {
            return;
        }

        int tileSize = (int)App.atmsSizeCurrencySurface.x; // matches CurrencyMesh.atms slice width (16 * 6)
        for (int side = 0; side < 6; side++) {
            CurrencySurface panel = atmsSidePanels[side];
            CurrencySurface meshSurface = targetMesh.surfaces[side];
            if (panel == null || panel.atms == null || meshSurface == null) {
                continue;
            }

            panel.atms.clear((byte) 0, (byte) 0, (byte) 0, (byte) 0);

            // Prefer the baked atlas slice if available; fall back to the surface's ATMS
            if (targetMesh.atms != null && targetMesh.atms.width >= (side + 1) * tileSize) {
                panel.atms.snapshotATMS(
                        targetMesh.atms,
                        side * tileSize, 0,
                        tileSize, targetMesh.atms.height,
                        0, 0,
                        panel.atms.width, panel.atms.height);
            } else if (meshSurface.atms != null) {
                panel.atms.drawATMS(meshSurface.atms, 0, 0, panel.atms.width, panel.atms.height);
            }

            panel.atms.update();

            // Re-bind in case the material lost or cached an earlier Texture2D reference
            if (panel.geom != null && panel.geom.getMaterial() != null) {
                panel.geom.getMaterial().setTexture("ColorMap", panel.atms.getTexture());
            }
        }
    }
    
    public static void deselectAllMarkerGeometries() {
        if (App.player != null && App.player.meshes != null) {
            for (CurrencyMesh c : App.player.meshes.sequencedValues()) {
                c.deselectMarkerGeometries();
            }
        }
        if (App.selectedMarkerGeometries != null) {
            App.selectedMarkerGeometries.clear();
        }
        App.currentMarkerGeometry = null;
    }
    
//    public static CurrencySurface atmsBrushPreviewSurface;
//
//    public static void syncATMSBrushPreview() {
//        if (App.atmsBrush == null) {
//            return;
//        }
//        App.atmsBrush.rebuildBrushPreview();
////        if (atmsBrushPreviewSurface != null
////                && atmsBrushPreviewSurface.geom != null
////                && atmsBrushPreviewSurface.geom.getMaterial() != null) {
////            atmsBrushPreviewSurface.geom.getMaterial()
////                    .setTexture("ColorMap", App.atmsBrush.brushPreview.getTexture());
////        }
////    }
//}
}