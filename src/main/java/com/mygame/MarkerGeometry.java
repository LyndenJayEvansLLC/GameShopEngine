/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import java.util.ArrayList;

/**
 *
 * @author lynden
 */
public class MarkerGeometry {
    
    public ArrayList<Vector3f> controlPointList;
    
    public Geometry markerGeom;
    
    public MarkerGeometry(){
    
        controlPointList = new ArrayList<>();
        
        Box b = new Box(0.1f, 0.1f, 0.1f);
        
        markerGeom = new Geometry("MarkerGeom", b);
        
    }
}
