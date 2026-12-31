package rift;

import static rift.Pixels.*;
import static rift.Game.State.*;

final class View {
    final Game g;
    final Pixels p;
    final Sky sky;
    final int w,h,m;
    View(Game game) {
        g=game; w=g.w; h=g.h; m=w/2;
        p=new Pixels(w,h); sky=new Sky(w,h);
    }
    static String digits(int n) {
        String s=""+n;
        while(s.length()<6) s="0"+s;
        return s;
    }

    void draw() {
        sky.paint(p,g.time,g.state==TITLE);
        if(g.state==TITLE) title();
        else {
            play();
            if(g.state==PAUSE || g.state==OVER) overlay();
        }
        audio();
    }

    private void title() {
        int t=g.time;
        p.sprite(Art.CUP,Art.PALETTES[3],22,20,2,false);
        p.text("BEST",38,12,1,GOLD);
        p.text(digits(g.best),38,23,1,ICE);
        int y=h*51/100+(int)(Math.sin(t/17.)*3);
        int s=w>=415?3:2;
        int gap=Math.min(129,w/4);
        for(int d=-1;d<=1;d+=2) {
            int x=m+d*gap;
            int bob=(int)(4*Math.cos(t/19.+d));
            p.glow(x,y+22+bob,30,0xfc1967,0.35);
            Art.alien(p,0,x,y+22+bob,2,false);
            Art.alien(p,1,m+d*(gap+gap/3),y-13+bob,1,false);
            if(w>440) Art.alien(p,2,m+d*(gap+69),y+11-bob,1,false);
            for(int j=0;j<3;j++) {
                int xx=m+d*(s*9+11+j*14), yy=y+16+(t*2+j*27)%53;
                p.line(xx,yy,xx+d*3,yy+9,0xa97be4);
            }
        }
        Art.ship(p,m,y,s,t,true);
        logo(h*22/100);
        button("START GAME");
        p.label("DRAG OR USE ARROWS TO MOVE",m,h*89/100,w>410?2:1,ICE);
        p.label("AUTO FIRE",m,h*89/100+20,1,AQUA);
    }

    // Seven columns per letter. Rows are masks, from the cap to the baseline.
    static final int[][] LOGO={
        {63,127,96,96,126,63,3,127,126},
        {127,127,28,28,28,28,28,28,28},
        {62,127,99,99,127,127,99,99,99},
        {126,127,99,99,127,124,110,103,99},
        {126,127,99,99,127,124,110,103,99},
        {127,127,28,28,28,28,28,127,127},
        {127,127,96,96,126,126,96,96,96},
        {127,127,28,28,28,28,28,28,28}
    };

    private void logo(int cy) {
        int s=Math.min(7,(w-16)/73),unit=9*s;
        int top=cy-unit/2, x0=m-34*s;
        for(int d=-1;d<=1;d+=2) for(int j=0;j<3;j++) {
            int len=(int)(s*(6-j*1.6)), x=m+d*(32*s+j*2);
            p.box(x-(d<0?len:0),cy-5+j*6,len,3,j==0?ICE:AQUA);
        }
        for(int pass=0;pass<3;pass++) for(int i=0;i<8;i++) for(int y=0;y<unit;y++) {
            int x=x0+(i*8+(i>=4?5:0))*s+(unit/2-y)/4;
            int row=LOGO[i][y/s];
            double f=y/(double)unit;
            int color=f<0.5?blend(ICE,0x8aedff,f*1.7):blend(0x2795ed,0x9cffff,(f-0.5)*2);
            if(y==unit/2 || y<2 || y==unit-1) color=ICE;
            for(int j=0;j<7;j++) if((row&(64>>j))!=0) {
                int a=x+j*s;
                if(pass==0) p.box(a-3,top+y-3,s+6,s+8,INK);
                if(pass==1) p.box(a-1,top+y,s+2,s+1,0x3c39a3);
                if(pass==2) p.box(a,top+y,s,1,color);
            }
        }
        for(int i=-unit*8/10;i<=unit*8/10;i++) {
            int r=(int)((1-Math.abs(i)/(unit*0.81))*s);
            int x=m-i/3;
            p.box(x-r-1,cy+i,2*r+3,1,0xdd255c);
            p.box(x-r,cy+i,2*r+1,1,i<0?0xffdd79:0xff8053);
        }
        p.star(m,cy,2*s,ICE);
        p.star(x0+3*s,top,5,ICE);
        p.star(m+26*s,top+unit,4,AQUA);
    }

