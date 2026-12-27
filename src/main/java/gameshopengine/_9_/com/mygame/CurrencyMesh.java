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
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import gameshopengine._9_.com.mygame.App;
import gameshopengine._9_.com.mygame.MarkerGeometry;
import java.io.IOException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author lynden
 */
public class CurrencyMesh implements Savable {
    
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
    
    public CurrencyMesh(){
    
    }
    public CurrencyMesh(CurrencySurface[] surfaces, String address){
        
        this.surfaces = surfaces;
        this.address = address;
        
        this.atms = new ATMS((int)App.atmsSizeCurrencySurface.x * 6, (int)App.atmsSizeCurrencySurface.y);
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
              
        ATMS atms = new ATMS(App.atmsSizeCurrencySurface);
        atms.clear((byte)0, (byte)0, (byte)255, (byte)255);
        atms.drawCircle(atms.width/2, atms.height/2, atms.width/2, (byte)0, (byte)0, (byte)127, (byte)255);
        atms.update();
        s[FRONT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTFRONT], corners[TOPRIGHTFRONT]), atms, "Front");
//        {
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Front SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Front SuperCube " + uv);
//                   
//            }
        
//        };
        s[BACK] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPRIGHTBACK]), atms, "Back");
//        {
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Back SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Back SuperCube " + uv);
//            }
//            
//            
//
//        };
        s[LEFT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[TOPLEFTFRONT]), atms, "Left");//{
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Left SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Left SuperCube " + uv);
//            }
//            
//            
//
//        };
        s[RIGHT] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMRIGHTFRONT], corners[TOPRIGHTBACK]), atms, "Right");//{
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Right SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Right SuperCube " + uv);
//            }
//            
//            
//
//        };
        s[TOP] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[TOPLEFTFRONT], corners[TOPRIGHTBACK]), atms, "Top");
//        {
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Top SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Top SuperCube " + uv);
//            }
//            
//            
//
//        };
        s[BOTTOM] = new CurrencySurface(CurrencySurface.genSurfaceVectors(corners[BOTTOMLEFTBACK], corners[BOTTOMRIGHTFRONT]), atms, "Bottom");
//        {
//            @Override
//            public void onClick(Vector2f uv) {
//                super.onClick(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Bottom SuperCube");
//            }
//
//            @Override
//            public void onDrag(Vector2f uv) {
//                super.onDrag(uv); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
//                System.out.println("Bottom SuperCube " + uv);
//            }
//            
//            
//
//        };
                                                                
        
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
                cursor.put("ATMSx", cursor.get("ATMSx") + (int) App.atmsSizeCurrencySurface.x);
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
    
