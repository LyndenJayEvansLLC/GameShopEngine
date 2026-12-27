/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gameshopengine._9_.com.mygame;

import com.jme3.export.InputCapsule;
import com.jme3.export.JmeExporter;
import com.jme3.export.JmeImporter;
import com.jme3.export.OutputCapsule;
import com.jme3.export.Savable;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 *
 * @author lynden
 */

public class GameShopPlayer implements Savable{

    public LinkedHashMap<String, CurrencyMesh> meshes;
 
    public Vector3f[] vertices;

    public ATMS atms;
    public String address;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;
    
//    public GameShopPlayer(){
//    
//    }
    
    public GameShopPlayer(CurrencyMesh[] cMeshes, String address){
        
        this.address = address;
        
        meshes = new LinkedHashMap<>();
        int i = 0;
        for (CurrencyMesh c: cMeshes){
        
            meshes.put(c.address + "_" + i, c);
            i++;
        }
        
        this.atms = new ATMS(App.atmsSizeGameShopPlayer); //256 squares
        
//        vertices = new Vector3f[cMeshes[0].vertices.length * cMeshes.length];
//         for (int i = 0; i < vertices.length; i++){
//         
//             vertices[i] 
//         }

        
        initGameShopPlayer();
    }
    
    public GameShopPlayer() {
        // Required for jME3 BinaryImporter
        this.meshes = new LinkedHashMap<>();
    }

    @Override
    public void write(JmeExporter je) throws IOException {
        OutputCapsule out = je.getCapsule(this);
        out.write(address, "address", "");
        out.write(atms, "atms", null);
        out.write(new ArrayList<>(meshes.values()).toArray(new CurrencyMesh[0]), "meshes", null);
    }

