package rift;

import java.util.Random;
import static rift.Pixels.*;

/** Bake the expensive parts of the landscape once, then animate stars above it. */
final class Sky {
    private final int w,h;
    private final int[] sky,night;
    private final int[] xs=new int[175],ys=new int[175];
    private final Random rng=new Random(1412);
    private static final int[] CLOUD={0x080b26,0x0e123a,0x17184e,0x26206a,0x392478,0x572882,
            0x83358c,0xb7479d,0xea69ab,0xff9eaf,0xffd6af};

    Sky(int w,int h) {
        this.w=w; this.h=h;
        Pixels p=new Pixels(w,h);
        sky=p.rgb; night=new int[sky.length];
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
            double u=x/(double)w,v=y/(double)h;
            double dust=noise(x,y,64)*0.42+noise(x,y,32)*0.25+noise(x,y,16)*0.18
                        +noise(x,y,8)*0.1+noise(x,y,3)*0.05;
            double band=Math.max(0,1-Math.abs(v+u*0.48-0.73+(dust-0.5)*0.65)*3.8);
            double light=Math.max(0,(v-0.56)*3.6);
            double f=0.5+dust*1.7+band*band*(1+dust*6)+light*(6.5+dust*3);
            int c=CLOUD[Math.max(0,Math.min(10,(int)(f+rng.nextDouble()*0.18)))];
            if(rng.nextDouble()<0.007) c=blend(c,ICE,rng.nextDouble()*0.7);
            p.dot(x,y,c);
        }
        int r=Math.min(w/7,h/6);
        planet(p,w/10,h*43/100,r,true);
        planet(p,w*86/100,h*21/100,r*2/5,false);
        for(int i=0;i<55;i++) {
            int x=rng.nextInt(w), y=(int)(h*(0.68+rng.nextDouble()*0.18));
            p.box(x,y,5+rng.nextInt(50),1,blend(sky[y*w+x],0xffc9be,0.32));
        }
        for(int i=0;i<4;i++) ridge(p,i);
        for(int i=0;i<sky.length;i++)
            night[i]=blend(sky[i],0x04061e,0.60);
        for(int i=0;i<xs.length;i++) {xs[i]=rng.nextInt(w);ys[i]=rng.nextInt(h);}
    }

    private static double hash(int a,int b) {
        int n=a*375593+b*854413;
        n=(n^(n>>>13))*1274126177;
        return ((n^(n>>>16))&65535)/65535.;
    }
    private static double noise(int x,int y,int size) {
        int a=x/size,b=y/size;
        double u=(x%size)/(double)size,v=(y%size)/(double)size;
        return (hash(a,b)*(1-u)+hash(a+1,b)*u)*(1-v)
             + (hash(a,b+1)*(1-u)+hash(a+1,b+1)*u)*v;
    }

    private void planet(Pixels p,int cx,int cy,int r,boolean rings) {
        int rim=rings?0x6ffaff:0xffc3b0;
        p.glow(cx,cy,r*2,rim,0.46);
        for(int y=-2*r;y<=2*r;y++) for(int x=-2*r;x<=2*r;x++) {
            double dx=x/(double)r,dy=y/(double)r,q=dx*dx+dy*dy;
            double u=dx*0.94-dy*0.34,v=dy*0.94+dx*0.34;
            double d=Math.sqrt(u*u+v*v*18);
            int c=-1;
            if(q<=1) {
                double z=Math.sqrt(1-q);
                double cloud=noise(x+2*r,(int)((v+2+0.24*z)*r*5),9);
                double f=dx*0.48-dy*0.75-z*0.24+cloud*0.34;
                int[] palette=rings?OCEAN:MOON;
                c=palette[Math.min(7,Math.max(0,(int)((f+0.5)*5)))];
                if(q>1-3.0/r) c=blend(c,rim,Math.max(0,f+0.3));
            }
            if(rings && (v>0 || q>1) && d>1.21 && d<1.93) {
                int k=(int)(d*70);
                if(d<1.59 || (d>1.65 && d<1.83) || k==133)
                    c=blend(0x4a4ca1,0xa6fbff,(k%6)*0.1+(v>0?0.45:0.04));
            }
            if(c>=0) p.dot(cx+x,cy+y,c);
        }
    }
    private static final int[] OCEAN={0x17123d,0x211852,0x302175,0x363697,0x3563bb,0x238ed0,0x30cddd,0x95f9fc};
    private static final int[] MOON={0x261750,0x39226a,0x502678,0x773080,0xb54b8b,0xe75a87,0xfe866f,0xffb28e};

    private void ridge(Pixels p,int layer) {
        int[] base={0x9d468c,0x53286d,0x271948,0x0a0b26};
        int[] edge={0xff9ba5,0xd66093,0x933881,0x46206a};
        for(int x=0;x<w;x++) {
            double side=Math.abs(2.*x/w-1);
            double a=noise(x,layer*331+128,39),b=noise(x,layer*431,12);
            int y=(int)(h*(0.88+0.052*layer-0.1*a-0.05*b-0.022*noise(x,layer*71,4)
                    -side*side*(0.08+layer*0.06)*(0.5+a)));
            int lip=(int)(1+(a+b)*2);
            p.box(x,y,1,h-y,base[layer]);
            p.box(x,y,1,lip,edge[layer]);
            for(int i=lip;i<lip+21;i++) {
                if(noise(x+i,layer*67,9)>0.56+i*0.016)
                    p.dot(x,y+i,blend(base[layer],edge[layer],0.52));
            }
        }
    }

    void paint(Pixels p,int t,boolean title) {
        System.arraycopy(title?sky:night,0,p.rgb,0,sky.length);
        for(int i=0;i<xs.length;i++) {
            int x=xs[i],y=(ys[i]+t*(1+i%3)/(title?18:6))%h;
            if(title && y>h*0.76) continue;
            int a=(t+i*89)%160;
            if(i%18==0 && a<65) p.star(x,y,1+Math.min(a,65-a)/8,0x96cefc);
            else p.dot(x,y,i%4==0?0xb1c6ff:0x656ba6);
        }
        if(title) for(int i=0;i<6;i++) {
            int k=(t+i*93)%240;
            int x=xs[i]+65-k*2,y=ys[i]%(h/2)+k;
            if(k>120) continue;
            for(int j=0;j<44;j++) p.dot(x+j,y-j/2,blend(ICE,0x713d9d,j/44.));
            p.star(x,y,2,0xffb9ca);
        }
    }
}
