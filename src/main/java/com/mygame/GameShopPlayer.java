/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
//package com.mygame;
//
//import com.jme3.material.Material;
//import com.jme3.material.RenderState;
//import com.jme3.math.ColorRGBA;
//import com.jme3.math.Vector2f;
//import com.jme3.math.Vector3f;
//import com.jme3.renderer.queue.RenderQueue;
//import com.jme3.scene.Geometry;
//import com.jme3.scene.Mesh;
//import com.jme3.scene.VertexBuffer;
//import com.jme3.util.BufferUtils;
//import java.util.HashMap;
//
///**
// *
// * @author lynden
// */
//public class GameShopPlayer {
//    
//   // public CurrencySurface[] surfaces;
//    public HashMap<String, CurrencyMesh> meshes;
//    public String address;
//
//    //7x7 CurrencyVectors;
//   //public Vector3f[] controlPoints;
//
//    public Vector3f[] vertices;
//
//    public ATMS atms;
//    //public String address;
//    public Mesh mesh;
//    public Vector2f[] texCoords;
//    public int[] indexes;
//    public Geometry geom;
//    
//    public GameShopPlayer(CurrencyMesh cMesh, String address){
//    
//        
//        atms = new ATMS(512, 512); //256 squares
//        
//        meshes = new HashMap<>();
//        meshes.put("Start", cMesh);
//        
//        this.address = address;
//        
//        vertices = new Vector3f[cMesh.vertices.length * meshes.size()];
//        for (int i = 0; i < vertices.length; i++){
//        
//            vertices[i] = new Vector3f(cMesh.vertices[i]);
//        }
//        
//        //atms.drawATMS(cMesh.atms, 0, 0); //update ATMS accordingly
//        
//        mesh = new Mesh();
//        
//        texCoords = new Vector2f[cMesh.texCoords.length * meshes.size()];
//        for (int i = 0; i < texCoords.length; i++) {
//
//            texCoords[i] = new Vector2f(cMesh.texCoords[i]);
//        }
//        
//        indexes = new int[indexes.length * meshes.size()];
//        for (int i = 0; i < indexes.length; i++) {
//
//            indexes[i] = cMesh.indexes[i];
//        }
//        
//    }
//    
//    public void bake(){
//    
//        for (CurrencyMesh m : meshes.values()) {
//            
//                m.bake(true,true);
//            }
//        
//        HashMap<String, Integer> cursor = new HashMap<>();
//        cursor.put("ControlPoints", 0);
//        cursor.put("Vertices", 0);
//        
//        cursor.put("ATMSx", 0);
//        cursor.put("ATMSy", 0);
//
//        cursor.put("TexCoords", 0);
//        cursor.put("TexSlice", 1);
//        cursor.put("Indexes", 0);
//        cursor.put("Total", 0);
//
//        for (CurrencyMesh s : meshes.values()) {
//
////            for (int i = 0; i < s.controlPoints.length; i++) {
////
////                controlPoints[cursor.get("ControlPoints") + i] = new Vector3f(s.controlPoints[i]);
////            }
////            cursor.put("ControlPoints", cursor.get("ControlPoints") + s.controlPoints.length);
//
//            for (int i = 0; i < s.vertices.length; i++) {
//
//                vertices[cursor.get("Vertices") + i] = new Vector3f(s.vertices[i]);
//
//            }
//
//            //make 6 sides of cube fit into 512x512 atms
//            atms.drawATMS(s.atms, cursor.get("ATMSx"), 0);
//            cursor.put("ATMSx", cursor.get("ATMSx") + 32);
//           
//            
//            atms.update();
//
//            for (int i = 0; i < s.texCoords.length; i++) {
//
//                float sliceWidth = 1.0f / 6.0f;
//                float uStart = cursor.get("Total") * sliceWidth;
//                Vector2f srcUv = s.texCoords[i];
//                float mappedU = uStart + (srcUv.x * sliceWidth);
//                texCoords[cursor.get("TexCoords") + i] = new Vector2f(mappedU, srcUv.y);
////                    texCoords[cursor.get("TexCoords") + i] = new Vector2f(s.texCoords[i]);
////                    Vector2f tex =  texCoords[cursor.get("TexCoords") + i];
////                     texCoords[cursor.get("TexCoords") + i] = new Vector2f(tex.x * ((cursor.get("TexSlice"))), tex.y );
//            }
//            cursor.put("TexSlice", cursor.get("TexSlice") + 1);
//
//            cursor.put("TexCoords", cursor.get("TexCoords") + s.texCoords.length);
//
//            for (int i = 0; i < s.indexes.length; i++) {
//
//                indexes[cursor.get("Indexes") + i] = (s.indexes[i] + cursor.get("Vertices"));
//
//            }
//            cursor.put("Indexes", cursor.get("Indexes") + s.indexes.length);
//            cursor.put("Vertices", cursor.get("Vertices") + s.vertices.length);
//            cursor.put("Total", cursor.get("Total") + 1);
//
//        }
//
////            System.out.println(Arrays.toString(controlPoints));
////            System.out.println(controlPoints.length);
////            System.out.println(Arrays.toString(vertices));
////            System.out.println(vertices.length);
////            System.out.println(Arrays.toString(texCoords));
////            System.out.println(texCoords.length);
////            System.out.println(Arrays.toString(indexes));
////            System.out.println(indexes.length);
////            System.out.println(Arrays.toString(indexes));
////            System.out.println(indexes.length);
////System.out.println(Arrays.toString(atms.data));
//        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));
//        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(texCoords));
//        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indexes));
//        mesh.setBuffer(VertexBuffer.Type.TexCoord2, 2, BufferUtils.createFloatBuffer(texCoords));
//
//        mesh.updateBound();
//
//        geom = new Geometry("Mesh", mesh);
//
//        Material mat = new Material(App.app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
//        //Material mat = new Material(App.app.getAssetManager(), "/MatDefs/UI.j3md");
//
//        mat.setColor("Color", ColorRGBA.White);
//        mat.setTexture("ColorMap", this.atms.getTexture());
//
//        // 1. Render both front and back faces (disables back-face culling)
//        mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
//
//// 2. Enable alpha transparency blending
//        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
//
//        geom.setMaterial(mat);
//
//// 3. Put semi-transparent objects in the Transparent bucket so depth sorting works properly
//        geom.setQueueBucket(RenderQueue.Bucket.Transparent);
//        //geom.setMaterial(mat);
//
//        //if (!isPlayer) {
//            App.app.getRootNode().attachChild(geom);
//            App.playerCollisions.put(geom, this);
//        //}
//        atms.update();
//        
//    }
//}

