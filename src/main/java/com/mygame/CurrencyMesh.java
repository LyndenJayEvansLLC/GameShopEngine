/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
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
import java.util.HashSet;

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
    
    public static final int[] rowFront = new int[]{FRONT, RIGHT, BACK, LEFT};
    public static final int[] rowTop = new int[]{TOP, RIGHT, BOTTOM, LEFT};
    public static final int[] columnFront = new int[]{FRONT, TOP, BACK, BOTTOM};
    public static final int[] columnRight = new int[]{RIGHT, TOP, LEFT, BOTTOM};

      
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
    
    public MarkerGeometry[] markerGeometries;
    
    public MarkerGeometrySelectionMode selectionMode;
    
    public CurrencyMesh(CurrencySurface[] surfaces, String address){
        
        this.surfaces = surfaces;
        this.address = address;
        
        this.atms = new ATMS(16 * 6, 16);
        this.controlPoints = new Vector3f[surfaces[0].controlPoints.length * 6];
        this.vertices = new Vector3f[surfaces[0].vertices.length * 6];
        this.texCoords = new Vector2f[surfaces[0].texCoords.length * 6];
        this.indexes = new int [surfaces[0].indexes.length * 6];
        this.mesh = new Mesh();
       // this.vertices = new Vector3f[6 * 6 * 6 * 4];
       // this.texCoords =
         
         
    }
    
//    public MarkerGeometry[] genMarkerGeometries(){
//    
//        ArrayList<MarkerGeometry> tempMarkerGeometry = new ArrayList<>();
//        
//        
//        return null;
//    }
    
    public MarkerGeometry[] genMarkerGeometries() {
        ArrayList<MarkerGeometry> tempMarkerGeometry = new ArrayList<>();
        HashMap<Vector3f, MarkerGeometry> positionToMarker = new HashMap<>();
        final float epsilon = 1e-5f;

        if (surfaces == null) {
            return new MarkerGeometry[0];
        }

        for (CurrencySurface s : surfaces) {
            if (s == null || s.controlPoints == null) {
                continue;
            }

            for (int i = 0; i < s.controlPoints.length; i++) {
                Vector3f point = s.controlPoints[i];
                if (point == null) {
                    continue;
                }

                MarkerGeometry existing = findExistingMarker(positionToMarker, point, epsilon);
                if (existing == null) {
                    MarkerGeometry marker = new MarkerGeometry(this, s, i);
                    tempMarkerGeometry.add(marker);
                    positionToMarker.put(new Vector3f(point), marker);
                } else if (!existing.controlPointList.containsKey(s)) {
                    // Track overlapping surface control points without creating duplicate geometry
                    existing.controlPointList.put(s, i);
                }
            }
        }
        

        return tempMarkerGeometry.toArray(new MarkerGeometry[0]);
    }
    
   // public void hideMarkerGeometries(){
    
        // In CurrencyMesh.hideMarkerGeometries()
