package rift;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GameTest {
    int stored;
    Game fresh(int width) {
        Game game=new Game(width,width==288?560:384,0,id->{},n->stored=n);
        game.rng.setSeed(42);
        game.action();
        return game;
    }

    @Test void dragAndPause() {
        Game g=fresh(640);
        g.pointer(50,300,true);
        for(int t=0;t<40;t++) g.tick();
        assertEquals(50,g.x);
        g.pointer(800,300,false);
        for(int t=0;t<80;t++) g.tick();
        assertEquals(620,g.x);
        g.pause();
        int time=g.time;
        g.tick();
        assertEquals(time,g.time);
        g.action(); g.left=true; g.tick();
        assertTrue(g.x<620);
    }

    @Test void automaticFirePersistsBest() {
        Game g=fresh(640);
        for(int i=0;i<200;i++) g.tick();
        assertTrue(g.score>0);
        assertEquals(g.score,stored);
        assertEquals(g.score,g.best);
    }

    @Test void shieldDamageAndRetry() {
        Game g=fresh(288);
        g.drops.add(new Game.Body(g.x,g.py,0,0,1));
        g.tick();
        assertTrue(g.shield);
        g.hurt(); g.hurt();
        assertEquals(3,g.lives);
        assertFalse(g.shield);
        for(int i=0;i<3;i++) {g.invuln=0;g.hurt();}
        assertEquals(Game.State.OVER,g.state);
        for(int t=0;t<40;t++) g.tick();
        g.action();
        assertEquals(Game.State.PLAY,g.state);
        assertEquals(1,g.wave);
        assertEquals(3,g.lives);
    }

    @Test void tripleFireExpires() {
        Game g=fresh(288);
        g.drops.add(new Game.Body(g.x,g.py,0,0,0));
        g.tick();
        g.shots.clear(); g.gun=0; g.tick();
        assertEquals(3,g.shots.size());
        g.rapid=1; g.shots.clear(); g.gun=0; g.tick();
        assertEquals(1,g.shots.size());
    }

    @Test void bossFiresAndCanBeDestroyed() {
        Game g=fresh(640);
        g.foes.clear(); g.wave=2; g.newWave();
        Game.Body boss=g.foes.get(0);
        assertEquals(3,boss.kind);
        for(int t=0;t<127;t++) g.tick();
        assertFalse(g.hazards.isEmpty());
        boss.hp=1;
        g.shots.add(new Game.Body(boss.x,boss.y,0,0,0));
        g.tick();
        assertTrue(g.foes.isEmpty());
        assertTrue(g.hazards.isEmpty());
        for(int t=0;t<105;t++) g.tick();
        assertEquals(4,g.wave);
    }

    @Test void bothScreenSizesRenderEveryState() {
        for(int width:new int[]{288,640}) {
            Game g=fresh(width);
            View v=new View(g);
            for(Game.State s:Game.State.values()) {
                g.state=s; v.draw();
                assertEquals(width*g.h,v.p.rgb.length);
            }
        }
    }

    @Test void unpilotedShipLoses() {
        Game g=fresh(640);
        for(int t=0;t<4500;t++) g.tick();
        assertEquals(Game.State.OVER,g.state);
    }
}