package com.mygame;

import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Combines multiple CurrencyMesh instances into a single mesh and a 512x512
 * ATMS atlas (16x16 grid = up to 256 32x32 squares), mirroring how CurrencyMesh
 * combines CurrencySurface instances.
 */
public class GameShopPlayer {

    public static final int ATLAS_SIZE = 512;
    public static final int TILE_SIZE = 32;
    public static final int GRID_DIM = ATLAS_SIZE / TILE_SIZE; // 16x16 = 256 tiles
    public static final int MAX_TILES = GRID_DIM * GRID_DIM;   // 256

    public static final class TilePlacement {

        final String meshKey;
        final CurrencyMesh mesh;
        final int faceIndex;
        final int gx;
        final int gy;

        TilePlacement(String meshKey, CurrencyMesh mesh, int faceIndex, int gx, int gy) {
            this.meshKey = meshKey;
            this.mesh = mesh;
            this.faceIndex = faceIndex;
            this.gx = gx;
            this.gy = gy;
        }
    }

    public LinkedHashMap<String, CurrencyMesh> meshes;
    public String address;

    public Vector3f[] vertices;
    public ATMS atms;
    public Mesh mesh;
    public Vector2f[] texCoords;
    public int[] indexes;
    public Geometry geom;

    private TilePlacement[] tileMap;

    public GameShopPlayer(CurrencyMesh cMesh, String address) {
        this.atms = new ATMS(ATLAS_SIZE, ATLAS_SIZE); // 256 32x32 squares
        this.meshes = new LinkedHashMap<>();
        this.address = address;
        this.mesh = new Mesh();

        if (cMesh != null) {
            this.meshes.put("Start", cMesh);
        }

        bake();
    }