    @Override
    public void read(JmeImporter ji) throws IOException {
        InputCapsule in = ji.getCapsule(this);
        this.address = in.readString("address", "");
        this.atms = (ATMS) in.readSavable("atms", null);
        if (this.atms != null) {
            this.atms.rebuildTexture();
        }
        this.meshes = new LinkedHashMap<>();
        Savable[] loadedMeshes = in.readSavableArray("meshes", null);
        if (loadedMeshes != null) {
            for (int i = 0; i < loadedMeshes.length; i++) {
                CurrencyMesh cm = (CurrencyMesh) loadedMeshes[i];
                this.meshes.put(cm.address + "_" + i, cm);
            }
        }
    }
//    public void initGameShopPlayer(){
//    
//        HashMap<String, Integer> cursor = new HashMap<>();
//        cursor.put("ATMSx", 0);
//        cursor.put("ATMSy", 0);
//        
//        cursor.put("TexSliceX", 0);
//        cursor.put("TexSliceY", 0);
//        
//        cursor.put("Vertices", 0);
//        
//        cursor.put("TexSliceXMax",12);
//        
//        cursor.put("TexSliceXCount", 1);
//        
//        HashMap<String, Float> cursorFloat = new HashMap<>();
//        cursorFloat.put("TexCoordX", 0f);
//         
//        ArrayList<Vector3f> tempVertices = new ArrayList<Vector3f>();
//        ArrayList<Vector2f> tempTexCoords = new ArrayList<>();
//        ArrayList<Integer> tempIndexes = new ArrayList<Integer>();
//        atms.clear((byte)0, (byte)0, (byte)0, (byte)0);
//        for (CurrencyMesh c: meshes.sequencedValues()){
//        
//            c.bake(true, true);
//            tempVertices.addAll(Arrays.asList(c.vertices));
//            
//            for (int i = 0; i < 6; i++) {
//
//                ATMS tempATMS = new ATMS(16, 16);
//                tempATMS.snapshotATMS(c.atms, i * 16, 0, 16, 16, 0, 0);
//                tempATMS.update();
//                atms.drawATMS(tempATMS, cursor.get("ATMSx"), cursor.get("ATMSy"));
//                atms.update();
//                cursor.put("ATMSx", cursor.get("ATMSx") + 16);
//                if (cursor.get("ATMSx") >= 256){
//                
//                    cursor.put("ATMSx", 0);
//                    cursor.put("ATMSy", cursor.get("ATMSy") + 16);
//                }
//                //System.out.println(Arrays.toString(tempATMS.data));
//
//                //ATMSy and ATMSx Reset Every x 256;
//                //Put here next
//            }
//            
//           
//            
//            for (int i : c.indexes) {
//
//                tempIndexes.add(i + cursor.get("Vertices"));
//            }
//
//            cursor.put("Vertices", cursor.get("Vertices") + c.vertices.length);
//
//        }
//        
//        for (int i = 0; i < meshes.firstEntry().getValue().texCoords.length * meshes.size(); i++) {
//
//            //if (cursor.get("TexSliceXCount") <= cursor.get("TexSliceXMax")){
//            tempTexCoords.add(new Vector2f((float) (cursor.get("TexSliceX") * (float) ((1) / 15f)), ((float) cursor.get("TexSliceY") * (float) ((1) / 15f))));
////                } else {
////                    
////                    cursorFloat.put("TexCoordX", v.x * 6);
////                    
////                    System.out.println("TexCoordX " + cursorFloat.get("TexCoordX") + " TexSlice x:" + cursor.get("TexSliceX") + " y:" + cursor.get("TexSliceY"));
////                    cursor.put("TexSliceXCount", 1);
////                    
////                    continue;
////                    //tempTexCoords.add(new Vector2f());
////                }
//            cursor.put("TexSliceX", cursor.get("TexSliceX") + 1);
//
//            cursor.put("TexSliceXCount", cursor.get("TexSliceXCount") + 1);
//
//            if (cursor.get("TexSliceX") >= 16) {
//
//                cursor.put("TexSliceX", 0);
//                cursor.put("TexSliceY", cursor.get("TexSliceY") + 1);
//            }
//
//            //increase texsliceX by 1 until 16.  reset to texslicex = 0 and  add texslicey by 1
//            //Do Later,  Making 256 squares on a 256x256 ATMS Texture
//        }
//       // System.out.println( Arrays.asList(tempVertices.toArray(new Vector3f[0])));
//       vertices = new Vector3f[meshes.firstEntry().getValue().vertices.length * meshes.size()];
//       for (int i = 0; i < vertices.length; i++){
//    
//           if (i < tempVertices.size()){
//           
//               vertices[i] = new Vector3f(tempVertices.get(i)); 
//           }
//           else {
//           
//               vertices[i] = new Vector3f();
//           }
//        }
//       //vertices = tempVertices.toArray(new Vector3f[0]);
//       texCoords = new Vector2f[256];
//        for (int i = 0; i < texCoords.length; i++) {
//
//            if (i < tempTexCoords.size()) {
//
//                texCoords[i] = new Vector2f(tempTexCoords.get(i));
//            } else {
//
//                texCoords[i] = new Vector2f();
//            }
//        }
//        //texCoords = tempTexCoords.toArray(new Vector2f[0]);
//     //  System.out.println(Arrays.asList(texCoords));
//        
//        indexes = new int[meshes.firstEntry().getValue().indexes.length * meshes.size()];
//        for (int i = 0; i < indexes.length; i++){
//        
//            if (i < tempIndexes.size()) {
//
//                indexes[i] = (tempIndexes.get(i));
//            } else {
//
//                indexes[i] = 0;
//            }
//        }
//
//      //System.out.println(Arrays.toString(atms.data));
//       
//    }
    public void initGameShopPlayer() {
        
        mesh = new Mesh();
        int tileSize = (int)App.atmsSizeCurrencySurface.x;
        int atlasSize = (int)App.atmsSizeGameShopPlayer.x;
        int gridCount = atlasSize / tileSize; // 16 cells per row/column
        float cellUv = 1f / gridCount;

        ArrayList<Vector3f> tempVertices = new ArrayList<>();
        ArrayList<Vector2f> tempTexCoords = new ArrayList<>();
        ArrayList<Integer> tempIndexes = new ArrayList<>();

        atms.clear((byte) 0, (byte) 0, (byte) 0, (byte) 0);

        int slotIndex = 0;
        int vertexOffset = 0;

        for (CurrencyMesh c : meshes.sequencedValues()) {
            c.bake(true, true);

            int vertsPerSide = c.vertices.length / 6;

            // Copy each of the 6 side tiles (16x16) into the 256x256 player ATMS atlas
            for (int side = 0; side < 6; side++) {
                int dstX = (slotIndex % gridCount) * tileSize;
                int dstY = (slotIndex / gridCount) * tileSize;

                ATMS tempATMS = new ATMS(tileSize, tileSize);
                tempATMS.snapshotATMS(c.atms, side * tileSize, 0, tileSize, tileSize, 0, 0);
                tempATMS.update();

                atms.drawATMS(tempATMS, dstX, dstY);

                int tileX = slotIndex % gridCount;
                int tileY = slotIndex / gridCount;

                int sideStartVert = side * vertsPerSide;
                int sideEndVert = (side == 5) ? c.vertices.length : (side + 1) * vertsPerSide;

                for (int v = sideStartVert; v < sideEndVert; v++) {
                    tempVertices.add(new Vector3f(c.vertices[v]));

                    Vector2f srcUv = (c.texCoords != null && v < c.texCoords.length && c.texCoords[v] != null)
                            ? c.texCoords[v]
                            : new Vector2f(0f, 0f);

                    // Recover 0..1 UV within this side slice, then place into (tileX, tileY)
                    float localU = (srcUv.x * 6f) - side;
                    localU = Math.max(0f, Math.min(1f, localU));
                    float localV = Math.max(0f, Math.min(1f, srcUv.y));

                    float atlasU = (tileX + localU) * cellUv;
                    float atlasV = (tileY + localV) * cellUv;
                    tempTexCoords.add(new Vector2f(atlasU, atlasV));
                }

                slotIndex++;
            }

            for (int idx : c.indexes) {
                tempIndexes.add(idx + vertexOffset);
            }
            vertexOffset += c.vertices.length;
        }

        atms.update();
        
        if (meshes.isEmpty()) {
            vertices = new Vector3f[0];
            texCoords = new Vector2f[0];
            indexes = new int[0];
            atms.clear((byte) 0, (byte) 0, (byte) 0, (byte) 0);
            atms.update();
            return;
        }

        int totalVerts = meshes.firstEntry().getValue().vertices.length * meshes.size();
        vertices = new Vector3f[totalVerts];
        texCoords = new Vector2f[totalVerts];
        for (int i = 0; i < totalVerts; i++) {
            vertices[i] = i < tempVertices.size() ? tempVertices.get(i) : new Vector3f();
            texCoords[i] = i < tempTexCoords.size() ? tempTexCoords.get(i) : new Vector2f();
        }

        int totalIndexes = meshes.firstEntry().getValue().indexes.length * meshes.size();
        indexes = new int[totalIndexes];
        for (int i = 0; i < totalIndexes; i++) {
            indexes[i] = i < tempIndexes.size() ? tempIndexes.get(i) : 0;
        }
    }
    
