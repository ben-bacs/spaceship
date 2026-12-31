package rift;

import org.teavm.jso.*;

/** Browser I/O only. TeaVM compiles the simulation, renderer and PCM synth unchanged. */
public final class Browser {
    @JSFunctor interface Input extends JSObject { void send(int code,int x,int y); }
    @JSFunctor interface Frame extends JSObject { void draw(double ms); }

    private final Game game;
    private final View view;
    private double last,acc;

    Browser(int width,int height) {
        game=new Game(width,height,load(),id->play(id,Audio.FX[id],Audio.RATE),Browser::save);
        view=new View(game);
        attach(width,height,this::input,this::frame);
    }

    private void input(int code,int x,int y) {
        switch(code) {
            case 1,2 -> game.pointer(x,y,code==1);
            case 3 -> game.left=x!=0;
            case 4 -> game.right=x!=0;
            case 5 -> game.action();
            case 6 -> game.toggleSound();
            case 7 -> game.pause();
            case 8 -> {
                if(game.state==Game.State.PAUSE || game.state==Game.State.PLAY) game.action();
            }
        }
    }

    private void frame(double ms) {
        acc+=Math.min(5,(ms-last)*0.06);
        last=ms;
        while(acc>=1) { game.tick(); acc--; }
        view.draw();
        blit(view.p.rgb);
    }

    @JSBody(script="return window.innerWidth/window.innerHeight;")
    private static native double ratio();

    @JSBody(script="try{return +localStorage.getItem('star-rift.best')||0;}catch(e){return 0;}")
    private static native int load();

    @JSBody(params="score",script="try{localStorage.setItem('star-rift.best',String(score));}catch(e){}")
    private static native void save(int score);

    @JSBody(params={"id","fx","rate"},script="""
        var a=window.riftSound;
        if(!a || a.state!=='running')return;
        var b=window.riftBuffers[id];
        if(!b) {
          b=a.createBuffer(1,fx.length,rate);
          b.getChannelData(0).set(fx);
          window.riftBuffers[id]=b;
        }
        var src=a.createBufferSource();
        src.buffer=b; src.connect(a.destination); src.start();
        """)
    private static native void play(int id,@JSByRef float[] fx,int rate);

    @JSBody(params="rgb",script="""
        var dest=window.riftPixels;
        for(var i=0;i<rgb.length;i++){
            var c=rgb[i];
            dest[i]=0xff000000 | (c&255)<<16 | (c&65280) | c>>>16;
        }
        window.riftCtx.putImageData(window.riftImage,0,0);
        """)
    private static native void blit(@JSByRef int[] rgb);

    @JSBody(params={"w","h","send","draw"},script="""
        var canvas=document.querySelector('canvas');
        canvas.width=w; canvas.height=h;
        function fit() {
          var s=Math.min(window.innerWidth/w,window.innerHeight/h);
          canvas.style.width=Math.floor(s*w)+"px";
          canvas.style.height=Math.floor(s*h)+"px";
        }
        window.addEventListener("resize",fit);fit();
        var ctx=window.riftCtx=canvas.getContext('2d',{alpha:false});
        window.riftImage=ctx.createImageData(w,h);
        window.riftPixels=new Uint32Array(window.riftImage.data.buffer);
        window.riftBuffers=[];
        function unlock(){
          try {
            if(!window.riftSound) window.riftSound=new (window.AudioContext||window.webkitAudioContext)();
            if(window.riftSound.state==='suspended') window.riftSound.resume();
          } catch(e){}
        }
        var drag=null;
        function point(e,code) {
          var r=canvas.getBoundingClientRect();
          send(code,Math.floor((e.clientX-r.left)*w/r.width),Math.floor((e.clientY-r.top)*h/r.height));
        }
        canvas.onpointerdown=function(e) {
          if(drag!==null)return;
          unlock(); drag=e.pointerId; canvas.setPointerCapture(drag); point(e,1);
        };
        canvas.onpointermove=function(e){if(e.pointerId===drag)point(e,2);};
        canvas.onlostpointercapture=canvas.onpointercancel=canvas.onpointerup=function(e){
          if(e.pointerId===drag)drag=null;
        };
        var codes={ArrowLeft:3,KeyA:3,ArrowRight:4,KeyD:4,Enter:5,Space:5,KeyM:6,KeyP:8,Escape:8};
        window.onkeydown=window.onkeyup=function(e){
          var code=codes[e.code],down=e.type==='keydown';
          if(!code || e.ctrlKey || e.metaKey || e.altKey)return;
          e.preventDefault();
          if(e.repeat || (!down && code>4))return;
          if(down)unlock();
          send(code,down?1:0,0);
        };
        window.onblur=function(){drag=null;send(7,0,0);};
        document.onvisibilitychange=function(){if(document.hidden)window.onblur();};
        function animate(t){draw(t); requestAnimationFrame(animate);}
        requestAnimationFrame(animate);
        """)
    private static native void attach(int width,int height,Input send,Frame draw);

    public static void main(String[] args) {
        double aspect=ratio();
        int w=(int)Math.max(288,Math.min(640,384*aspect));
        int h=(int)Math.max(384,Math.min(600,w/aspect));
        new Browser(w,h);
    }
}