//    public void makeCircle(){
//    
//        Vector3f average = new Vector3f();
//        
//        for (MarkerGeometry m: App.selectedMarkerGeometries){
//        
//            average = average.add(m.markerGeom.getLocalTranslation());
//        }
//        
//        average = average.divide(App.selectedMarkerGeometries.size());
//        
//        float averageDistance = 0;
//        
//        for (MarkerGeometry m: App.selectedMarkerGeometries){
//        
//            averageDistance += (m.markerGeom.getLocalTranslation().distance(average));
//        }
//        
//        averageDistance /= App.selectedMarkerGeometries.size();
//        
//        for (MarkerGeometry m : App.selectedMarkerGeometries) {
//
//            Vector3f toCenter = m.markerGeom.getLocalTranslation().subtract(average);
//            
//            //x ^2 + y ^2 + z ^2 = averageDistance^2;
//            //Sqrt(x^2 + y^2 + z^2) = averageDistance;
//            //x = sqrt(averagedistance^2 - y ^2 - z^2)
//            float x = FastMath.sqrt( FastMath.sqr(averageDistance) - FastMath.sqr(-toCenter.y) - FastMath.sqr(-toCenter.z));
//            float y = FastMath.sqrt( FastMath.sqr(averageDistance) - FastMath.sqr(-toCenter.x) - FastMath.sqr(-toCenter.z));
//            float z = FastMath.sqrt( FastMath.sqr(averageDistance) - FastMath.sqr(-toCenter.x) - FastMath.sqr(-toCenter.y));
//           
//            
////            Vector3f averageDistanceSolve = new Vector3f(;
//            
//            m.move(-toCenter.x, -toCenter.y, -toCenter.z);
//            m.move(x, y, z);
//            //m.move(average.x, averageDistance, averageDistance);
//            
//        }
//    }
    
    public void makeCircle() {
        if (App.selectedMarkerGeometries == null || App.selectedMarkerGeometries.isEmpty()) {
            return;
        }

        int count = App.selectedMarkerGeometries.size();
        Vector3f center = new Vector3f();
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            center.addLocal(m.markerGeom.getLocalTranslation());
        }
        center.divideLocal(count);

        // Estimate the best-fit plane normal using the 3x3 covariance matrix (PCA)
        float xx = 0f, xy = 0f, xz = 0f, yy = 0f, yz = 0f, zz = 0f;
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            Vector3f d = m.markerGeom.getLocalTranslation().subtract(center);
            xx += d.x * d.x;
            xy += d.x * d.y;
            xz += d.x * d.z;
            yy += d.y * d.y;
            yz += d.y * d.z;
            zz += d.z * d.z;
        }

        Vector3f normal = estimateSmallestEigenvector(xx, xy, xz, yy, yz, zz);
        if (normal.lengthSquared() < 1e-6f) {
            normal.set(0f, 1f, 0f);
        } else {
            normal.normalizeLocal();
        }

        // Compute projected in-plane vectors and average radius
        Vector3f[] radialDirs = new Vector3f[count];
        float avgRadius = 0f;
        int i = 0;

        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            Vector3f offset = m.markerGeom.getLocalTranslation().subtract(center);
            // Project onto plane: offset - normal * dot(offset, normal)
            Vector3f inPlane = offset.subtract(normal.mult(offset.dot(normal)));
            float dist = inPlane.length();

            if (dist < 1e-5f) {
                // Fallback tangent direction if a point sits right on the center axis
                Vector3f ref = Math.abs(normal.y) < 0.9f ? Vector3f.UNIT_Y : Vector3f.UNIT_X;
                inPlane = normal.cross(ref).normalizeLocal();
            } else {
                inPlane.divideLocal(dist);
            }

            radialDirs[i++] = inPlane;
            avgRadius += dist;
        }
        avgRadius /= count;

        // Move each marker from its current position to center + normal * h + radial * avgRadius
        // (Set `keepOutOfPlane = false` if you want all markers strictly coplanar on the circle.)
        boolean keepOutOfPlane = true;
        i = 0;
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            Vector3f current = m.markerGeom.getLocalTranslation();
            Vector3f offset = current.subtract(center);
            float outOfPlane = keepOutOfPlane ? offset.dot(normal) : 0f;

            Vector3f target = center
                    .add(normal.mult(outOfPlane))
                    .add(radialDirs[i].mult(avgRadius));

            Vector3f delta = target.subtract(current);
            m.move(delta.x, delta.y, delta.z);
            i++;
        }
    }

    private Vector3f estimateSmallestEigenvector(
            float xx, float xy, float xz,
            float yy, float yz, float zz) {
        // Power-iteration / inverse-style candidate axes from covariance rows
        Vector3f c0 = new Vector3f(xx, xy, xz);
        Vector3f c1 = new Vector3f(xy, yy, yz);
        Vector3f c2 = new Vector3f(xz, yz, zz);

        // Cross products of covariance rows approximate the normal to the dominant plane
        Vector3f n01 = c0.cross(c1);
        Vector3f n12 = c1.cross(c2);
        Vector3f n02 = c0.cross(c2);

        Vector3f best = n01;
        if (n12.lengthSquared() > best.lengthSquared()) {
            best = n12;
        }
        if (n02.lengthSquared() > best.lengthSquared()) {
            best = n02;
        }

        if (best.lengthSquared() < 1e-8f) {
            // Jacobi-lite fallback for near-degenerate matrices
            float[][] a = {
                {xx, xy, xz},
                {xy, yy, yz},
                {xz, yz, zz}
            };
            float[][] v = {
                {1f, 0f, 0f},
                {0f, 1f, 0f},
                {0f, 0f, 1f}
            };
            for (int iter = 0; iter < 12; iter++) {
                int p = 0, q = 1;
                if (Math.abs(a[0][2]) > Math.abs(a[p][q])) {
                    p = 0;
                    q = 2;
                }
                if (Math.abs(a[1][2]) > Math.abs(a[p][q])) {
                    p = 1;
                    q = 2;
                }
                if (Math.abs(a[p][q]) < 1e-6f) {
                    break;
                }

                float tau = (a[q][q] - a[p][p]) / (2f * a[p][q]);
                float t = (tau >= 0f)
                        ? (1f / (tau + FastMath.sqrt(1f + tau * tau)))
                        : (-1f / (-tau + FastMath.sqrt(1f + tau * tau)));
                float c = 1f / FastMath.sqrt(1f + t * t);
                float s = t * c;

                float app = a[p][p], aqq = a[q][q], apq = a[p][q];
                a[p][p] = app - t * apq;
                a[q][q] = aqq + t * apq;
                a[p][q] = a[q][p] = 0f;
                for (int r = 0; r < 3; r++) {
                    if (r != p && r != q) {
                        float arp = a[r][p], arq = a[r][q];
                        a[r][p] = a[p][r] = c * arp - s * arq;
                        a[r][q] = a[q][r] = s * arp + c * arq;
                    }
                    float vrp = v[r][p], vrq = v[r][q];
                    v[r][p] = c * vrp - s * vrq;
                    v[r][q] = s * vrp + c * vrq;
                }
            }
            int minIdx = 0;
            float minVal = a[0][0];
            for (int k = 1; k < 3; k++) {
                if (a[k][k] < minVal) {
                    minVal = a[k][k];
                    minIdx = k;
                }
            }
            return new Vector3f(v[0][minIdx], v[1][minIdx], v[2][minIdx]);
        }
        return best;
    }
    
    public void makeSphere() {
        makeSphere(false);
    }

    public void makeSphere(boolean uniformSpacing) {
        if (App.selectedMarkerGeometries == null || App.selectedMarkerGeometries.isEmpty()) {
            return;
        }

        int count = App.selectedMarkerGeometries.size();
        Vector3f center = new Vector3f();
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            if (m == null || m.markerGeom == null) {
                continue;
            }
            center.addLocal(m.markerGeom.getLocalTranslation());
        }
        center.divideLocal(count);

        float avgRadius = 0f;
        int validCount = 0;
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            if (m == null || m.markerGeom == null) {
                continue;
            }
            avgRadius += m.markerGeom.getLocalTranslation().distance(center);
            validCount++;
        }
        if (validCount == 0) {
            return;
        }
        avgRadius /= validCount;

        // Fallback direction if a marker sits directly on the center
        Vector3f fallbackDir = new Vector3f(0f, 1f, 0f);

        if (!uniformSpacing) {
            // Radial projection: preserves each marker's current direction around the center
            for (MarkerGeometry m : App.selectedMarkerGeometries) {
                if (m == null || m.markerGeom == null) {
                    continue;
                }
                Vector3f current = m.markerGeom.getLocalTranslation();
                Vector3f offset = current.subtract(center);
                float dist = offset.length();

                Vector3f dir = (dist < 1e-5f) ? fallbackDir.clone() : offset.divide(dist);
                Vector3f target = center.add(dir.mult(avgRadius));
                Vector3f delta = target.subtract(current);
                m.move(delta.x, delta.y, delta.z);
            }
            return;
        }

        // Optional Fibonacci-sphere redistribution (best for selectAll() / unorganized clouds)
        float goldenAngle = FastMath.PI * (3f - FastMath.sqrt(5f));
        int i = 0;
        for (MarkerGeometry m : App.selectedMarkerGeometries) {
            if (m == null || m.markerGeom == null) {
                continue;
            }
            float y = 1f - (2f * i) / Math.max(1, validCount - 1);
            float radiusAtY = FastMath.sqrt(Math.max(0f, 1f - y * y));
            float theta = goldenAngle * i;

            Vector3f dir = new Vector3f(
                    FastMath.cos(theta) * radiusAtY,
                    y,
                    FastMath.sin(theta) * radiusAtY
            ).normalizeLocal();

            Vector3f current = m.markerGeom.getLocalTranslation();
            Vector3f target = center.add(dir.mult(avgRadius));
            Vector3f delta = target.subtract(current);
            m.move(delta.x, delta.y, delta.z);
            i++;
        }
    }
    
    public enum FlipAxis {
        X, Y, Z
    }

    public void flip(FlipAxis axis) {
        if (axis == null || surfaces == null) {
            return;
        }

        // 1. Compute bounding-box center across all surface control points
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY);
        int pointCount = 0;

        for (CurrencySurface s : surfaces) {
            if (s == null || s.controlPoints == null) {
                continue;
            }
            for (Vector3f cp : s.controlPoints) {
                if (cp == null) {
                    continue;
                }
                min.minLocal(cp);
                max.maxLocal(cp);
                pointCount++;
            }
        }

        if (pointCount == 0) {
            return;
        }

        Vector3f center = min.add(max).multLocal(0.5f);

        // 2. Mirror every control point across the chosen axis at the mesh center
        for (CurrencySurface s : surfaces) {
            if (s == null || s.controlPoints == null) {
                continue;
            }
            for (Vector3f cp : s.controlPoints) {
                if (cp == null) {
                    continue;
                }
                switch (axis) {
                    case X ->
                        cp.x = (2f * center.x) - cp.x;
                    case Y ->
                        cp.y = (2f * center.y) - cp.y;
                    case Z ->
                        cp.z = (2f * center.z) - cp.z;
                }
            }
        }

        // 3. Keep marker geometries aligned if they exist
        if (markerGeometries != null) {
            for (MarkerGeometry mg : markerGeometries) {
                if (mg == null || mg.markerGeom == null || mg.controlPointList == null || mg.controlPointList.isEmpty()) {
                    continue;
                }
                var firstEntry = mg.controlPointList.entrySet().iterator().next();
                CurrencySurface surf = firstEntry.getKey();
                Integer idx = firstEntry.getValue();
                if (surf != null && idx != null && surf.controlPoints != null
                        && idx >= 0 && idx < surf.controlPoints.length
                        && surf.controlPoints[idx] != null) {
                    mg.markerGeom.setLocalTranslation(surf.controlPoints[idx].clone());
                }
            }
        }
    }
    
  

  