    public void addMesh(String key, CurrencyMesh cMesh) {
        if (cMesh == null) {
            return;
        }
        meshes.put(key, cMesh);
    }

    public void removeMesh(String key) {
        meshes.remove(key);
    }

    public void bake() {
        int totalVertices = 0;
        int totalTexCoords = 0;
        int totalIndexes = 0;
        int totalTiles = 0;

        for (CurrencyMesh m : meshes.values()) {
            if (m == null || m.surfaces == null) {
                continue;
            }
            for (CurrencySurface s : m.surfaces) {
                if (s != null) {
                    s.bake(false);
                    totalVertices += s.vertices.length;
                    totalTexCoords += s.texCoords.length;
                    totalIndexes += s.indexes.length;
                }
            }
            totalTiles += m.surfaces.length;
        }

        if (totalTiles > MAX_TILES) {
            throw new IllegalStateException(
                    "Exceeded 512x512 ATMS capacity of " + MAX_TILES + " 32x32 squares: requested " + totalTiles
            );
        }

        vertices = new Vector3f[totalVertices];
        texCoords = new Vector2f[totalTexCoords];
        indexes = new int[totalIndexes];
        tileMap = new TilePlacement[MAX_TILES];

        atms.clear((byte) 0, (byte) 0, (byte) 0, (byte) 0);

        int vertexCursor = 0;
        int texCursor = 0;
        int indexCursor = 0;

        int gx = 0;
        int gy = 0;
        float cellUv = 1.0f / GRID_DIM; // 1/16f per 32px tile

        for (Map.Entry<String, CurrencyMesh> entry : meshes.entrySet()) {
            String meshKey = entry.getKey();
            CurrencyMesh cMesh = entry.getValue();
            if (cMesh == null || cMesh.surfaces == null) {
                continue;
            }

            int faceCount = cMesh.surfaces.length;

            // Keep a multi-face mesh strip on a single row when possible
            if (gx + faceCount > GRID_DIM) {
                gx = 0;
                gy++;
            }
            if (gy >= GRID_DIM) {
                throw new IllegalStateException("No 512x512 ATMS row space left for mesh: " + meshKey);
            }

            for (int f = 0; f < faceCount; f++) {
                CurrencySurface s = cMesh.surfaces[f];
                if (s == null) {
                    continue;
                }

                int pixelX = gx * TILE_SIZE;
                int pixelY = gy * TILE_SIZE;

                atms.drawATMS(s.atms, pixelX, pixelY);
                tileMap[gy * GRID_DIM + gx] = new TilePlacement(meshKey, cMesh, f, gx, gy);

                float uStart = gx * cellUv;
                float vStart = gy * cellUv;

                for (int i = 0; i < s.vertices.length; i++) {
                    vertices[vertexCursor + i] = new Vector3f(s.vertices[i]);
                }

                for (int i = 0; i < s.texCoords.length; i++) {
                    Vector2f srcUv = s.texCoords[i];
                    float mappedU = uStart + (srcUv.x * cellUv);
                    float mappedV = vStart + (srcUv.y * cellUv);
                    texCoords[texCursor + i] = new Vector2f(mappedU, mappedV);
                }

                for (int i = 0; i < s.indexes.length; i++) {
                    indexes[indexCursor + i] = s.indexes[i] + vertexCursor;
                }

                vertexCursor += s.vertices.length;
                texCursor += s.texCoords.length;
                indexCursor += s.indexes.length;

                gx++;
                if (gx >= GRID_DIM) {
                    gx = 0;
                    gy++;
                }
            }
        }

        atms.update();

        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(texCoords));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indexes));
        mesh.setBuffer(VertexBuffer.Type.TexCoord2, 2, BufferUtils.createFloatBuffer(texCoords));
        mesh.updateBound();

        if (geom == null) {
            geom = new Geometry(address != null ? address : "GameShopPlayer", mesh);

            Material mat = new Material(App.app.getAssetManager(), "/MatDefs/Flex.j3md");
            //mat.setColor("Color", ColorRGBA.White);
            mat.setTexture("ColorMap", atms.getTexture());
            mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
            mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);

            geom.setMaterial(mat);
            geom.setQueueBucket(RenderQueue.Bucket.Transparent);

            App.app.getRootNode().attachChild(geom);
            App.playerCollisions.put(geom, this);
        } else {
            geom.setMesh(mesh);
            geom.getMaterial().setTexture("ColorMap", atms.getTexture());
        }
    }

    private TilePlacement resolveTile(Vector2f uv) {
        if (uv == null || tileMap == null) {
            return null;
        }
        int gx = Math.min(GRID_DIM - 1, Math.max(0, (int) (uv.x * GRID_DIM)));
        int gy = Math.min(GRID_DIM - 1, Math.max(0, (int) (uv.y * GRID_DIM)));
        return tileMap[gy * GRID_DIM + gx];
    }

    private Vector2f toLocalTileUv(Vector2f uv, TilePlacement tile) {
        float cellUv = 1.0f / GRID_DIM;
        float localU = (uv.x - (tile.gx * cellUv)) * GRID_DIM;
        float localV = (uv.y - (tile.gy * cellUv)) * GRID_DIM;
        return new Vector2f(localU, localV);
    }
    
    public void onClick(Vector2f uv) {
        TilePlacement tile = resolveTile(uv);
        if (tile == null) {
            return;
        }
        Vector2f localUv = toLocalTileUv(uv, tile);
        App.activeDragLock = new App.DragLock(this, tile.mesh, tile.meshKey, tile.faceIndex, localUv);

        if (tile.mesh.surfaces != null && tile.faceIndex < tile.mesh.surfaces.length
                && tile.mesh.surfaces[tile.faceIndex] != null) {
            tile.mesh.surfaces[tile.faceIndex].onClick(localUv);
        }
        tile.mesh.onClick(localUv);
    }

    
    public void onDrag(Vector2f uv) {
        App.DragLock lock = App.activeDragLock;
        if (lock == null || lock.player != this || lock.cMesh == null) {
            return;
        }

        // Clamp or map UVs if needed; if still inside the locked tile's UV bounds, compute local UV,
        // otherwise reuse the last local UV on that locked face so it never jumps to another face.
        TilePlacement currentTile = resolveTile(uv);
        Vector2f localUv;
        if (currentTile != null
                && currentTile.mesh == lock.cMesh
                && currentTile.faceIndex == lock.faceIndex) {
            localUv = toLocalTileUv(uv, currentTile);
            lock.lastLocalUv = localUv;
        } else if (lock.lastLocalUv != null) {
            localUv = lock.lastLocalUv;
        } else {
            return;
        }

        if (lock.cMesh.surfaces != null && lock.faceIndex < lock.cMesh.surfaces.length
                && lock.cMesh.surfaces[lock.faceIndex] != null) {
            lock.cMesh.surfaces[lock.faceIndex].onDrag(localUv);
        }
        lock.cMesh.onDrag(localUv);
    }
//    public void onClick(Vector2f uv) {
//        TilePlacement tile = resolveTile(uv);
//        if (tile == null) {
//            return;
//        }
//        Vector2f localUv = toLocalTileUv(uv, tile);
//        if (tile.mesh.surfaces != null && tile.faceIndex < tile.mesh.surfaces.length
//                && tile.mesh.surfaces[tile.faceIndex] != null) {
//            tile.mesh.surfaces[tile.faceIndex].onClick(localUv);
//        }
//        tile.mesh.onClick(localUv);
//    }
//
//    public void onDrag(Vector2f uv) {
//        TilePlacement tile = resolveTile(uv);
//        if (tile == null) {
//            return;
//        }
//        Vector2f localUv = toLocalTileUv(uv, tile);
//        if (tile.mesh.surfaces != null && tile.faceIndex < tile.mesh.surfaces.length
//                && tile.mesh.surfaces[tile.faceIndex] != null) {
//            tile.mesh.surfaces[tile.faceIndex].onDrag(localUv);
//        }
//        tile.mesh.onDrag(localUv);
//    }
}
