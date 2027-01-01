/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.collision.CollisionResults;
import com.jme3.input.RawInputListener;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;
import com.jme3.math.Ray;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;

/**
 *
 * @author lynden-jay-evans
 */
public class AdaptableInputListener implements RawInputListener{

    @Override
    public void beginInput() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void endInput() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void onJoyAxisEvent(JoyAxisEvent jae) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
         
    }

    @Override
    public void onJoyButtonEvent(JoyButtonEvent jbe) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void onMouseMotionEvent(MouseMotionEvent mme) {
      //  throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    
      Vector2f mouse2d = new Vector2f(mme.getX(), mme.getY());
      Vector3f origin = App.cam.getWorldCoordinates(mouse2d, 0);
      Vector3f direction = App.cam.getWorldCoordinates(mouse2d, 1);
      
      Ray ray = new Ray(origin, direction);
      
      CollisionResults results = new CollisionResults();
      App.app.getRootNode().collideWith(ray, results);
      
      if (results.size() > 0){
      
          System.out.println(results.getClosestCollision().getGeometry().getName());
      }
      //System.out.println(mouse2d);
      
    }

    @Override
    public void onMouseButtonEvent(MouseButtonEvent mbe) {
        
         
        
        //Vector2f click2d = App.app.getCamera().getWorldCoordinates(Vector2f.ZERO, 0)

        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void onKeyEvent(KeyInputEvent kie) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void onTouchEvent(TouchEvent te) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