    private void button(String text) {
        int y=g.buttonY();
        for(int i=0;i<4;i++) {
            int pad=i==0?0:i==1?2:4;
            int color=i==0?INK:i==1?0xdb652f:i==2?0xffae33:0xffd553;
            int l=m-86+pad, top=y-19+pad;
            int height=42-2*pad-(i>=2?4:0)-(i==3?13:0);
            p.box(l+4,top,2*(m-l-4),height,color);
            p.box(l,top+4,2*(m-l),height-8,color);
            p.box(l+2,top+2,2*(m-l-2),height-4,color);
        }
        p.box(m-78,y-16,156,2,0xfff1a0);
        int left=m-(text.length()*6-1)-9;
        for(int j=-6;j<=6;j++) p.box(left,y-1+j,10-Math.abs(j)*3/2,1,0x321934);
        p.center(text,m+9,y-8,2,0x321934);
    }

    private void play() {
        for(Game.Body b:g.shots) {
            int x=(int)b.x,y=(int)b.y;
            p.glow(x,y,9,0x0093ff,0.7);
            p.box(x-1,y-5,3,10,AQUA); p.box(x,y-5,1,7,ICE);
        }
        for(Game.Body b:g.foes) {
            int x=(int)b.x,y=(int)b.y;
            Art.alien(p,b.kind,x,y,b.kind==3 || w>=450?2:1,b.flash>0);
            if(b.kind==3) {
                p.box(x-30,y-24,60,3,INK);
                p.box(x-30,y-24,60*b.hp/b.max,3,PINK);
            }
        }
        for(Game.Body b:g.hazards) {
            int x=(int)b.x,y=(int)b.y;
            p.glow(x,y,11,0xff325d,0.65);
            p.box(x-2,y-3,5,7,PINK); p.box(x-1,y-2,3,5,GOLD); p.dot(x,y,ICE);
        }
        for(Game.Body b:g.drops) {
            int x=(int)b.x,y=(int)b.y,c=b.kind==0?GOLD:b.kind==1?AQUA:PINK;
            p.glow(x,y,17,c,0.62); p.box(x-6,y-6,13,13,INK); p.ring(x,y,8,c);
            p.center(b.kind==0?"T":b.kind==1?"S":"+",x,y-3,1,c);
        }
        for(Game.Body b:g.sparks)
            p.box((int)b.x,(int)b.y,b.age<9?3:2,2,blend(b.kind,INK,0.8*b.age/b.hp));
        if(g.lives>0) {
            int x=(int)g.x;
            if(g.invuln%8<5) Art.ship(p,x,g.py,w>=450?2:1,g.time,false);
            if(g.shield || g.invuln>0) p.ring(x,g.py,w>=450?24:14,g.shield?AQUA:0x658cff);
            if(g.rapid>0) p.box(x-10,g.py+(w>=450?35:19),g.rapid/24,2,GOLD);
        }
        if(g.messageTime>0) p.label(g.message,m,h*59/100,2,g.wave%3==0?GOLD:ICE);
        if(g.chain>0 && g.combo>=2) p.label("X"+g.combo,m,h-16,1,GOLD);
        p.box(0,0,w,34,0x090b25);
        p.box(0,33,w,1,0x313567);
        p.text(digits(g.score),10,10,2,ICE);
        p.center("WAVE "+g.wave,m,7,1,AQUA);
        for(int i=0;i<g.lives;i++) p.sprite(Art.HEART,Art.PALETTES[0],m-6*(g.lives-1)+12*i,23,1,false);
        p.box(w-60,11,4,13,ICE); p.box(w-53,11,4,13,ICE);
    }

    private void overlay() {
        for(int i=0;i<p.rgb.length;i++) p.rgb[i]=blend(p.rgb[i],INK,0.72);
        boolean paused=g.state==PAUSE;
        p.label(paused?"PAUSED":"GAME OVER",m,h*31/100,4,paused?AQUA:PINK);
        p.label("SCORE "+digits(g.score),m,h*44/100,2,ICE);
        p.label("BEST "+digits(g.best),m,h*51/100,1,GOLD);
        if(g.lock==0) button(paused?"RESUME":"TRY AGAIN");
    }

    private void audio() {
        int x=w-22,y=18;
        p.box(x-8,y-3,5,7,ICE);
        for(int i=0;i<6;i++) p.box(x-5+i,y-2-i,1,5+i*2,ICE);
        if(g.muted) {
            p.line(x+3,y-3,x+9,y+3,PINK); p.line(x+3,y+3,x+9,y-3,PINK);
        } else for(int j=1;j<=2;j++) for(int i=-j*3;i<=j*3;i++)
            p.box(x+j*4-i*i/(j*5),y+i,2,1,AQUA);
    }
}
