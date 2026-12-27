/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gameshopengine._9_.com.mygame;

import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.math.Vector4f;

/**
 *
 * @author lynden
 */
public class GameShopWord {
    
    public int startIndex;
    public int endIndex;
    public String word;
    public Vector3f position;
    public Vector4f uv;
    
    
    public GameShopWord(String word, int startIndex, Vector3f position){
    
        this.word = word;
        this.startIndex = startIndex;
        this.endIndex = startIndex + this.word.length() - 1;
        this.position = position;
        this.uv = new Vector4f();
    }
    
    public void onClick(Vector2f uv){
    
        
    }
}
