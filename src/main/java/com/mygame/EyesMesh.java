/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

/**
 *
 * @author lyndenjayevansllc
 */
//package com.mygame;
//package com.mygame;

import com.jme3.math.Vector3f;

public class EyesMesh extends CurrencyMesh {

    public static final float DEFAULT_EYE_X_OFFSET = 1.0f;
    public static final float DEFAULT_LAYER_STEP = 0.02f;

    public EyesMesh() {
        super();
    }

    public EyesMesh(Vector3f center, float halfSize, String address) {
        this(center, halfSize, DEFAULT_EYE_X_OFFSET, DEFAULT_LAYER_STEP, address);
    }

    public EyesMesh(Vector3f center, float halfSize, float eyeXOffset, float layerStep, String address) {
        super(buildFlatEyeStacks(center, halfSize, eyeXOffset, layerStep), address);
    }

    private static CurrencySurface[] buildFlatEyeStacks(
            Vector3f center,
            float halfSize,
            float eyeXOffset,
            float layerStep) {

        Vector3f safeCenter = (center != null) ? center.clone() : new Vector3f();
        Vector3f rightEyeCenter = new Vector3f(safeCenter.x + eyeXOffset, safeCenter.y, safeCenter.z);
        Vector3f leftEyeCenter = new Vector3f(safeCenter.x - eyeXOffset, safeCenter.y, safeCenter.z);

        CurrencySurface[] rightStack = createFlatStack(rightEyeCenter, halfSize, layerStep, "RightEye");
        CurrencySurface[] leftStack = createFlatStack(leftEyeCenter, halfSize, layerStep, "LeftEye");

        CurrencySurface[] eyeSurfaces = new CurrencySurface[6];
        // Right eye -> FRONT, TOP, RIGHT
        eyeSurfaces[FRONT] = rightStack[0];
        eyeSurfaces[TOP] = rightStack[1];
        eyeSurfaces[RIGHT] = rightStack[2];

        // Left eye -> BACK, BOTTOM, LEFT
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
}