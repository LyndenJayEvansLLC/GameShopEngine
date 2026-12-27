/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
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
       // throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