public void hideMarkerGeometries() {
        if (markerGeometries == null) {
            return;
        }
        for (MarkerGeometry mg : markerGeometries) {
            if (mg != null && mg.markerGeom != null) {
                App.app.getRootNode().detachChild(mg.markerGeom);
            }
        }
    
    }
    
        public void showMarkerGeometries() {

        for (MarkerGeometry mg : markerGeometries) {

            App.app.getRootNode().attachChild(mg.markerGeom);
        }
    }

    private MarkerGeometry findExistingMarker(
            HashMap<Vector3f, MarkerGeometry> positionToMarker,
            Vector3f target,
            float epsilon) {
        MarkerGeometry exact = positionToMarker.get(target);
        if (exact != null) {
            return exact;
        }

        for (HashMap.Entry<Vector3f, MarkerGeometry> entry : positionToMarker.entrySet()) {
            if (entry.getKey().distanceSquared(target) <= epsilon * epsilon) {
                return entry.getValue();
            }
        }

        return null;
    }
    
    
    //bottom right back to bottom left front to top right back to top left front
    
    public static CurrencySurface[] genSurfaces(Vector3f[] corners){
    
        CurrencySurface[] s = new CurrencySurface[6];
              
        ATMS atms = new ATMS(16,16);
        atms.clear((byte)0, (byte)0, (byte)255, (byte)255);
        atms.drawCircle(atms.width/2, atms.height/2, atms.width/2, (byte)0, (byte)0, (byte)127, (byte)255);
        atms.update();
        s[FRONT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTFRONT], corners[TOPRIGHTFRONT]), atms, "Front"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Front SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Front SuperCube " + uv);
                   
            }
        
        };
        s[BACK] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPRIGHTBACK]), atms, "Back"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Back SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Back SuperCube " + uv);
            }
            
            

        };
        s[LEFT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPLEFTFRONT]), atms, "Left"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Left SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Left SuperCube " + uv);
            }
            
            

        };
        s[RIGHT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMRIGHTFRONT], corners[TOPRIGHTBACK]), atms, "Right"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Right SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Right SuperCube " + uv);
            }
            
            

        };
        s[TOP] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[TOPLEFTFRONT], corners[TOPRIGHTBACK]), atms, "Top"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Top SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Top SuperCube " + uv);
            }
            
            

        };
        s[BOTTOM] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[BOTTOMRIGHTFRONT]), atms, "Bottom"){
            @Override
            public void onClick(Vector2f uv) {
                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Bottom SuperCube");
            }

            @Override
            public void onDrag(Vector2f uv) {
                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                System.out.println("Bottom SuperCube " + uv);
            }
            
            

        };
                                                                
        
        return s;
    }
    public void dispatchClick(int side, Vector2f surfaceUv) {
        if (surfaces != null && side >= 0 && side < surfaces.length && surfaces[side] != null) {
            surfaces[side].onClick(surfaceUv);
        }
        if (App.mode == Mode.CREATE) {

            App.selectMesh(this);
            System.out.println(this.address + " Selected");
        }
    }

    public void dispatchDrag(int side, Vector2f surfaceUv) {
        if (surfaces != null && side >= 0 && side < surfaces.length && surfaces[side] != null) {
            surfaces[side].onDrag(surfaceUv);
        }
        
        if (App.mode == Mode.CREATE) {

            App.selectMesh(this);
            System.out.println(this.address + " Selected");

        }
    }

    public void onClick(Vector2f uv) {
        System.out.println("SuperCube Clicked " + uv);
        int side = getSideFromSliceU(uv.x);
        if (side != -1) {
            dispatchClick(side, new Vector2f(getSliceLocalU(uv.x, side), uv.y));
        }
       
    }

    public void onDrag(Vector2f uv) {
        System.out.println("SuperCube Dragged " + uv);
        int side = getSideFromSliceU(uv.x);
        if (side != -1) {
            dispatchDrag(side, new Vector2f(getSliceLocalU(uv.x, side), uv.y));
        }
         
    }

    private int getSideFromSliceU(float u) {
        if (u < 0f || u > 1f) {
            return -1;
        }
        int side = (int) (u * 6f);
        return Math.min(side, 5);
    }

    private float getSliceLocalU(float u, int side) {
        float sliceWidth = 1f / 6f;
        float localU = (u - (side * sliceWidth)) * 6f;
        return Math.max(0f, Math.min(1f, localU));
    }
    
