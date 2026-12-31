package rift;

import static rift.Pixels.*;

/** Symmetric pixel sprites and their palettes. */
final class Art {
    static final int[] SHIP={0,INK,0x29336c,0x4967b4,0x94bbef,ICE,0xf63357,0xff8b49,0x009bdd,AQUA};
    static final String[] FIGHTER={
        "1","51","51","541","551","541","5431","5541","55541","54431",
        "99541","89541","89431","882341   1","822541   1","225541   51",
        "335661  151","445761  141","555561  151","445541 1531","34454315521",
        "25544355421","2355435442151","23544356421451","22543666424351",
        "322466754223541","442225554213351","552132244121221","2311341221    1",
        "11 121  1","   11"
    };
    static final String[] PILOT={
        "1","51","541","551","541","9541","8941   1","8241  151","22561 141",
        "345615521","255554321","234667441","3245542351","3522411221","21121   1","1 11"
    };
    static final int[][] PALETTES={
        {0,INK,0x51204e,0xb82b5b,0xff4969,0xffac81,0xffeb70,ICE},
        {0,INK,0x352460,0x7134bb,0xb863ff,0xf5afff,AQUA,ICE},
        {0,INK,0x193e5f,0x0c8691,0x2cdeba,0xafffa7,0xff5672,ICE},
        {0,INK,0x4c2352,0xb2424f,0xff783e,0xffd95a,0xff337a,ICE}
    };
    static final String[][] ALIENS={
        {"    1","   14","11141","554431  1","4333441141","3211234431","1676123321","211123241",
         "344432141","132211 1"," 1431","  11"},
        {"1","41   1","541  41","44511431","33244321","111232431","671123541","11234431","4432221",
         "321141","21  41","1    1"},
        {"   1","   141  1","111143114","4555433421","3344424321","222232241","761112341","122223341",
         "333441131","12141  1","  131","   1"},
        {"       1","      141","111   1431","5551111541   1","4445544431  151","334443334111541",
         "2323332245543321","1112232134344321","6711123122243321","7671123411122421","666123344411231",
         "111233221341141","223444311241 1","444321541 1","33211 141","11     1"}
    };
    static final String[] CUP={"55555","444 4","444 4","44444","344"," 3"," 3","444"};
    static final String[] HEART={" 411","45441","44441","44441","3431","331","21","1"};

    static void ship(Pixels p,int x,int y,int s,int t,boolean big) {
        int tail=y+(big?12:6)*s;
        p.glow(x,tail,15*s,0x009aff,0.62);
        for(int i=-1;i<=1;i++) {
            int cx=x+i*(big?4:3)*s;
            int len=(i==0?9:5)+t/3%3;
            for(int j=0;j<len;j++) {
                int r=(int)((len-j)*s*1.6/len);
                p.box(cx-r,tail+j*s,r*2+1,s,j<len/2?AQUA:0x2386ff);
                if(j<len*0.7) p.box(cx-r/2,tail+j*s,r+1,s,ICE);
            }
        }
        p.sprite(big?FIGHTER:PILOT,SHIP,x,y,s,false);
    }

    static void alien(Pixels p,int kind,int x,int y,int scale,boolean flash) {
        p.sprite(ALIENS[kind],PALETTES[kind],x,y,scale,flash);
    }
}
