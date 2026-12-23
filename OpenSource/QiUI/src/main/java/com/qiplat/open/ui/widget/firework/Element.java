package com.qiplat.open.ui.widget.firework;

/**
 * Modified by Tiecode Project Team
 * Origin: https://github.com/covetcode/EditTextFirework-Demo/edit/master/edittextfirework/src/main/java/com/wayww/edittextfirework/Element.java
 */
class Element {
    public int color;
    public Double direction;
    public float speed;
    public float x = 0;
    public float y = 0;

    public Element(int color, Double direction, float speed){
        this.color = color;
        this.direction = direction;
        this.speed = speed;
    }
}
