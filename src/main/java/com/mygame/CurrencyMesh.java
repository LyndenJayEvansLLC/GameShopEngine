/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import java.util.Arrays;
import java.util.HashMap;

/**
 *
 * @author lynden
 */
public class CurrencyMesh {
    
    public static final int FRONT = 0;
    public static final int BACK = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 3;
    public static final int TOP = 4;
    public static final int BOTTOM = 5;
    
      
    public static final int BOTTOMRIGHTBACK = 0;
                
    public static final int BOTTOMLEFTBACK = 1;

    public static final int BOTTOMRIGHTFRONT = 2;

    public static final int BOTTOMLEFTFRONT = 3;
  
    public static final int TOPRIGHTBACK = 4;
                
    public static final int TOPLEFTBACK = 5;

    public static final int TOPRIGHTFRONT = 6;

    public static final int TOPLEFTFRONT = 7;
    
    public CurrencySurface[] surfaces;
    public String address;
    
      //7x7 CurrencyVectors;
    public Vector3f[] controlPoints;
   
    public Vector3f[] vertices;
    
    public ATMS atms;
    //public String address;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;
    
    public CurrencyMesh(CurrencySurface[] surfaces, String address){
        
        this.surfaces = surfaces;
        this.address = address;
        
        this.atms = new ATMS(256, 256 * 6);
        this.controlPoints = new Vector3f[surfaces[0].controlPoints.length * 6];
        this.vertices = new Vector3f[surfaces[0].vertices.length * 6];
        this.texCoords = new Vector2f[surfaces[0].texCoords.length * 6];
        this.indexes = new int [surfaces[0].indexes.length * 6];
        this.mesh = new Mesh();
       // this.vertices = new Vector3f[6 * 6 * 6 * 4];
       // this.texCoords =
         
         
    }
    
    
    //bottom right back to bottom left front to top right back to top left front
    
    public static CurrencySurface[] genSurfaces(Vector3f[] corners){
    
        CurrencySurface[] s = new CurrencySurface[6];
              
        s[FRONT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTFRONT], corners[TOPRIGHTFRONT]), null, "Front"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Front SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Front SuperCube");
                   
            }
        
        };
        s[BACK] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPRIGHTBACK]), null, "Back"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Back SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Back SuperCube");
            }
            
            

        };
        s[LEFT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPLEFTFRONT]), null, "Left");
        s[RIGHT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMRIGHTFRONT], corners[TOPRIGHTBACK]), null, "Right");
        s[TOP] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[TOPLEFTFRONT], corners[TOPRIGHTBACK]), null, "Top");
        s[BOTTOM] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[BOTTOMRIGHTFRONT]), null, "Bottom");
                                                                
        
        return s;
    }
    
    
    public void onClick(Vector2f uv){
    
        System.out.println("SuperCube Clicked");
//        for (CurrencySurface c: surfaces){
//        
//            c.onClick(uv);
//        }
    }
    
    public void bake(boolean publish){
    
        if (publish){
            HashMap<String, Integer> cursor = new HashMap<>();
            cursor.put("ControlPoints", 0);
            for (CurrencySurface s : surfaces) {

                for (int i = 0; i < s.controlPoints.length; i++){
                
                    controlPoints[cursor.get("ControlPoints") + i] = new Vector3f(s.controlPoints[i]);
                }
                cursor.put("ControlPoints", cursor.get("ControlPoints") + s.controlPoints.length);
                
                

                //s.bake(true);
            }
            
            System.out.println(Arrays.toString(controlPoints));
            System.out.println(controlPoints.length);
        } else {
        for (CurrencySurface s: surfaces){
        
            s.bake(true);
            this.surfaces[FRONT].geom.setName("Front Geom");

        }
        }
    }
        
    
    
}
