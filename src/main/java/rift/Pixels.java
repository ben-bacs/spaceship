package rift;

import java.util.Arrays;

/** Small, opaque RGB framebuffer. Coordinates are in logical arcade pixels. */
final class Pixels {
    static final int INK=0x090921, ICE=0xeaffff, AQUA=0x51faff, GOLD=0xffd45b, PINK=0xff5078;
    final int w,h;
    final int[] rgb;

    Pixels(int w,int h) {
        this.w=w; this.h=h;
        rgb=new int[w*h];
    }

    static int blend(int a,int b,double f) {
        int t=(int)(Math.min(1,Math.max(0,f))*256);
        return ((((a&0xff00ff)*(256-t)+(b&0xff00ff)*t)>>>8)&0xff00ff)
              |((((a&0xff00)*(256-t)+(b&0xff00)*t)>>>8)&0xff00);
    }

    void dot(int x,int y,int c) {
        if(x>=0 && x<w && y>=0 && y<h) rgb[y*w+x]=c;
    }

    void box(int x,int y,int width,int height,int c) {
        int l=Math.max(0,x),r=Math.min(x+width,w);
        if(l>=r) return;
        for(int i=Math.max(0,y);i<Math.min(h,y+height);i++)
            Arrays.fill(rgb,i*w+l,i*w+r,c);
    }

    void line(int x,int y,int x2,int y2,int c) {
        int n=Math.max(Math.abs(x2-x),Math.abs(y2-y));
        if(n==0) {dot(x,y,c);return;}
        for(int i=0;i<=n;i++) dot(x+(x2-x)*i/n,y+(y2-y)*i/n,c);
    }

    void ring(int x,int y,int r,int c) {
        for(int i=0;i<=r*0.71;i++) {
            int j=(int)Math.round(Math.sqrt(r*r-i*i));
            for(int a=-1;a<=1;a+=2) for(int b=-1;b<=1;b+=2) {
                dot(x+a*i,y+b*j,c); dot(x+a*j,y+b*i,c);
            }
        }
    }

    void glow(int x,int y,int r,int c,double power) {
        for(int i=Math.max(0,y-r);i<=Math.min(h-1,y+r);i++)
            for(int j=Math.max(0,x-r);j<=Math.min(w-1,x+r);j++) {
                double f=1-((i-y)*(i-y)+(j-x)*(j-x))/(double)(r*r);
                if(f>0) rgb[i*w+j]=blend(rgb[i*w+j],c,power*f*f*f);
            }
    }

    void star(int x,int y,int size,int c) {
        glow(x,y,size*2,c,0.55);
        box(x-size,y,size*2+1,1,c); box(x,y-size,1,size*2+1,c);
        if(size>3) box(x-1,y-1,3,3,c);
        dot(x,y,ICE);
    }

    // Each row describes a half sprite, from the center seam to the wingtip.
    void sprite(String[] art,int[] colors,int x,int y,int scale,boolean flash) {
        int top=y-art.length*scale/2;
        for(int i=0;i<art.length;i++) for(int j=0;j<art[i].length();j++) {
            int n=art[i].charAt(j)-'0';
            if(n<=0) continue;
            int color=flash?ICE:colors[n];
            box(x+j*scale-scale/2,top+i*scale,scale,scale,color);
            if(j>0) box(x-j*scale-scale/2,top+i*scale,scale,scale,color);
        }
    }

    // Original 5 by 7 lettering, five vertical bit columns per glyph.
    private static final String CHARS="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789+-!./:<>?";
    private static final String[] BITS={
        "7e1111117e","7f49494936","3e41414122","7f4141413e","7f49494941","7f09090901",
        "3e41415172","7f0808087f","41417f4141","204041413f","7f08142241","7f40404040",
        "7f020c027f","7f0408107f","3e4141413e","7f09090906","3e4151215e","7f09192946",
        "2649494932","01017f0101","3f4040403f","1f2040201f","7f2018207f","6314081463",
        "0304780403","6151494543","3e4551493e","00427f4000","6251494946","2249494936",
        "0f08087f08","2f49494931","3e49494932","0101710907","3649494936","264949493e",
        "08083e0808","0808080808","00005f0000","0000600000","6010080403","0000360000",
        "0814224100","0041221408","0201590906"
    };
    static final int[][] FONT=new int[BITS.length][5];
    static {
        for(int i=0;i<BITS.length;i++) for(int j=0;j<5;j++)
            FONT[i][j]=Integer.parseInt(BITS[i].substring(j*2,j*2+2),16);
    }

    void text(String s,int x,int y,int scale,int c) {
        for(int i=0;i<s.length();i++,x+=6*scale) {
            int n=CHARS.indexOf(s.charAt(i));
            if(n<0) continue;
            for(int j=0;j<5;j++) for(int k=0;k<7;k++)
                if((FONT[n][j]&(1<<k))!=0) box(x+j*scale,y+k*scale,scale,scale,c);
        }
    }

    void center(String s,int x,int y,int scale,int c) {
        text(s,x-(s.length()*6-1)*scale/2,y,scale,c);
    }

    void label(String s,int x,int y,int scale,int c) {
        center(s,x+1,y+scale,scale,INK);
        center(s,x,y,scale,c);
    }
}
