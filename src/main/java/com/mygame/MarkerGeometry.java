/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 *
 * @author lynden
 */
public class MarkerGeometry {
    
    public LinkedHashMap<CurrencySurface, Integer> controlPointList;
    
    public Geometry markerGeom;
    
    public CurrencyMesh cMesh;
    
    public MarkerGeometry(CurrencyMesh cMesh, CurrencySurface initialReference, int controlPointNumber){
    
        this.cMesh = cMesh;
        controlPointList = new LinkedHashMap<>();
        
        controlPointList.put(initialReference, controlPointNumber);
        
        Box b = new Box(0.1f, 0.1f, 0.1f);
        
        markerGeom = new Geometry("MarkerGeom", b);
        
        Material mat = new Material(App.app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        //Material mat = new Material(App.app.getAssetManager(), "/MatDefs/UI.j3md");

        mat.setColor("Color", ColorRGBA.White);
        //mat.setTexture("ColorMap", this.atms.getTexture());

        // 1. Render both front and back faces (disables back-face culling)
        mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);

// 2. Enable alpha transparency blending
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);

        markerGeom.setMaterial(mat);

// 3. Put semi-transparent objects in the Transparent bucket so depth sorting works properly
        markerGeom.setQueueBucket(RenderQueue.Bucket.Transparent);
        //geom.setMaterial(mat);

       // if (publish) {
            App.app.getRootNode().attachChild(markerGeom);
            for (CurrencySurface s: controlPointList.sequencedKeySet()){
            
                markerGeom.setLocalTranslation(s.controlPoints[controlPointList.get(s)]);
                
            }
         //   if (!address.equals("Red Analog Stick") && !address.equals("Green Analog Stick") && !address.equals("Blue Analog Stick")) {
                App.markerCollisions.put(markerGeom, this);
        //    }
      //  }
        //System.out.println("Done");
//        atms.update();
    }
    
    
}
