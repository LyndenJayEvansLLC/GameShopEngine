/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.system.AppSettings;

/**
 *
 * @author lyndenjayevansllc
 */
public class Main extends SimpleApplication {
public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setResolution(700, 400);
        settings.setFullscreen(true); // false = windowed (default), true = fullscreen
        settings.setTitle("My Game");

        Main app = new  Main();
        
        app.setSettings(settings);
        app.setShowSettings(false); // skip the startup settings dialog if desired
        app.start();
    }
    @Override
    public void simpleInitApp() {
    
        App app = new App(this);
        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
       // inputManager.addMapping("ClickLeft", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
    
        inputManager.addRawInputListener(new AdaptableInputListener());
        
        Box b = new Box(1,1,1);
        
        Geometry geom = new Geometry("Box", b);
        
        Material mat = new Material(getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        
        mat.setColor("Color", ColorRGBA.Blue);
        
        geom.setMaterial(mat);
        
        rootNode.attachChild(geom);
    }
    
}
