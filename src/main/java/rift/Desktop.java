package rift;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.util.prefs.Preferences;
import javax.sound.sampled.*;
import javax.swing.*;

public final class Desktop extends JPanel {
    private static final int W=640,H=384;
    private final Clip[] clips=new Clip[6];
    private final Preferences prefs=Preferences.userNodeForPackage(Desktop.class);
    private final Game game=new Game(W,H,prefs.getInt("best",0),this::sound,v->prefs.putInt("best",v));
    private final View view=new View(game);
    private final BufferedImage frame=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
    private long clock=System.nanoTime();
    private double elapsed;

    private Desktop() {
        setBackground(new Color(Pixels.INK));
        setPreferredSize(new Dimension(1100,660));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            final boolean[] held=new boolean[256];
            public void keyPressed(KeyEvent e) {
                int k=e.getKeyCode();
                if(k>=held.length || held[k]) return;
                held[k]=true;
                switch(k) {
                    case KeyEvent.VK_A,KeyEvent.VK_LEFT -> game.left=true;
                    case KeyEvent.VK_D,KeyEvent.VK_RIGHT -> game.right=true;
                    case KeyEvent.VK_ENTER,KeyEvent.VK_SPACE -> game.action();
                    case KeyEvent.VK_ESCAPE,KeyEvent.VK_P -> {
                        if(game.state==Game.State.PAUSE || game.state==Game.State.PLAY) game.action();
                    }
                    case KeyEvent.VK_M -> game.toggleSound();
                }
            }
            public void keyReleased(KeyEvent e) {
                int k=e.getKeyCode();
                if(k<held.length) held[k]=false;
                if(k==KeyEvent.VK_LEFT || k==KeyEvent.VK_A) game.left=false;
                if(k==KeyEvent.VK_RIGHT || k==KeyEvent.VK_D) game.right=false;
            }
        });
        MouseAdapter mouse=new MouseAdapter() {
            void point(MouseEvent e,boolean down) {
                double s=scale();
                int x=(int)((e.getX()-getWidth()/2.)/s+W/2);
                int y=(int)((e.getY()-getHeight()/2.)/s+H/2);
                if(!down || (y>=0 && y<H && x>=0 && x<W)) game.pointer(x,y,down);
            }
            public void mousePressed(MouseEvent e) {requestFocusInWindow();point(e,true);}
            public void mouseDragged(MouseEvent e) {point(e,false);}
        };
        addMouseListener(mouse); addMouseMotionListener(mouse);
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {game.pause();}
        });
        new Timer(16,e->{
            long now=System.nanoTime();
            elapsed+=Math.min(5,(now-clock)*60.0/1e9); clock=now;
            while(elapsed>=1) {game.tick();elapsed--;}
            repaint();
        }).start();
    }

    private void sound(int id) {
        Clip clip=clips[id];
        if(clip!=null) {
            clip.stop(); clip.setFramePosition(0); clip.start();
        }
    }

    private void prepareAudio() {
        for(int i=0;i<clips.length;i++) {
            float[] fx=Audio.FX[i];
            byte[] data=new byte[fx.length*2];
            for(int j=0;j<fx.length;j++) {
                int a=(int)(fx[j]*32767);
                data[j*2]=(byte)a; data[j*2+1]=(byte)(a>>8);
            }
            try {
                Clip clip=AudioSystem.getClip();
                clip.open(new AudioFormat(Audio.RATE,16,1,true,false),data,0,data.length);
                int id=i;
                SwingUtilities.invokeLater(()->clips[id]=clip);
            } catch(LineUnavailableException | IllegalArgumentException | SecurityException ignored) {
                return; // Audio devices are optional.
            }
        }
    }

    private double scale() { return Math.min(getWidth()/(double)W,getHeight()/(double)H); }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        view.draw();
        int[] dest=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
        System.arraycopy(view.p.rgb,0,dest,0,dest.length);
        Graphics2D g=(Graphics2D)graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int w=(int)(scale()*W),h=(int)(scale()*H);
        g.drawImage(frame,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            JFrame window=new JFrame("Star Rift");
            Desktop game=new Desktop();
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(game);
            window.pack(); window.setMinimumSize(new Dimension(480,320));
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            game.requestFocusInWindow();
            new Thread(game::prepareAudio,"Effects").start();
        });
    }
}
