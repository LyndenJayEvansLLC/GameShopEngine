/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 *
 * @author lynden
 */

public class GameShopPlayer{

    public LinkedHashMap<String, CurrencyMesh> meshes;
 
    public Vector3f[] vertices;

    public ATMS atms;
    public String address;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;
    
    public GameShopPlayer(CurrencyMesh[] cMeshes, String address){
        
        this.address = address;
        
        meshes = new LinkedHashMap<>();
        int i = 0;
        for (CurrencyMesh c: cMeshes){
        
            meshes.put(c.address + "_" + i, c);
            i++;
        }
        
        this.atms = new ATMS(256,256); //256 squares
        
//        vertices = new Vector3f[cMeshes[0].vertices.length * cMeshes.length];
//         for (int i = 0; i < vertices.length; i++){
//         
//             vertices[i] 
//         }

        mesh = new Mesh();
        
        initGameShopPlayer();
    }
    
    public void initGameShopPlayer(){
    
        HashMap<String, Integer> cursor = new HashMap<>();
        cursor.put("ATMSx", 0);
        cursor.put("ATMSy", 0);
        
        cursor.put("TexSliceX", 1);
        cursor.put("TexSliceY", 1);
        
        cursor.put("Vertices", 0);
         
        ArrayList<Vector3f> tempVertices = new ArrayList<Vector3f>();
        ArrayList<Vector2f> tempTexCoords = new ArrayList<>();
        ArrayList<Integer> tempIndexes = new ArrayList<Integer>();

        for (CurrencyMesh c: meshes.sequencedValues()){
        
            c.bake(true, false);
            tempVertices.addAll(Arrays.asList(c.vertices));
            
            for (int i = 0; i < 6; i++) {

                ATMS tempATMS = new ATMS(16, 16);
                tempATMS.drawATMS(c.atms, -16 * i, 0);
                tempATMS.update();
                atms.drawATMS(tempATMS, cursor.get("ATMSx"), cursor.get("ATMSy"));
                atms.update();
                cursor.put("ATMSx", cursor.get("ATMSx") + 16);
                if (cursor.get("ATMSx") >= 256){
                
                    cursor.put("ATMSx", 0);
                    cursor.put("ATMSy", cursor.get("ATMSy") + 16);
                }
                //System.out.println(Arrays.toString(tempATMS.data));

                //ATMSy and ATMSx Reset Every x 256;
                //Put here next
            }
            
            for (Vector2f v : c.texCoords) {

                tempTexCoords.add(new Vector2f((cursor.get("TexSliceX") * (v.x * 6) / 16), (cursor.get("TexSliceY") * ((v.y) / 16))));
                cursor.put("TexSliceX", cursor.get("TexSliceX") + 1);
                
                if (cursor.get("TexSliceX") >= 16){
                
                    cursor.put("TexSliceX", 0);
                    cursor.put("TexSliceY", cursor.get("TexSliceY") + 1);
                }
                
                //increase texsliceX by 1 until 16.  reset to texslicex = 0 and  add texslicey by 1
                //Do Later,  Making 256 squares on a 256x256 ATMS Texture
            }
            
            for (int i : c.indexes) {

                tempIndexes.add(i + cursor.get("Vertices"));
            }

            cursor.put("Vertices", cursor.get("Vertices") + c.vertices.length);

        }
       // System.out.println( Arrays.asList(tempVertices.toArray(new Vector3f[0])));
       vertices = new Vector3f[tempVertices.size()];
       vertices = tempVertices.toArray(new Vector3f[0]);
       texCoords = new Vector2f[tempTexCoords.size()];
       texCoords = tempTexCoords.toArray(new Vector2f[0]);
      // System.out.println(Arrays.asList(vertices));
        
        indexes = new int[tempIndexes.size()];
        for (int i = 0; i < indexes.length; i++){
        
            indexes[i] = tempIndexes.get(i);
        }

      // System.out.println(Arrays.toString(indexes));
       
    }
    
    public void addCurrencyMesh(CurrencyMesh cm){
    
        meshes.put(cm.address + "_" + meshes.size(), cm);
        initGameShopPlayer();
    }
    
    public void bake(){
       
        for (CurrencyMesh cm: meshes.sequencedValues()){
        
            cm.bake(true, true);
        }
        System.out.println(Arrays.toString(texCoords));
        
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(texCoords));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indexes));
        mesh.setBuffer(VertexBuffer.Type.TexCoord2, 2, BufferUtils.createFloatBuffer(texCoords));

        mesh.updateBound();

        geom = new Geometry("Mesh", mesh);

        //Material mat = new Material(App.app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        Material mat = new Material(App.app.getAssetManager(), "/MatDefs/Flex.j3md");

        // mat.setColor("Color", ColorRGBA.White);
        mat.setTexture("ColorMap", this.atms.getTexture());

        // 1. Render both front and back faces (disables back-face culling)
        mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);

// 2. Enable alpha transparency blending
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);

        geom.setMaterial(mat);

// 3. Put semi-transparent objects in the Transparent bucket so depth sorting works properly
        geom.setQueueBucket(RenderQueue.Bucket.Transparent);
        //geom.setMaterial(mat);

       // if (!isPlayer) {
            App.app.getRootNode().attachChild(geom);
            App.playerCollisions.put(geom, this);
        //}
        atms.update();
        
    }
}