/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 *
 * @author lynden
 */

public class GameShopPlayer{

    public HashMap<String, CurrencyMesh> meshes;
 
    public Vector3f[] vertices;

    public ATMS atms;
    public String address;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;
    
    public GameShopPlayer(CurrencyMesh[] cMeshes, String address){
        
        this.address = address;
        
        meshes = new HashMap<>();
        int i = 0;
        for (CurrencyMesh c: cMeshes){
        
            meshes.put(c.address + "_" + i, c);
            i++;
        }
        
//        vertices = new Vector3f[cMeshes[0].vertices.length * cMeshes.length];
//         for (int i = 0; i < vertices.length; i++){
//         
//             vertices[i] 
//         }
        initGameShopPlayer();
    }
    
    public void initGameShopPlayer(){
    
        ArrayList<Vector3f> tempVertices = new ArrayList<Vector3f>();
        for (CurrencyMesh c: meshes.values()){
        
            tempVertices.addAll(Arrays.asList(c.vertices));
        }
       // System.out.println( Arrays.asList(tempVertices.toArray(new Vector3f[0])));
       vertices = new Vector3f[tempVertices.size()];
       vertices = tempVertices.toArray(new Vector3f[0]);
      // System.out.println(Arrays.asList(vertices));

       
    }
}