    public void addCurrencyMesh(CurrencyMesh cm){
    
        meshes.put(cm.address + "_" + meshes.size(), cm);
        initGameShopPlayer();
    }
    
    public void bake(){
        
        initGameShopPlayer();
        // In GameShopPlayer.bake()
        if (this.geom != null) {
            App.app.getRootNode().detachChild(this.geom);
            App.playerCollisions.remove(this.geom);
        }
       
        for (CurrencyMesh cm: meshes.sequencedValues()){
        
            cm.bake(true, true);
        }
       //System.out.println(Arrays.toString(texCoords));
        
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
    
    public void genMarkerGeometries(){
    
        int total = 0;
        for (CurrencyMesh c: meshes.sequencedValues()){
        
            c.markerGeometries = c.genMarkerGeometries();
           // total+= c.markerGeometries.length;
           c.hideMarkerGeometries();
        }
        //System.out.println("MarkerGeoms " + total);
    }
    
    private static final int ATLAS_TILE_SIZE = (int)App.atmsSizeCurrencySurface.x;
    private static final int ATLAS_GRID_COUNT = (int)App.atmsSizeGameShopPlayer.x / ATLAS_TILE_SIZE; // 16

    private static class AtlasHit {

        final CurrencyMesh mesh;
        final int side;
        final Vector2f surfaceUv;

        AtlasHit(CurrencyMesh mesh, int side, Vector2f surfaceUv) {
            this.mesh = mesh;
            this.side = side;
            this.surfaceUv = surfaceUv;
        }
    }

    private AtlasHit resolveAtlasUv(Vector2f uv) {
        if (uv == null || meshes == null || meshes.isEmpty()) {
            return null;
        }

        float cellUv = 1f / ATLAS_GRID_COUNT;

        int tileX = (int) Math.floor(uv.x * ATLAS_GRID_COUNT);
        int tileY = (int) Math.floor(uv.y * ATLAS_GRID_COUNT);

        if (tileX < 0 || tileX >= ATLAS_GRID_COUNT || tileY < 0 || tileY >= ATLAS_GRID_COUNT) {
            return null;
        }

        int slotIndex = tileY * ATLAS_GRID_COUNT + tileX;
        int meshIndex = slotIndex / 6;
        int side = slotIndex % 6;

        CurrencyMesh targetMesh = null;
        int currentIndex = 0;
        for (CurrencyMesh cm : meshes.sequencedValues()) {
            if (currentIndex == meshIndex) {
                targetMesh = cm;
                break;
            }
            currentIndex++;
        }

        if (targetMesh == null) {
            return null;
        }

        float localU = ((uv.x - (tileX * cellUv)) / cellUv);
        float localV = ((uv.y - (tileY * cellUv)) / cellUv);
        localU = Math.max(0f, Math.min(1f, localU));
        localV = Math.max(0f, Math.min(1f, localV));

        return new AtlasHit(targetMesh, side, new Vector2f(localU, localV));
    }

    public void onClick(Vector2f uv) {
        AtlasHit hit = resolveAtlasUv(uv);
        if (hit == null) {
            return;
        }
        hit.mesh.dispatchClick(hit.side, hit.surfaceUv);
    }

    public void onDrag(Vector2f uv) {
        AtlasHit hit = resolveAtlasUv(uv);
        if (hit == null) {
            return;
        }
        hit.mesh.dispatchDrag(hit.side, hit.surfaceUv);
    }
//    public void onClick(Vector2f uv){
//    
//        System.out.println("Hi");
//    }
//    
//    public void onDrag(Vector2f uv){
//    
//        System.out.println("Hey");
//    }
    
    public boolean removeCurrencyMesh(CurrencyMesh target) {
        if (target == null || meshes == null || meshes.isEmpty()) {
            return false;
        }

        String keyToRemove = null;
        for (var entry : meshes.entrySet()) {
            if (entry.getValue() == target) {
                keyToRemove = entry.getKey();
                break;
            }
        }

        if (keyToRemove == null) {
            return false;
        }

        meshes.remove(keyToRemove);
        target.dispose();

        if (meshes.isEmpty()) {
            vertices = new Vector3f[0];
            texCoords = new Vector2f[0];
            indexes = new int[0];
            atms.clear((byte) 0, (byte) 0, (byte) 0, (byte) 0);
            atms.update();
            if (this.geom != null) {
                App.app.getRootNode().detachChild(this.geom);
                App.playerCollisions.remove(this.geom);
                this.geom = null;
            }
            return true;
        }

        bake();
        return true;
    }
}