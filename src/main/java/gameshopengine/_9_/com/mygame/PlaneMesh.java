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

import com.jme3.math.Vector3f;

public class PlaneMesh extends CurrencyMesh {

    public static final int ROWS = 2;
    public static final int COLS = 3;
    public static final float DEFAULT_TILE_SIZE = 2.0f;
    public static final float DEFAULT_GAP = 0.0f;

    public PlaneMesh() {
        super();
    }

    public PlaneMesh(Vector3f center, String address) {
        this(center, DEFAULT_TILE_SIZE, DEFAULT_GAP, address);
    }

    public PlaneMesh(Vector3f center, float tileSize, float gap, String address) {
        super(buildGridSurfaces(center, tileSize, gap), address);
    }

    private static CurrencySurface[] buildGridSurfaces(Vector3f center, float tileSize, float gap) {
        Vector3f safeCenter = (center != null) ? center.clone() : new Vector3f();
        float safeTileSize = Math.max(0.01f, tileSize);
        float safeGap = Math.max(0f, gap);

        float totalWidth = (COLS * safeTileSize) + ((COLS - 1) * safeGap);
        float totalDepth = (ROWS * safeTileSize) + ((ROWS - 1) * safeGap);

        float startX = safeCenter.x - (totalWidth * 0.5f);
        float startZ = safeCenter.z - (totalDepth * 0.5f);

        CurrencySurface[][] grid = new CurrencySurface[ROWS][COLS];
        CurrencySurface[] flatSurfaces = new CurrencySurface[6];

        int index = 0;
        for (int row = 0; row < ROWS; row++) {
            float z0 = startZ + row * (safeTileSize + safeGap);
            float z1 = z0 + safeTileSize;

            for (int col = 0; col < COLS; col++) {
                float x0 = startX + col * (safeTileSize + safeGap);
                float x1 = x0 + safeTileSize;

                Vector3f start = new Vector3f(x0, safeCenter.y, z0);
                Vector3f end = new Vector3f(x1, safeCenter.y, z1);
                Vector3f[] cps = deepCopyControlPoints(CurrencySurface.genSurfaceVectors(start, end));

                ATMS tileAtms = createDefaultTileAtms();
                CurrencySurface tile = new CurrencySurface(
                        cps,
                        tileAtms,
                        "Plane_R" + row + "_C" + col);

                grid[row][col] = tile;
                flatSurfaces[index++] = tile;
            }
        }

        // Preserve CurrencyMesh side ordering for ATMS tab compatibility
        flatSurfaces[FRONT] = grid[0][0];
        flatSurfaces[BACK] = grid[0][1];
        flatSurfaces[LEFT] = grid[0][2];
        flatSurfaces[RIGHT] = grid[1][0];
        flatSurfaces[TOP] = grid[1][1];
        flatSurfaces[BOTTOM] = grid[1][2];

        return flatSurfaces;
    }

    private static ATMS createDefaultTileAtms() {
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
