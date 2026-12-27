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

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;

public class ATMSBrush {

    public enum Shape {
        CIRCLE,
        SQUARE
    }

    public Shape shape = Shape.CIRCLE;
    public int red = 255;
    public int green = 255;
    public int blue = 255;
    public int alpha = 255;
    public int radiusOrSize = (int) App.atmsSizeCurrencySurface.x / 8;

    public final ATMS brushPreview = new ATMS(App.atmsSizeCurrencySurface);
    public final ATMS redSlider = new ATMS(256, 1);
    public final ATMS greenSlider = new ATMS(256, 1);
    public final ATMS blueSlider = new ATMS(256, 1);
    public final ATMS alphaSlider = new ATMS(256, 1);

    
//    public final ATMS brushPreview = new ATMS(App.atmsSizeCurrencySurface);
//    public final ATMS redSlider = new ATMS(256, 1);
//    public final ATMS greenSlider = new ATMS(256, 1);
//    public final ATMS blueSlider = new ATMS(256, 1);
//    public final ATMS alphaSlider = new ATMS(256, 1);
    public final ATMS sizeSlider = new ATMS(256, 1);

    public int getMaxBrushSize() {
        // Replace with atmsSizeCurrencyMesh.x if you have that field in App/Main
        int max = (App.atmsSizeCurrencySurface != null) ? (int) App.atmsSizeCurrencySurface.x : 256;
        return Math.max(1, max);
    }

    public void setSizeFromUv(Vector2f uv) {
        int maxSize = getMaxBrushSize();
        float clampedU = Math.max(0f, Math.min(1f, uv.x));
        int value = 1 + Math.round(clampedU * (maxSize - 1));
        radiusOrSize = Math.max(1, Math.min(maxSize, value));
        rebuildSliders();
        rebuildBrushPreview();
    }

   // @Override
    public void rebuildSliders() {
        fillChannelStrip(redSlider, "RED", red);
        fillChannelStrip(greenSlider, "GREEN", green);
        fillChannelStrip(blueSlider, "BLUE", blue);
        fillChannelStrip(alphaSlider, "ALPHA", alpha);
        fillSizeStrip(sizeSlider, radiusOrSize, getMaxBrushSize());
    }

    private void fillSizeStrip(ATMS strip, int activeValue, int maxValue) {
        int clampedActive = Math.max(1, Math.min(maxValue, activeValue));
        int markerX = (maxValue <= 1)
                ? 0
                : Math.round(((clampedActive - 1f) / (maxValue - 1f)) * (strip.width - 1));

        for (int x = 0; x < strip.width; x++) {
            byte r = 90, g = 90, b = 90, a = (byte) 255;
            if (Math.abs(x - markerX) <= 2) {
                r = (byte) 255;
                g = (byte) 255;
                b = (byte) 255;
            }
            strip.setPixel(x, 0, r, g, b, a);
        }
        strip.update();
        rebuildBrushPreview();
    }
    public ATMSBrush() {
//        // --- PivotNode ATMS UI (Left: Brush + RGBA sliders, Right: 6 Mesh Sides) ---
//        App.brushPreviewPanel = new CurrencySurface(
//                CurrencySurface.genSurfaceVectors(new Vector3f(-4.5f, 2.2f, 0f), new Vector3f(-3.3f, 3.4f, 0f)),
//                App.atmsBrush.brushPreview,
//                "ATMS Brush Preview");
//        App.brushPreviewPanel.bake(true);
//        App.atmsPivotNode.attachChild(App.brushPreviewPanel.geom);

        rebuildAll();
    }

    public void setShape(Shape shape) {
        this.shape = shape;
        rebuildBrushPreview();
    }

    public void setChannelFromUv(String channel, Vector2f uv) {
        int value = Math.max(0, Math.min(255, Math.round(uv.x * 255f)));
        switch (channel) {
            case "RED" ->
                red = value;
            case "GREEN" ->
                green = value;
            case "BLUE" ->
                blue = value;
            case "ALPHA" ->
                alpha = value;
            default -> {
            }
        }
        rebuildSliders();
        rebuildBrushPreview();
    }

    public void rebuildAll() {
        rebuildSliders();
        rebuildBrushPreview();
    }

//    public void rebuildSliders() {
//        fillChannelStrip(redSlider, "RED", red);
//        fillChannelStrip(greenSlider, "GREEN", green);
//        fillChannelStrip(blueSlider, "BLUE", blue);
//        fillChannelStrip(alphaSlider, "ALPHA", alpha);
//    }

