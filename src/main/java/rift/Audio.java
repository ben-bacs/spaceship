package rift;

/** Short synthesized effects, shared by Java Sound and Web Audio. */
final class Audio {
    static final int RATE=22050;
    static final float[][] FX={
        effect(0.085,1150,180,0.00,0.06),
        effect(0.145,390,57,0.42,0.22),
        effect(0.30,210,32,0.63,0.32),
        effect(0.22,500,1680,0.02,0.15),
        effect(0.43,124,860,0.12,0.18),
        effect(0.60,116,26,0.80,0.34)
    };

    static float[] effect(double seconds,double from,double to,double noise,double volume) {
        float[] samples=new float[(int)(seconds*RATE)];
        double phase=0,filter=0;
        int seed=42;
        for(int i=0;i<samples.length;i++) {
            double f=i/(double)samples.length;
            phase+=6.283185*(from+(to-from)*f)/RATE;
            seed=seed*1664525+1013904223;
            filter=filter*0.72+seed/2147483648.*0.28;
            double wave=Math.sin(phase)*0.8+Math.sin(phase*2)*0.2;
            samples[i]=(float)(((1-noise)*wave+noise*filter*2)*volume*(1-f)*Math.min(1,i/40.));
        }
        return samples;
    }
}
