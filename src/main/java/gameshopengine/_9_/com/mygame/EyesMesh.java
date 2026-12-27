/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gameshopengine._9_.com.mygame;

/**
 *
 * @author lyndenjayevansllc
 */
//package com.mygame;
//package com.mygame;
//package com.mygame;
//package com.mygame;

import com.jme3.math.Vector3f;
import java.util.ArrayList;
import java.util.HashMap;

public class EyesMesh extends CurrencyMesh {

    public static final float DEFAULT_EYE_GAP = 0.5f;
    public static final float DEFAULT_LAYER_STEP = 0.02f;

    public EyesMesh() {
        super();
    }

    public EyesMesh(Vector3f center, float halfSize, String address) {
        this(center, halfSize, DEFAULT_EYE_GAP, DEFAULT_LAYER_STEP, address);
    }

    public EyesMesh(Vector3f center, float halfSize, float eyeGap, float layerStep, String address) {
        super(buildFlatEyeStacks(center, halfSize, eyeGap, layerStep), address);
    }

    private static CurrencySurface[] buildFlatEyeStacks(
            Vector3f center,
            float halfSize,
            float eyeGap,
            float layerStep) {

        Vector3f safeCenter = (center != null) ? center.clone() : new Vector3f();
        float eyeCenterOffset = halfSize + (eyeGap * 0.5f);

        Vector3f rightEyeCenter = new Vector3f(safeCenter.x + eyeCenterOffset, safeCenter.y, safeCenter.z);
        Vector3f leftEyeCenter = new Vector3f(safeCenter.x - eyeCenterOffset, safeCenter.y, safeCenter.z);

        CurrencySurface[] rightStack = createFlatStack(rightEyeCenter, halfSize, layerStep, "RightEye");
        CurrencySurface[] leftStack = createFlatStack(leftEyeCenter, halfSize, layerStep, "LeftEye");

        CurrencySurface[] eyeSurfaces = new CurrencySurface[6];
        // Right eye (Eye 2) -> FRONT, TOP, RIGHT
        eyeSurfaces[FRONT] = rightStack[0];
        eyeSurfaces[TOP] = rightStack[1];
        eyeSurfaces[RIGHT] = rightStack[2];

        // Left eye (Eye 1) -> BACK, BOTTOM, LEFT
        eyeSurfaces[BACK] = leftStack[0];
        eyeSurfaces[BOTTOM] = leftStack[1];
        eyeSurfaces[LEFT] = leftStack[2];

        return eyeSurfaces;
    }

    private static CurrencySurface[] createFlatStack(
            Vector3f eyeCenter,
            float halfSize,
            float layerStep,
            String prefix) {

        CurrencySurface[] stack = new CurrencySurface[3];
        for (int i = 0; i < 3; i++) {
            float z = eyeCenter.z + ((i - 1) * layerStep);
            Vector3f start = new Vector3f(eyeCenter.x - halfSize, eyeCenter.y - halfSize, z);
            Vector3f end = new Vector3f(eyeCenter.x + halfSize, eyeCenter.y + halfSize, z);

            Vector3f[] cps = deepCopyControlPoints(CurrencySurface.genSurfaceVectors(start, end));

            ATMS surfaceAtms = createDefaultEyeAtms();
            stack[i] = new CurrencySurface(cps, surfaceAtms, prefix + "_Layer_" + i);
        }
        return stack;
    }

    private static ATMS createDefaultEyeAtms() {
        ATMS atms = new ATMS(App.atmsSizeCurrencySurface);
        atms.clear((byte) 0, (byte) 0, (byte) 255, (byte) 255);
        atms.drawCircle(
                atms.width / 2,
                atms.height / 2,
                atms.width / 2,
                (byte) 0, (byte) 0, (byte) 127, (byte) 255);
        atms.update();
        return atms;
    }

    private static Vector3f[] deepCopyControlPoints(Vector3f[] source) {
        Vector3f[] copy = new Vector3f[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = (source[i] != null) ? source[i].clone() : new Vector3f();
        }
        return copy;
    }
    
    @Override
    public MarkerGeometry[] genMarkerGeometries() {
        ArrayList<MarkerGeometry> tempMarkerGeometry = new ArrayList<>();
        HashMap<String, MarkerGeometry> groupPositionToMarker = new HashMap<>();
        final float epsilon = 1e-4f;

        if (surfaces == null) {
            return new MarkerGeometry[0];
        }

        for (int side = 0; side < surfaces.length; side++) {
            CurrencySurface s = surfaces[side];
            if (s == null || s.controlPoints == null) {
                continue;
            }

            boolean isRightEye = (side == FRONT || side == TOP || side == RIGHT);
            String eyeGroup = isRightEye ? "R" : "L";

            for (int i = 0; i < s.controlPoints.length; i++) {
                Vector3f point = s.controlPoints[i];
                if (point == null) {
                    continue;
                }

                MarkerGeometry existing = findEyeMarker(groupPositionToMarker, eyeGroup, point, epsilon);
                if (existing == null) {
                    MarkerGeometry marker = new MarkerGeometry(this, s, i);
                    tempMarkerGeometry.add(marker);
                    groupPositionToMarker.put(packEyeKey(eyeGroup, point, epsilon), marker);
                } else if (!existing.controlPointList.containsKey(s)) {
                    existing.controlPointList.put(s, i);
                }
            }
        }

        return tempMarkerGeometry.toArray(new MarkerGeometry[0]);
    }

    private static String packEyeKey(String eyeGroup, Vector3f p, float epsilon) {
        int qx = Math.round(p.x / epsilon);
        int qy = Math.round(p.y / epsilon);
        return eyeGroup + ":" + qx + ":" + qy;
    }

    private static MarkerGeometry findEyeMarker(
            HashMap<String, MarkerGeometry> map,
            String eyeGroup,
            Vector3f target,
            float epsilon) {
        String exactKey = packEyeKey(eyeGroup, target, epsilon);
        MarkerGeometry hit = map.get(exactKey);
        if (hit != null) {
            return hit;
        }

        // Neighbor-bucket check for boundary rounding safety (still strictly within the same eyeGroup)
        String prefix = eyeGroup + ":";
        float epsSq = epsilon * epsilon;
        for (var entry : map.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) {
                continue;
            }
            MarkerGeometry mg = entry.getValue();
            if (mg == null || mg.controlPointList.isEmpty()) {
                continue;
            }
            var first = mg.controlPointList.entrySet().iterator().next();
            Vector3f ref = first.getKey().controlPoints[first.getValue()];
            if (ref != null) {
                float dx = ref.x - target.x;
                float dy = ref.y - target.y;
                if ((dx * dx + dy * dy) <= epsSq) {
                    return mg;
                }
            }
        }
        return null;
    }
}
