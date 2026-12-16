/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import java.util.HashMap;

/**
 *
 * @author lynden
 */
public class GameShopPlayer {
    
   // public CurrencySurface[] surfaces;
    public HashMap<String, CurrencyMesh> meshes;
    public String address;

    //7x7 CurrencyVectors;
   //public Vector3f[] controlPoints;

    public Vector3f[] vertices;

    public ATMS atms;
    //public String address;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;
    
    public GameShopPlayer(CurrencyMesh cMesh, String address){
    
        meshes = new HashMap<>();
        meshes.put("Start", cMesh);
        
        this.address = address;
        
        vertices = new Vector3f[cMesh.vertices.length];
        for (int i = 0; i < vertices.length; i++){
        
            vertices[i] = new Vector3f(cMesh.vertices[i]);
        }
        
        atms = new ATMS(cMesh.atms.width, cMesh.atms.height);
        atms.drawATMS(cMesh.atms, 0, 0);
        
        mesh = new Mesh();
        
        texCoords = new Vector2f[cMesh.texCoords.length];
        for (int i = 0; i < texCoords.length; i++) {

            texCoords[i] = new Vector2f(cMesh.texCoords[i]);
        }
        
        indexes = new int[indexes.length];
        for (int i = 0; i < indexes.length; i++) {

            indexes[i] = cMesh.indexes[i];
        }
        
    }
    
    public void bake(){
    
        
    }
}
