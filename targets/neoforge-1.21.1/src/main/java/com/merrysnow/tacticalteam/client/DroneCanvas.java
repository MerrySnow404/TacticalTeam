package com.merrysnow.tacticalteam.client;

import com.sighs.apricityui.canvas.CanvasRenderingContext2D;
import com.sighs.apricityui.element.Canvas;
import net.minecraft.client.resources.language.I18n;

final class DroneCanvas {
    static final String WHITE = "#f5f6f2", GOLD = "#ffbd4b", ORANGE = "#ff8c35", CYAN = "#81e2eb",
            LINE = "#e4eef0ae", PANEL = "#0a1117bb", MUTED = "#aababe";
    static final int W = 960, H = 540;
    final CanvasRenderingContext2D c;

    private final boolean outline;

    DroneCanvas(Canvas canvas, boolean outline) {
        this.outline = outline;
        c = canvas.getContext("2d");
        c.clearRect(0, 0, W, H);
        c.setTextBaseline("middle");
    }

    static String t(String key, Object... args) { return I18n.get("drone.tacticalteam." + key, args); }

    void rect(double x, double y, double w, double h, String color) {
        c.setFillStyle(color);
        c.fillRect(x, y, w, h);
    }

    void ring(double x, double y, double r, String color, double width) {
        c.beginPath();
        c.arc(x, y, r, 0, Math.TAU);
        if (width == 0) {
            c.setFillStyle(color);
            c.fill();
        } else {
            c.setLineWidth(width);
            c.setStrokeStyle(color);
            c.stroke();
        }
    }

    void path(String color, double width, double... p) {
        c.beginPath();
        c.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i+=2) c.lineTo(p[i], p[i+1]);
        if (width == 0) {
            c.closePath();
            c.setFillStyle(color);
            c.fill();
        } else {
            c.setLineWidth(width);
            c.setStrokeStyle(color);
            c.stroke();
        }
    }

    void text(String value, int x, int y, int size, String color, String align) {
        c.setFont((size >= 15 ? "bold " : "") + size + "px Microsoft YaHei");
        c.setTextAlign(align);
        if (outline) {
            c.setLineWidth(2);
            c.setStrokeStyle("#07131de0");
            c.strokeText(value, x, y);
        } else {
            c.setFillStyle("#02070ba6");
            c.fillText(value, x+1, y+1);
        }
        c.setFillStyle(color);
        c.fillText(value, x, y);
    }

    void label(String value, int x, int y, int size, String color) { text(value,x,y,size,color,"left"); }
    void mid(String value, int x, int y, int size, String color) { text(value,x,y,size,color,"center"); }
    void right(String value, int x, int y, int size, String color) { text(value,x,y,size,color,"right"); }

    void bracket(int x, int y, int halfW, int halfH, int len, String color) {
        for (int i=-1; i<=1; i+=2) for (int j=-1; j<=1; j+=2) {
            int a = x + i*halfW, b = y + j*halfH;
            path(color, 1.5, a-i*len,b, a,b, a,b-j*len);
        }
    }

    void icon(int id, int x, int y, String color) {
        c.save();
        c.translate(x, y);
        switch (id) {
            case 0 -> {
                path(color,1.6,-12,0, -6,-5, 0,-7, 6,-5, 12,0, 6,5, 0,7, -6,5, -12,0);
                ring(0,0,3,color,0);
            }
            case 1 -> {
                path(color,0,-10,-3,-6,-3,-1,-8,-1,8,-6,3,-10,3);
                for (int i=0;i<2;i++) path(color,2,3+4*i,-4-3*i,5+5*i,0,3+4*i,4+3*i);
            }
            case 2 -> { rect(-3,-10,6,20,color); rect(-10,-3,20,6,color); }
            case 3 -> path(color,0,4,-12,-8,1,-1,1,-4,12,9,-3,2,-3);
            case 4 -> {
                ring(0,0,4,color,0);
                for (int i=0;i<8;i++) { path(color,2,6,0,11,0); c.rotate(Math.PI/4); }
            }
            case 5 -> path(color,0,0,-13,3,-3,11,0,3,3,0,13,-3,3,-11,0,-3,-3);
        }
        c.restore();
    }
}
