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

import com.jme3.math.Vector2f;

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

    public ATMSBrush() {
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

    public void rebuildSliders() {
        fillChannelStrip(redSlider, "RED", red);
        fillChannelStrip(greenSlider, "GREEN", green);
        fillChannelStrip(blueSlider, "BLUE", blue);
        fillChannelStrip(alphaSlider, "ALPHA", alpha);
    }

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
    }

    public void rebuildBrushPreview() {
        brushPreview.clear((byte) 20, (byte) 20, (byte) 20, (byte) 255);
        byte r = (byte) red;
        byte g = (byte) green;
        byte b = (byte) blue;
        byte a = (byte) alpha;

        if (shape == Shape.CIRCLE) {
            brushPreview.drawCircle((int)App.atmsSizeCurrencySurface.x / 2, (int) App.atmsSizeCurrencySurface.y / 2, radiusOrSize, r, g, b, a);
        } else {
            int start = 8 - (radiusOrSize / 2);
            brushPreview.drawSquare(start, start, radiusOrSize, r, g, b, a);
        }
        brushPreview.update();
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

        // Re-bake the mesh atlas and player atlas
        targetMesh.bake(true, true);
        if (App.player != null) {
            App.player.bake();
        }
        
       
        App.syncATMSSidePanels(targetMesh);
    }
}