public static class SideCompletion {

        public final int side;
        public final int minRow;
        public final int maxRow;
        public final int minCol;
        public final int maxCol;
        public final int totalInRange;
        public final int newlySelected;
        public final int alreadySelected;
        public final boolean wrappedEdge;

        public SideCompletion(
                int side,
                int minRow, int maxRow,
                int minCol, int maxCol,
                int totalInRange,
                int newlySelected,
                int alreadySelected,
                boolean wrappedEdge) {
            this.side = side;
            this.minRow = minRow;
            this.maxRow = maxRow;
            this.minCol = minCol;
            this.maxCol = maxCol;
            this.totalInRange = totalInRange;
            this.newlySelected = newlySelected;
            this.alreadySelected = alreadySelected;
            this.wrappedEdge = wrappedEdge;
        }

        public float getCompletionRatio() {
            return totalInRange == 0 ? 1f : (float) (alreadySelected + newlySelected) / totalInRange;
        }
    }

    /**
     * Selects ranges using the currently selected markers in
     * App.selectedMarkerGeometries. Groups anchors by side so 1-side and 2-side
     * selections behave consistently, loops edges across rings, and returns a
     * completion summary per side.
     */
    public Map<Integer, SideCompletion> selectRange() {
        return selectRange(Arrays.asList(App.selectedMarkerGeometries.toArray(new MarkerGeometry[0])), 5, true);
    }

    public Map<Integer, SideCompletion> selectRange(
            List<MarkerGeometry> anchors,
            int gridSize,
            boolean loopEdges) {
        if (anchors == null || anchors.isEmpty() || markerGeometries == null || surfaces == null) {
            return Collections.emptyMap();
        }

        // 1. Collect (row, col) bounds per side from the selected/anchor markers
        Map<Integer, int[]> boundsBySide = new LinkedHashMap<>();
        for (MarkerGeometry anchor : anchors) {
            if (anchor == null || anchor.cMesh != this || anchor.controlPointList == null) {
                continue;
            }
            for (int side = 0; side < surfaces.length; side++) {
                CurrencySurface surf = surfaces[side];
                if (surf == null) {
                    continue;
                }
                Integer cp = anchor.controlPointList.get(surf);
                if (cp == null) {
                    continue;
                }
                int r = cp / gridSize;
                int c = cp % gridSize;
                int[] b = boundsBySide.get(side);
                if (b == null) {
                    // [minRow, maxRow, minCol, maxCol, anchorCount]
                    boundsBySide.put(side, new int[]{r, r, c, c, 1});
                } else {
                    b[0] = Math.min(b[0], r);
                    b[1] = Math.max(b[1], r);
                    b[2] = Math.min(b[2], c);
                    b[3] = Math.max(b[3], c);
                    b[4]++;
                }
            }
        }

        if (boundsBySide.isEmpty()) {
            return Collections.emptyMap();
        }

        // 2. Index existing markers by (side, row, col) for fast lookup & completion counts
        Map<Long, MarkerGeometry> gridIndex = new HashMap<>();
        for (MarkerGeometry m : markerGeometries) {
            if (m == null || m.controlPointList == null) {
                continue;
            }
            for (int side = 0; side < surfaces.length; side++) {
                CurrencySurface surf = surfaces[side];
                if (surf == null) {
                    continue;
                }
                Integer cp = m.controlPointList.get(surf);
                if (cp != null) {
                    long key = packCell(side, cp / gridSize, cp % gridSize);
                    gridIndex.putIfAbsent(key, m);
                }
            }
        }

        // 3. Complete each side independently (and optionally loop across its neighbor ring)
        Map<Integer, SideCompletion> completions = new LinkedHashMap<>();
        for (Map.Entry<Integer, int[]> entry : boundsBySide.entrySet()) {
            int side = entry.getKey();
            int[] b = entry.getValue();
            int minRow = b[0], maxRow = b[1], minCol = b[2], maxCol = b[3];

            boolean wrapped = false;
            int totalInRange = 0;
            int newlySelected = 0;
            int alreadySelected = 0;

            for (int r = minRow; r <= maxRow; r++) {
                for (int c = minCol; c <= maxCol; c++) {
                    int targetSide = side;
                    int rr = r;
                    int cc = c;

                    if (loopEdges && (r < 0 || r >= gridSize || c < 0 || c >= gridSize)) {
                        int[] looped = mapAcrossRing(side, r, c, gridSize);
                        targetSide = looped[0];
                        rr = looped[1];
                        cc = looped[2];
                        wrapped = true;
                    } else if (r < 0 || r >= gridSize || c < 0 || c >= gridSize) {
                        continue;
                    }

                    totalInRange++;
                    MarkerGeometry target = gridIndex.get(packCell(targetSide, rr, cc));
                    if (target == null) {
                        continue;
                    }

                    if (App.selectedMarkerGeometries != null && App.selectedMarkerGeometries.contains(target)) {
                        alreadySelected++;
                    } else {
                        target.select();
                        newlySelected++;
                    }
                }
            }

            completions.put(side, new SideCompletion(
                    side, minRow, maxRow, minCol, maxCol,
                    totalInRange, newlySelected, alreadySelected, wrapped
            ));
        }

        return completions;
    }

    private int[] mapAcrossRing(int side, int r, int c, int gridSize) {
        int[] ring = (side == TOP || side == BOTTOM) ? rowTop : rowFront;
        int pos = 0;
        for (int i = 0; i < ring.length; i++) {
            if (ring[i] == side) {
                pos = i;
                break;
            }
        }

        int sideShift = 0;
        if (c >= gridSize) {
            sideShift = c / gridSize;
            c = Math.floorMod(c, gridSize);
        } else if (c < 0) {
            sideShift = (int) Math.floor((double) c / gridSize);
            c = Math.floorMod(c, gridSize);
        }

        int nextSide = ring[Math.floorMod(pos + sideShift, ring.length)];
        int clampedRow = Math.max(0, Math.min(gridSize - 1, r));
        return new int[]{nextSide, clampedRow, c};
    }

    private static long packCell(int side, int row, int col) {
        return (((long) side & 0xFFL) << 32)
                | (((long) row & 0xFFFFL) << 16)
                | ((long) col & 0xFFFFL);
    }

    public void deselectMarkerGeometries() {
        if (markerGeometries == null) {
            return;
        }
        for (MarkerGeometry mg : markerGeometries) {
            if (mg == null) {
                continue;
            }
            if (App.selectedMarkerGeometries != null) {
                App.selectedMarkerGeometries.remove(mg);
            }
            if (App.currentMarkerGeometry == mg) {
                App.currentMarkerGeometry = null;
            }
            // Optional: if MarkerGeometry has a visual deselect/unhighlight method, call it here
            mg.deselect();
        }
    }
    
    public CurrencyMesh duplicateAt(Vector3f targetCenter, String newAddress) {
        if (this.surfaces == null || this.surfaces.length == 0) {
            return null;
        }

        // Compute current bounding-box center across all control points
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY);
        int count = 0;

        for (CurrencySurface s : this.surfaces) {
            if (s == null || s.controlPoints == null) {
                continue;
            }
            for (Vector3f cp : s.controlPoints) {
                if (cp != null) {
                    min.minLocal(cp);
                    max.maxLocal(cp);
                    count++;
                }
            }
        }

        Vector3f currentCenter = (count > 0) ? min.add(max).multLocal(0.5f) : new Vector3f();
        Vector3f delta = (targetCenter != null) ? targetCenter.subtract(currentCenter) : new Vector3f();

        // Deep-copy every CurrencySurface (controlPoints + ATMS pixel buffer)
        CurrencySurface[] copiedSurfaces = new CurrencySurface[this.surfaces.length];
        for (int i = 0; i < this.surfaces.length; i++) {
            CurrencySurface src = this.surfaces[i];
            if (src == null) {
                continue;
            }

            Vector3f[] copiedCps = new Vector3f[src.controlPoints.length];
            for (int j = 0; j < src.controlPoints.length; j++) {
                Vector3f cp = src.controlPoints[j];
                copiedCps[j] = (cp != null) ? cp.clone().addLocal(delta) : new Vector3f();
            }

            ATMS srcAtms = src.atms;
            ATMS copiedAtms = new ATMS(srcAtms.width, srcAtms.height);
            copiedAtms.setByteArray(srcAtms.getByteArray());
            copiedAtms.update();

            copiedSurfaces[i] = new CurrencySurface(copiedCps, copiedAtms, src.address);
        }

        CurrencyMesh copy = new CurrencyMesh(copiedSurfaces, newAddress);
        if (this.atms != null) {
            copy.atms = new ATMS(this.atms.width, this.atms.height);
            copy.atms.setByteArray(this.atms.getByteArray());
            copy.atms.update();
        }
        return copy;
    }

    public void dispose() {
        hideMarkerGeometries();
        if (markerGeometries != null) {
            for (MarkerGeometry mg : markerGeometries) {
                if (mg != null && mg.markerGeom != null) {
                    App.markerCollisions.remove(mg.markerGeom);
                    mg.markerGeom.removeFromParent();
                }
            }
            markerGeometries = null;
        }

        if (geom != null) {
            App.meshCollisions.remove(geom);
            geom.removeFromParent();
            geom = null;
        }

        if (surfaces != null) {
            for (CurrencySurface s : surfaces) {
                if (s != null && s.geom != null) {
                    App.surfaceCollisions.remove(s.geom);
                    s.geom.removeFromParent();
                }
            }
        }
    }
    
    public static CurrencySurface[] genEyeSurfaces(
            Vector3f[] corners,
            float rightSideXOffset,
            float leftSideXOffset) {
        CurrencySurface[] s = genSurfaces(corners);

        Vector3f rightShift = new Vector3f(rightSideXOffset, 0f, 0f);
        Vector3f leftShift = new Vector3f(leftSideXOffset, 0f, 0f);

        shiftSurfaceControlPoints(s[FRONT], rightShift);
        shiftSurfaceControlPoints(s[TOP], rightShift);
        shiftSurfaceControlPoints(s[RIGHT], rightShift);

        shiftSurfaceControlPoints(s[BACK], leftShift);
        shiftSurfaceControlPoints(s[BOTTOM], leftShift);
        shiftSurfaceControlPoints(s[LEFT], leftShift);

        return s;
    }

    private static void shiftSurfaceControlPoints(CurrencySurface surface, Vector3f delta) {
        if (surface == null || surface.controlPoints == null || delta == null) {
            return;
        }
        for (int i = 0; i < surface.controlPoints.length; i++) {
            if (surface.controlPoints[i] != null) {
                surface.controlPoints[i].addLocal(delta);
            }
        }
    }
    
    @Override
    public void write(JmeExporter je) throws IOException {
        OutputCapsule out = je.getCapsule(this);
        out.write(surfaces, "surfaces", null);
        out.write(address, "address", "");
        out.write(atms, "atms", null);
    }

    @Override
    public void read(JmeImporter ji) throws IOException {
        InputCapsule in = ji.getCapsule(this);
        Savable[] surfs = in.readSavableArray("surfaces", null);
        if (surfs != null) {
            this.surfaces = Arrays.copyOf(surfs, surfs.length, CurrencySurface[].class);
        }
        this.address = in.readString("address", "");
        this.atms = (ATMS) in.readSavable("atms", null);
        if (this.atms != null) {
            this.atms.rebuildTexture();
        }
        this.controlPoints = new Vector3f[surfaces[0].controlPoints.length * 6];
        this.vertices = new Vector3f[surfaces[0].vertices.length * 6];
        this.texCoords = new Vector2f[surfaces[0].texCoords.length * 6];
        this.indexes = new int[surfaces[0].indexes.length * 6];
        this.mesh = new Mesh();
    }
}
