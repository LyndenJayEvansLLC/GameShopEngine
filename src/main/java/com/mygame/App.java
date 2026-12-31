/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.app.SimpleApplication;
import com.jme3.renderer.Camera;

/**
 *
 * @author lynden-jay-evans
 */
public class App {
    
    public static SimpleApplication app;
    public static Camera cam;
    
    public App(SimpleApplication app){
    
        App.app = app;
        App.cam = App.app.getCamera();
        
        
    }
}