//    public void onClick(Vector2f uv){
//    
//        System.out.println("SuperCube Clicked");
////        for (CurrencySurface c: surfaces){
////        
////            c.onClick(uv);
////        }
//    }
//    
//    public void onDrag(Vector2f uv) {
//
//        System.out.println("SuperCube Dragged " + uv);
//        if (uv.x >=0 && uv.x <= 1f/6f){
//        
//            surfaces[FRONT].onDrag(new Vector2f((uv.x - 0f/6f) * 6f, uv.y));
//            
//        } else if (uv.x >= 1f/6f && uv.x <= 2f/6f){
//        
//            surfaces[BACK].onDrag(new Vector2f((uv.x - 1f/6f) * 6f, uv.y));
//            
//        } else if (uv.x >= 2f / 6f && uv.x <= 3f / 6f) {
//
//            surfaces[LEFT].onDrag(new Vector2f((uv.x - 2f / 6f) * 6f, uv.y));
//
//        } else if (uv.x >= 3f / 6f && uv.x <= 4f / 6f) {
//
//            surfaces[RIGHT].onDrag(new Vector2f((uv.x - 3f / 6f) * 6f, uv.y));
//
//        } else if (uv.x >= 4f / 6f && uv.x <= 5f / 6f) {
//
//            surfaces[TOP].onDrag(new Vector2f((uv.x - 4f / 6f) * 6f, uv.y));
//
//        } else if (uv.x >= 5f / 6f && uv.x <= 6f / 6f) {
//
//            surfaces[BOTTOM].onDrag(new Vector2f((uv.x - 5f / 6f) * 6f, uv.y));
//
//        }
////        for (CurrencySurface c: surfaces){
////        
////            c.onClick(uv);
////        }
//    }
    
    public void bake(boolean publish, boolean isPlayer){
    
        if (publish){
            for (CurrencySurface s : surfaces) {
            
                s.bake(false);
            }
            HashMap<String, Integer> cursor = new HashMap<>();
            cursor.put("ControlPoints", 0);
            cursor.put("Vertices", 0);
            cursor.put("ATMSx", 0);
            cursor.put("TexCoords", 0);
            cursor.put("TexSlice", 1);
            cursor.put("Indexes", 0);
            cursor.put("Total", 0);
            
            for (CurrencySurface s : surfaces) {

                for (int i = 0; i < s.controlPoints.length; i++){
                
                    controlPoints[cursor.get("ControlPoints") + i] = new Vector3f(s.controlPoints[i]);
                }
                cursor.put("ControlPoints", cursor.get("ControlPoints") + s.controlPoints.length);
                
                for (int i = 0; i < s.vertices.length; i++) {

                     vertices[cursor.get("Vertices") + i] = new Vector3f(s.vertices[i]);
                    
                }
              
                atms.drawATMS(s.atms, cursor.get("ATMSx"), 0 );
                cursor.put("ATMSx", cursor.get("ATMSx") + 16);
                atms.update();
                
                for (int i = 0; i < s.texCoords.length; i++){
                
                    float sliceWidth = 1.0f/6.0f;
                    float uStart = cursor.get("Total") * sliceWidth;
                    Vector2f srcUv = s.texCoords[i];
                    float mappedU = uStart + (srcUv.x * sliceWidth);
                    texCoords[cursor.get("TexCoords") + i] = new Vector2f(mappedU, srcUv.y);
//                    texCoords[cursor.get("TexCoords") + i] = new Vector2f(s.texCoords[i]);
//                    Vector2f tex =  texCoords[cursor.get("TexCoords") + i];
//                     texCoords[cursor.get("TexCoords") + i] = new Vector2f(tex.x * ((cursor.get("TexSlice"))), tex.y );
                }
                cursor.put("TexSlice", cursor.get("TexSlice") + 1);
                                
                cursor.put("TexCoords", cursor.get("TexCoords") + s.texCoords.length);

                for (int i = 0; i < s.indexes.length; i++) {

                    indexes[cursor.get("Indexes") + i] = (s.indexes[i] + cursor.get("Vertices"));

                }
                cursor.put("Indexes", cursor.get("Indexes") + s.indexes.length);
                cursor.put("Vertices", cursor.get("Vertices") + s.vertices.length);
                cursor.put("Total", cursor.get("Total") + 1);
                
            }
            
            
//            System.out.println(Arrays.toString(controlPoints));
//            System.out.println(controlPoints.length);
//            System.out.println(Arrays.toString(vertices));
//            System.out.println(vertices.length);
//            System.out.println(Arrays.toString(texCoords));
//            System.out.println(texCoords.length);
//            System.out.println(Arrays.toString(indexes));
//            System.out.println(indexes.length);
//            System.out.println(Arrays.toString(indexes));
//            System.out.println(indexes.length);
//System.out.println(Arrays.toString(atms.data));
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

            if (!isPlayer){
            App.app.getRootNode().attachChild(geom);
            App.meshCollisions.put(geom, this);
            }
            atms.update();
            
        } else {
        for (CurrencySurface s: surfaces){
        
            s.bake(true);
            //this.surfaces[FRONT].geom.setName("Front Geom");

        }
        }
    }
        
    
