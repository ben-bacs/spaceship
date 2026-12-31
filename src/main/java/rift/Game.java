package rift;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.IntConsumer;

/** Fixed 60 Hz simulation. All positions are independent of device pixel density. */
final class Game {
    enum State { TITLE, PLAY, PAUSE, OVER }
    static final int FIRE=0,POP=1,HURT=2,BONUS=3,START=4,BOOM=5;
    static class Body {
        double x,y,vx,vy;
        int kind,hp,max,age,flash;
        Body(double x,double y,double vx,double vy,int kind) {
            this.x=x; this.y=y; this.vx=vx; this.vy=vy; this.kind=kind;
        }
        void move() { x+=vx; y+=vy; age++; }
    }

    final int w,h,py;
    final ArrayList<Body> foes=new ArrayList<>(),shots=new ArrayList<>(),drops=new ArrayList<>(),
                          sparks=new ArrayList<>(),hazards=new ArrayList<>();
    final Random rng=new Random();
    final IntConsumer speaker,save;
    State state=State.TITLE;
    double x,target;
    boolean left,right,muted,shield;
    int time,wave,score,best,lives,invuln,rapid,chain,combo,next,gun,age,kills,lock;
    int messageTime;
    String message="";

    Game(int w,int h,int best,IntConsumer speaker,IntConsumer save) {
        this.w=w; this.h=h; this.best=best; this.speaker=speaker; this.save=save;
        py=h-48;
        target=x=w/2.;
    }

    void sound(int n) { if(!muted) speaker.accept(n); }
    void toggleSound() { muted=!muted; sound(BONUS); }
    void pause() {
        left=right=false; target=x;
        if(state==State.PLAY) state=State.PAUSE;
    }
    void action() {
        if(lock>0) return;
        if(state==State.PAUSE) { state=State.PLAY; return; }
        if(state==State.PLAY) { pause(); return; }
        state=State.PLAY;
        lives=3; score=wave=invuln=rapid=chain=combo=age=gun=kills=messageTime=0;
        shield=left=right=false;
        target=x=w/2.;
        shots.clear(); foes.clear(); hazards.clear(); sparks.clear(); drops.clear();
        newWave();
        sound(START);
    }

    int buttonY() { return state==State.TITLE?h*76/100:h*61/100; }
    void pointer(int px,int y,boolean down) {
        if(down && y<40 && px>w-41) { toggleSound(); return; }
        if(state!=State.PLAY) {
            if(down && Math.abs(px-w/2)<92 && Math.abs(y-buttonY())<24) action();
        } else if(down && y<40 && px>w-78) pause();
        else target=px;
    }

    void say(String s) { message=s; messageTime=77; }
    void newWave() {
        wave++; next=0; age=0;
        if(wave%3==0) {
            Body boss=new Body(w/2.,-20,0,0,3);
            boss.hp=boss.max=32+wave*4;
            foes.add(boss);
            say("DREADNOUGHT");
            sound(BOOM);
            return;
        }
        say("WAVE "+wave);
        int cols=Math.min(9,w/48),rows=wave<2?3:4;
        for(int row=0;row<rows;row++) for(int i=0;i<cols;i++) {
            int type=row==rows-1?0:(row+wave-1)%3;
            double lane=(i+0.5)*w/cols;
            Body b=new Body(lane,-14-29*row-5*Math.abs(i-cols/2),lane,row,type);
            b.hp=b.max=type==0?1:2;
            foes.add(b);
        }
    }

