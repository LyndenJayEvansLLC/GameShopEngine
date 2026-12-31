/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mygame;

import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;
import java.nio.ByteBuffer;

/**
 *
 * @author lyndenjayevansllc
 */
public class ATMSLife {
    
    public byte[] red;
    public byte[] green;
    public byte[] blue;
    public byte[] alpha;
    public byte[] reflective;
    public byte[] thermodynamic;
    public byte[] light;
    public int width;
    public int height;
    
    public ATMSLife(int width, int height){
    
        this.width = width;
        this.height = height;
        
        red = new byte [width * height];
        green = new byte [width * height];
        blue = new byte [width * height];
        alpha = new byte [width * height];
        reflective = new byte [width * height];
        thermodynamic = new byte [width * height];
        light = new byte [width * height];
    
    }
    
    public Texture2D sell(ATMSLifeType atmsLT){
    
        ByteBuffer data = null;
        if (atmsLT == ATMSLifeType.NONE){
        
            System.out.println("This ATMS Doesnt Return Anything");
            assert(false);
        } else if (atmsLT == ATMSLifeType.RED){
        
            data = BufferUtils.createByteBuffer(red);
            
        } else if (atmsLT == ATMSLifeType.GREEN){
            
            data = BufferUtils.createByteBuffer(green);
            
        } else if (atmsLT == ATMSLifeType.BLUE) {
            
            data = BufferUtils.createByteBuffer(blue);
            
        } else if (atmsLT == ATMSLifeType.ALPHA){
            
            data = BufferUtils.createByteBuffer(alpha);
            
        } else if (atmsLT == ATMSLifeType.REFLECTIVE){
            
            data = BufferUtils.createByteBuffer(reflective);
            
        } else if (atmsLT == ATMSLifeType.THERMODYNAMIC){
            
            data = BufferUtils.createByteBuffer(thermodynamic);
        
        } else if (atmsLT == ATMSLifeType.LIGHT){
        
            data = BufferUtils.createByteBuffer(light);
        
        }
        
         
        Image image = new Image(Image.Format.Luminance8, width,  height, data, ColorSpace.Linear);
    
        return new Texture2D(image);
    }
    
    public void drawPixel(int x, int y, byte value, ATMSLifeType atmsLT){
    
          
        if (atmsLT == ATMSLifeType.NONE){
        
           
           
        } else if (atmsLT == ATMSLifeType.RED){
        
           red[(y * width) + x] = value;
            
        } else if (atmsLT == ATMSLifeType.GREEN){
            

           green[(y * width) + x] = value;            
        } else if (atmsLT == ATMSLifeType.BLUE) {
            

           blue[(y * width) + x] = value;            
        } else if (atmsLT == ATMSLifeType.ALPHA){
            

           alpha[(y * width) + x] = value;            
        } else if (atmsLT == ATMSLifeType.REFLECTIVE){
            

           reflective[(y * width) + x] = value;            
        } else if (atmsLT == ATMSLifeType.THERMODYNAMIC){
            

           thermodynamic[(y * width) + x] = value;        
        } else if (atmsLT == ATMSLifeType.LIGHT){
        

           light[(y * width) + x] = value;        
        }
    }
    
    public void drawSquare(int x, int y, int radius, byte value, ATMSLifeType atmsLT){
    
        for (int yi = y - radius; yi <= y + radius; yi++){
        
            for (int xi = x - radius; xi <= x + radius; xi++){
        
        
                if (((yi * width) + xi) >= 0 && ((yi * width) + xi) < width * height){
                
                    drawPixel(xi, yi, value, atmsLT);
                }
        
            }
        
        }
    }
    
    //Upgrade To Circles Later
    //Upgrade To Lines Later
    
}
