/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gameshopengine._9_.com.mygame;

import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.VertexBuffer.Type;
import com.jme3.scene.mesh.IndexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.util.BufferUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

/**
 *
 * @author lynden
 */
public class MarkerGeometry {
    
    public LinkedHashMap<CurrencySurface, Integer> controlPointList;
    
    public Geometry markerGeom;
    
    public CurrencyMesh cMesh;
    
    public boolean isSelected = false;
    
    public Material mat;
    
    public MarkerGeometry(CurrencyMesh cMesh, CurrencySurface initialReference, int controlPointNumber){
    
        this.cMesh = cMesh;
        controlPointList = new LinkedHashMap<>();
        
        controlPointList.put(initialReference, controlPointNumber);
        
        Box b = new Box(0.1f, 0.1f, 0.1f);
        
        
        Mesh mesh = new Mesh();
        
//        mesh.setBuffer(VertexBuffer.Type.Position, 3, (b.getBuffer(Type.Position)));
//        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(texCoords));
//        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indexes));
//        mesh.setBuffer(VertexBuffer.Type.TexCoord2, 2, BufferUtils.createFloatBuffer(texCoords));
//
//        mesh.updateBound();
        
        FloatBuffer posBuf = b.getFloatBuffer(Type.Position);
        FloatBuffer texBuf = b.getFloatBuffer(Type.TexCoord);
        IndexBuffer idxBuf = b.getIndexBuffer();
        //FloatBuffer texBuf = b.getFloatBuffer(Type.TexCoord);

// Copy indices into an IntBuffer (or use ShortBuffer / int[] with setBuffer)
       // IntBuffer intIdx = IntBuffer.allocate(idxBuf.size());
       IntBuffer intIdx = BufferUtils.createIntBuffer(idxBuf.size()); 
       for (int i = 0; i < idxBuf.size(); i++) {
            intIdx.put(idxBuf.get(i));
        }
        intIdx.flip();

        mesh.setBuffer(Type.Position, 3, posBuf);
        mesh.setBuffer(Type.TexCoord, 2, texBuf);
        mesh.setBuffer(Type.Index, 3, intIdx);
        mesh.setBuffer(Type.TexCoord2, 2, texBuf);
        mesh.updateBound();
        
        mat = new Material(App.app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        //Material mat = new Material(App.app.getAssetManager(), "/MatDefs/UI.j3md");

        mat.setColor("Color", ColorRGBA.White);
        //mat.setTexture("ColorMap", this.atms.getTexture());

        // 1. Render both front and back faces (disables back-face culling)
        mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);

// 2. Enable alpha transparency blending
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);

        markerGeom = new Geometry("MarkerGeom", mesh);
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
    
    public void onClick(Vector2f uv){
    
        System.out.println("A Click");
        
        if (App.mode == Mode.MESH){
        
            toggleSelect();
        }
        
    }
    
    public void onDrag(Vector2f uv){
    
        System.out.println("A Drag");
        if (App.mode == Mode.MESH) {
           if (!App.clickNames.contains("ClickMesh")){
               
              
            toggleSelect();
            }
        }
    }
    
    public void select(){
        
       
    
        mat.setColor("Color", ColorRGBA.Black);
        isSelected = true;
        App.selectedMarkerGeometries.add(this);
        
        App.currentMarkerGeometry = this;
    }
    
    public void deselect(){
    
        mat.setColor("Color", ColorRGBA.White);
        isSelected = false;
        App.selectedMarkerGeometries.remove(this);
        for (MarkerGeometry mg: App.selectedMarkerGeometries){
        
            App.currentMarkerGeometry = mg;
        } 
        
    }
    
    public void toggleSelect(){
    
        if (!isSelected){
        //if (!App.clickNames.contains(markerGeom.getName())){
         
            select();
        //}
        } else {
        
            deselect();
        }
        
       
    }
    
//    public void move(float x, float y, float z){
//    
//        for (CurrencySurface s: controlPointList.sequencedKeySet()){
//            
//             
//            s.controlPoints[controlPointList.get(s)] = new Vector3f(s.controlPoints[controlPointList.get(s)]).add(new Vector3f(x,y,z));
//            s.bake(false);
//        }
//        markerGeom.move(x, y, z);
//    }
    
    public void move(float x, float y, float z) {
        HashSet<CurrencyMesh> affectedMeshes = new HashSet<>();

        for (CurrencySurface s : controlPointList.sequencedKeySet()) {
            int cpIndex = controlPointList.get(s);
            s.controlPoints[cpIndex] = s.controlPoints[cpIndex].add(x, y, z);
            s.bake(false);
        }

        if (cMesh != null) {
            affectedMeshes.add(cMesh);
        }
        for (CurrencySurface s : controlPointList.sequencedKeySet()) {
            if (App.player != null) {
                for (CurrencyMesh cm : App.player.meshes.sequencedValues()) {
                    if (cm.surfaces != null && Arrays.asList(cm.surfaces).contains(s)) {
                        affectedMeshes.add(cm);
                    }
                }
            }
        }

        for (CurrencyMesh cm : affectedMeshes) {
            boolean isPlayerMesh = App.player != null && App.player.meshes.containsValue(cm);
            cm.bake(true,true);
        }

        if (App.player != null) {
            App.player.bake();
        }

        markerGeom.move(x, y, z);
    }
     
}