    void tick() {
        if(state==State.PAUSE) return;
        time++;
        if(lock>0) lock--;
        for(int i=sparks.size()-1;i>=0;i--) {
            Body b=sparks.get(i); b.move(); b.vx*=0.93; b.vy*=0.93;
            if(b.age>b.hp) sparks.remove(i);
        }
        if(state!=State.PLAY) return;
        age++;
        if(messageTime>0) messageTime--;
        if(invuln>0) invuln--;
        if(rapid>0) rapid--;
        if(chain>0 && --chain==0) combo=0;
        if(left||right) target=x+((right?1:0)-(left?1:0))*4.2;
        x=Math.max(w>=450?20:12,Math.min(w-(w>=450?20:12),x+Math.max(-10,Math.min(10,target-x))));
        if(--gun<=0) {
            gun=rapid>0?6:9;
            shots.add(new Body(x,py-(w>=450?18:10),0,-6,0));
            if(rapid>0) for(int s=-1;s<=1;s+=2) shots.add(new Body(x+s*5,py-4,s*1.15,-5.8,1));
            sound(FIRE);
        }
        moveEnemies();
        if(state!=State.PLAY) return;
        for(int i=shots.size()-1;i>=0;i--) {
            Body b=shots.get(i); b.move();
            if(b.y<25 || b.x<0 || b.x>w) {shots.remove(i);continue;}
            for(int j=foes.size()-1;j>=0;j--) {
                Body e=foes.get(j);
                if(e.y<28 || Math.abs(b.x-e.x)>(e.kind==3?30:w>=450?17:10) ||
                    Math.abs(b.y-e.y)>(e.kind==3?17:w>=450?13:9)) continue;
                shots.remove(i); e.flash=4;
                if(--e.hp==0) destroy(j);
                else burst(b.x,b.y,4,Pixels.AQUA);
                break;
            }
        }
        for(int i=hazards.size()-1;i>=0;i--) {
            Body b=hazards.get(i); b.move();
            if(Math.abs(b.x-x)<7 && Math.abs(b.y-py)<7) {
                hazards.remove(i); hurt();
                if(state==State.OVER) return;
            } else if(b.y>h+5 || b.x<0 || b.x>w) hazards.remove(i);
        }
        for(int i=drops.size()-1;i>=0;i--) {
            Body b=drops.get(i); b.move();
            if(Math.abs(b.x-x)<18 && Math.abs(b.y-py)<14) {
                if(b.kind==0) { rapid=480; say("TRIPLE FIRE"); }
                if(b.kind==1) { shield=true; say("SHIELD UP"); }
                if(b.kind==2) { lives=Math.min(5,lives+1); say("EXTRA LIFE"); }
                sound(BONUS); burst(x,py,18,Pixels.GOLD); drops.remove(i);
            } else if(b.y>h) drops.remove(i);
        }
        if(foes.isEmpty() && ++next>=105) newWave();
    }

    private void moveEnemies() {
        double speed=Math.min(0.48,0.15+wave*0.024);
        for(int i=foes.size()-1;i>=0;i--) {
            Body e=foes.get(i);
            if(e.flash>0) e.flash--;
            e.age++;
            if(e.kind==3) {
                e.x=w/2.+(w/2.-45)*Math.sin(age*0.018);
                e.y=Math.min(87+13*Math.sin(age*0.045),e.y+1.4);
                if(age>90 && age%Math.max(34,62-wave)==0) {
                    for(int j=-2;j<=2;j++) hazards.add(new Body(e.x,e.y+10,j*0.88,2.1-0.11*Math.abs(j),1));
                }
                if(age>110 && age%78==0) aim(e);
                continue;
            }
            e.x=e.vx+Math.sin(age*0.036+e.vy*0.8)*16;
            e.y+=age<106?1.6:speed;
            if(e.y>py+15 || (Math.abs(x-e.x)<14 && Math.abs(py-e.y)<11)) {
                foes.remove(i); burst(e.x,e.y,20,Pixels.PINK); hurt();
                if(state==State.OVER) return;
            }
        }
        if(wave%3!=0 && !foes.isEmpty() && age>100 && age%Math.max(25,65-wave*4)==0) {
            Body e=foes.get(rng.nextInt(foes.size()));
            if(e.y>33 && e.y<py-55) aim(e);
        }
    }

    private void aim(Body e) {
        double dy=2.1+Math.min(1.3,wave*0.12);
        double vx=Math.max(-1.9,Math.min(1.9,(x-e.x)*dy/(py-e.y)));
        hazards.add(new Body(e.x,e.y+6,vx,dy,0));
    }

    private void destroy(int index) {
        Body e=foes.remove(index);
        combo=Math.min(5,combo+1); chain=90;
        boolean boss=e.kind==3;
        score+=(boss?1500:100+50*e.kind)*combo;
        if(score>best) { best=score; save.accept(best); }
        burst(e.x,e.y,boss?95:19,Art.PALETTES[e.kind][4]);
        sound(boss?BOOM:POP);
        kills++;
        if(boss || kills%7==3) drops.add(new Body(e.x,e.y,0,1.55,boss?2:(kills/7)%2));
        if(foes.isEmpty()) { hazards.clear(); say("WAVE CLEAR"); }
    }

    void hurt() {
        if(invuln>0) return;
        invuln=95; combo=chain=0;
        sound(HURT); burst(x,py,34,Pixels.GOLD);
        if(shield) {shield=false;return;}
        if(--lives>0) return;
        sound(BOOM); state=State.OVER; lock=38; left=right=false;
    }

    void burst(double x,double y,int count,int color) {
        for(int i=0;i<count;i++) {
            double angle=rng.nextDouble()*6.283, speed=0.5+rng.nextDouble()*(count>50?6:3.4);
            Body b=new Body(x,y,Math.cos(angle)*speed,Math.sin(angle)*speed,i%4==0?Pixels.ICE:color);
            b.hp=9+rng.nextInt(18); sparks.add(b);
        }
    }
}