//    public void selectRow(){
//    
//        if (App.currentMarkerGeometry.cMesh == this){
//        
//            CurrencySurface currentSurface = App.currentMarkerGeometry.controlPointList.keySet().toArray(new CurrencySurface[0])[0];
//            
//            int side = 0;
//            for (int i = 0; i < 6; i++){
//            
//                if (currentSurface.equals(this.surfaces[i])){
//                side = i;
//                }
//            }
//            System.out.println("It Is The Same");
//            int controlPointNumber =  App.currentMarkerGeometry.controlPointList.get(currentSurface);
//               
//           
//            if (App.currentMarkerGeometry.controlPointList.size() == 1){
//            
//                int[] sides = new int[4];
//                if (side == TOP || side == BOTTOM) {
//
//                    sides = rowTop;
//                    selectionMode = MarkerGeometrySelectionMode.ROWTOP;
//                } else {
//                    sides = rowFront;
//                    selectionMode = MarkerGeometrySelectionMode.ROWFRONT;
//
//                }
//                
////                int startingSide = 0;
////                for (int i = 0; i < 4; i++){
////                
////                    if(sides[i] == side){
////                    
////                        startingSide = sides[i];
////                    }
////                }
//                
//                for (MarkerGeometry m: markerGeometries){
//                
//                    if (m.controlPointList.keySet().toArray(new CurrencySurface[0])[0].equals(currentSurface)){
//                    //for (CurrencySurface s: m.controlPointList.sequencedKeySet()){
//                     
//                        //if (selectionMode == MarkerGeometrySelectionMode.ROWFRONT){
//                        int mControlPointNumber =  m.controlPointList.get(currentSurface);
//
//                        HashSet<Integer> numbers = new HashSet<>();
//                        
//                        for (int i = 0; i < 5; i++){
//                        
//                            int currentNumber = (controlPointNumber - (controlPointNumber % 5)) + i;
//                             
//                            numbers.add(currentNumber);
//                            
//                        }
//                        
//                        if (numbers.contains(mControlPointNumber)){
//                        
//                            m.select();
//                        }
//                      
//                        
//                    } else {
//                        
//                        if (selectionMode == MarkerGeometrySelectionMode.ROWFRONT){
//                        
//                           if (hasSide(side, sides)){
//                           
//                               
//                           }
//                            
//                        }
//                    
//                    }
//                    //}
//                }
//                
//            } else if (App.currentMarkerGeometry.controlPointList.size() == 2) {
//
//            } else if (App.currentMarkerGeometry.controlPointList.size() == 3) {
//
//            }
//        }
//    }
//    
//    public void selectColumn(){
//    
//    }
    
//    public boolean hasSide(int side, int[] sides){
//    
//        for (int s: sides){
//        
//            if (s == side){
//            
//                return true;
//            }
//        }
//        
//        return false;
//    }
//    
//    public int getSide(){
//    
//        return 0;
//    }
    
    public void selectRow() {
        selectLoop(true);
    }

    public void selectColumn() {
        selectLoop(false);
    }

    private void selectLoop(boolean isRow) {
        if (App.currentMarkerGeometry == null || App.currentMarkerGeometry.cMesh != this) {
            return;
        }

        MarkerGeometry anchor = App.currentMarkerGeometry;
        int gridSize = 5; // Confirm against CurrencySurface control point count

        // Collect all (side, cpIndex) pairs belonging to the anchor marker (handles edges & corners)
        ArrayList<int[]> anchorRefs = new ArrayList<>();
        for (int side = 0; side < surfaces.length; side++) {
            Integer cp = anchor.controlPointList.get(surfaces[side]);
            if (cp != null) {
                anchorRefs.add(new int[]{side, cp});
            }
        }
        if (anchorRefs.isEmpty()) {
            return;
        }

        int primarySide = anchorRefs.get(0)[0];
        int primaryCp = anchorRefs.get(0)[1];
        int anchorRow = primaryCp / gridSize;
        int anchorCol = primaryCp % gridSize;

        int[] ring;
        if (isRow) {
            ring = (primarySide == TOP || primarySide == BOTTOM) ? rowTop : rowFront;
            selectionMode = (primarySide == TOP || primarySide == BOTTOM)
                    ? MarkerGeometrySelectionMode.ROWTOP
                    : MarkerGeometrySelectionMode.ROWFRONT;
        } else {
            ring = (primarySide == LEFT || primarySide == RIGHT) ? columnRight : columnFront;
            selectionMode = (primarySide == LEFT || primarySide == RIGHT)
                    ? MarkerGeometrySelectionMode.COLUMNRIGHT
                    : MarkerGeometrySelectionMode.COLUMNFRONT;
        }

        HashSet<Integer> ringSet = new HashSet<>();
        for (int s : ring) {
            ringSet.add(s);
        }

        for (MarkerGeometry m : markerGeometries) {
            if (m == null || m.controlPointList == null) {
                continue;
            }
            for (int side = 0; side < surfaces.length; side++) {
                if (!ringSet.contains(side)) {
                    continue;
                }
                Integer cp = m.controlPointList.get(surfaces[side]);
                if (cp == null) {
                    continue;
                }
                int r = cp / gridSize;
                int c = cp % gridSize;

                // Base wrap-around match; refine per-edge axis flips once your edge/corner rule is set
                boolean matches = isRow ? (r == anchorRow) : (c == anchorCol);
                if (matches) {
                    m.select();
                    break;
                }
            }
        }
    }
    
    public void selectAll(){
    
        for (MarkerGeometry m: markerGeometries){
        
            m.select();
        }
    }
}