    private void fillChannelStrip(ATMS strip, String channel, int activeValue) {
        for (int x = 0; x < strip.width; x++) {
            int v = x;
            byte r = 0, g = 0, b = 0, a = (byte) 255;
            switch (channel) {
                case "RED" ->
                    r = (byte) v;
                case "GREEN" ->
                    g = (byte) v;
                case "BLUE" ->
                    b = (byte) v;
                case "ALPHA" -> {
                    r = (byte) 255;
                    g = (byte) 255;
                    b = (byte) 255;
                    a = (byte) v;
                }
            }
            // Highlight the currently selected value with a crisp white/inverse marker
            if (Math.abs(x - activeValue) <= 1) {
                r = (byte) 255;
                g = (byte) 255;
                b = (byte) 255;
                a = (byte) 255;
            }
            strip.setPixel(x, 0, r, g, b, a);
        }
        strip.update();
//        App.brushPreviewPanel.bake(true);
    }

//    public void rebuildBrushPreview() {
//        brushPreview.clear((byte) 20, (byte) 20, (byte) 20, (byte) 255);
//        byte r = (byte) red;
//        byte g = (byte) green;
//        byte b = (byte) blue;
//        byte a = (byte) alpha;
//        
//        int radius = radiusOrSize;//Math.max(1, Math.min(getMaxBrushSize(), radiusOrSize));
//
//        if (shape == Shape.CIRCLE) {
//            brushPreview.drawCircle((int)App.atmsSizeCurrencySurface.x / 2, (int) App.atmsSizeCurrencySurface.y / 2, radius, r, g, b, a);
//        } else {
//            int start = 8 - (radiusOrSize / 2);
//            brushPreview.drawSquare(start, start, radius, r, g, b, a);
//        }
//        brushPreview.update();
//    }

    public void rebuildBrushPreview() {
        brushPreview.clear((byte) 20, (byte) 20, (byte) 20, (byte) 255);
        byte r = (byte) red;
        byte g = (byte) green;
        byte b = (byte) blue;
        byte a = (byte) alpha;

        int maxSize = getMaxBrushSize();
        int size = Math.max(1, Math.min(maxSize, radiusOrSize));
        int half = Math.max(1, size / 2);

        int cx = brushPreview.width / 2;
        int cy = brushPreview.height / 2;

        if (shape == Shape.CIRCLE) {
            brushPreview.drawCircle(cx, cy, half, r, g, b, a);
        } else {
            int sideLen = Math.min(brushPreview.width, half * 2);
            int startX = cx - (sideLen / 2);
            int startY = cy - (sideLen / 2);
            brushPreview.drawSquare(startX, startY, sideLen, r, g, b, a);
        }
        brushPreview.update();
        
//        App.brushPreviewPanel.bake(true);
    }
    public void paintMeshSide(CurrencyMesh targetMesh, int side, Vector2f uv) {
        if (targetMesh == null || targetMesh.surfaces == null) {
            return;
        }
        if (side < 0 || side >= targetMesh.surfaces.length) {
            return;
        }
        CurrencySurface surface = targetMesh.surfaces[side];
        if (surface == null || surface.atms == null) {
            return;
        }

        ATMS canvas = surface.atms;
        int px = Math.max(0, Math.min(canvas.width - 1, Math.round(uv.x * (canvas.width - 1))));
        int py = Math.max(0, Math.min(canvas.height - 1, Math.round(uv.y * (canvas.height - 1))));

        byte r = (byte) red;
        byte g = (byte) green;
        byte b = (byte) blue;
        byte a = (byte) alpha;

        if (shape == Shape.CIRCLE) {
            canvas.drawCircle(px, py, Math.max(1, radiusOrSize / 2), r, g, b, a);
        } else {
            int half = Math.max(1, radiusOrSize / 2);
            canvas.drawSquare(px - half, py - half, half * 2, r, g, b, a);
        }
        canvas.update();

        // Keep selectedSurface aligned with the side being painted
        App.selectedSurface = surface;

//        if (targetMesh instanceof EyesMesh eyesMesh) {
//            boolean isRightEye = (side == CurrencyMesh.FRONT
//                    || side == CurrencyMesh.TOP
//                    || side == CurrencyMesh.RIGHT);
//            eyesMesh.syncEyeGroupATMS(isRightEye, side);
//        }
        // Re-bake the mesh atlas and player atlas
        targetMesh.bake(true, true);
        if (App.player != null) {
            App.player.bake();
        }
        
       
        App.syncATMSSidePanels(targetMesh);
    }
    
   
}
