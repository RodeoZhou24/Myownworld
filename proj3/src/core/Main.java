package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import edu.princeton.cs.algs4.StdDraw;
import java.util.HashMap;

import java.awt.*;
import java.io.*;
import java.util.Scanner;
import javax.sound.sampled.*;

public class Main {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 40;
    private static HashMap<String, TETile[][]> dungeonMap = new HashMap<>();
    private static boolean inDungeon = false;
    
    private static Clip bgClip;
    private static Clip dungeonClip;
    private static boolean musicOn = true;
    private static float vol = 0.5f;

    private static class SavedState {
        long seed;
        String history;
        
        SavedState(long seed, String history) {
            this.seed = seed;
            this.history = history;
        }
    }

    public static void main(String[] args) {
        initDraw();
        initMusic();
        playmusic();
        MainMenu();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);
                if (c == 'n') {
                    long seed = getSeed();
                    startGame(seed);
                    break;
                } else if (c == 'l') {
                    SavedState saved = load();
                    if (saved != null) {
                        startLoadedGame(saved);
                        break;
                    }
                } else if (c == 'q') {
                    System.exit(0);
                } else if (c == 'm') {
                    musicOnOff();
                    MainMenu();
                }
            }
        }
    }

    private static void initDraw() {
        StdDraw.setCanvasSize(WIDTH * 16, HEIGHT * 16);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.enableDoubleBuffering();
    }

    private static void MainMenu() {
        StdDraw.clear(new Color(255, 150, 147));

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(new Font("Comic Sans MS", Font.BOLD, 38));
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.75, "CS61B: BYOW");

        StdDraw.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.55, "(N) New Game");

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.45, "(L) Load Game");

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.35, "(Q) Quit");

        StdDraw.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        StdDraw.setPenColor(new Color(200, 200, 200));
        String musicStatus = musicOn ? "Music: ON (Press M to toggle)" : "Music: OFF (Press M to toggle)";
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.2, musicStatus);

        StdDraw.show();
    }

    private static long getSeed() {
        String seedStr = "";
        SeedScreen(seedStr);

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 's' || c == 'S') {
                    break;
                }
                if (Character.isDigit(c)) {
                    seedStr += c;
                    SeedScreen(seedStr);
                }
            }
        }

        return Long.parseLong(seedStr);
    }

    private static void SeedScreen(String current) {
        StdDraw.clear(new Color(255, 150, 147));

        StdDraw.setFont(new Font("Comic Sans MS", Font.BOLD, 30));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.65, "Enter Seed:");

        StdDraw.setFont(new Font("Monaco", Font.PLAIN, 25));
        StdDraw.setPenColor(new Color(255, 250, 100));
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.55, current);

        StdDraw.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.4, "(Press S to start)");

        StdDraw.show();
    }

    private static void startGame(long seed) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT, seed);
        world.generateWorld();
        TETile[][] tiles = world.getTiles();

        int[] start = world.getAvatar();
        int ax = start[0];
        int ay = start[1];

        renderAvatar(tiles, ax, ay);

        StringBuilder history = new StringBuilder();
        boolean waitingForQ = false;

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                
                if (waitingForQ) {
                    if (c == 'Q' || c == 'q') {
                        SaveQuit(seed, history.toString());
                    }
                    waitingForQ = false;
                    continue;
                }
                
                if (c == ':') {
                    waitingForQ = true;
                    continue;
                }
                
                if (c == 'M' || c == 'm') {
                    musicOnOff();
                    continue;
                }
                
                c = Character.toLowerCase(c);
                int newX = ax;
                int newY = ay;
                if (c == 'w') {
                    newY += 1;
                    history.append(c);
                }
                if (c == 's') {
                    newY -= 1;
                    history.append(c);
                }
                if (c == 'a') {
                    newX -= 1;
                    history.append(c);
                }
                if (c == 'd') {
                    newX += 1;
                    history.append(c);
                }
                if (isInBounds(newX, newY) && Walkplace(tiles, newX, newY)) {
                    ax = newX;
                    ay = newY;
                }
                if (tiles[ax][ay] == Tileset.LADDER) {
                    ladderScreen();
                    int[] returnPos = enterDungeon(seed, ax, ay);
                    ax = returnPos[0];
                    ay = returnPos[1];
                    backtolife();
                }
            }
            renderAvatar(tiles, ax, ay);
            StdDraw.pause(1);
        }
    }

    private static int[] enterDungeon(long seed, int ladderX, int ladderY) {
        inDungeon = true;
        getindreamland();
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        String key = ladderX + "," + ladderY;
        TETile[][] dungeon;
        if (dungeonMap.containsKey(key)) {
            dungeon = dungeonMap.get(key);
        } else {
            dungeon = WorldGenerator.genDungeon(seed, ladderX, ladderY, WIDTH, HEIGHT);
            dungeonMap.put(key, dungeon);
        }

        int ladderXInDungeon = -1;
        int ladderYInDungeon = -1;
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (dungeon[x][y] == Tileset.LADDER) {
                    ladderXInDungeon = x;
                    ladderYInDungeon = y;
                    break;
                }
            }
            if (ladderXInDungeon != -1) break;
        }

        int ax = ladderXInDungeon;
        int ay = ladderYInDungeon;
        int[][] dirs = {{0,1},{0,-1},{1,0},{-1,0}};
        for (int[] dir : dirs) {
            int nx = ladderXInDungeon + dir[0];
            int ny = ladderYInDungeon + dir[1];
            if (isInBounds(nx, ny) && Walkplace(dungeon, nx, ny)) {
                ax = nx;
                ay = ny;
                break;
            }
        }

        while (true) {
            renderAvatar(dungeon, ax, ay);
            StdDraw.pause(1);

            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                
                if (c == 'M' || c == 'm') {
                    musicOnOff();
                    continue;
                }
                
                c = Character.toLowerCase(c);

                int newX = ax, newY = ay;
                if (c == 'w') newY += 1;
                if (c == 's') newY -= 1;
                if (c == 'a') newX -= 1;
                if (c == 'd') newX += 1;

                if (isInBounds(newX, newY) && Walkplace(dungeon, newX, newY)) {
                    ax = newX;
                    ay = newY;
                }

                if (dungeon[ax][ay] == Tileset.LADDER) {
                    inDungeon = false;
                    return new int[]{ladderX, ladderY};
                }
            }
        }
    }

    private static void ladderScreen() {
        StdDraw.clear(new Color(255, 150, 147));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(new Font("Comic Sans MS", Font.BOLD, 32));
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.65, "You found a mysterious ladder!");

        StdDraw.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        StdDraw.text(WIDTH / 2.0, HEIGHT * 0.55, "Press any key to descend...");

        StdDraw.show();

        while (!StdDraw.hasNextKeyTyped()) {
            StdDraw.pause(10);
        }
        StdDraw.nextKeyTyped();
    }

    private static void startLoadedGame(SavedState saved) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT, saved.seed);
        world.generateWorld();
        TETile[][] tiles = world.getTiles();

        int[] start = world.getAvatar();
        int ax = start[0];
        int ay = start[1];

        replay(world, saved.history);
        tiles = world.getTiles();

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (tiles[x][y] == Tileset.AVATAR) {
                    ax = x;
                    ay = y;
                    tiles[x][y] = Tileset.FIELD;
                    break;
                }
            }
        }

        renderAvatar(tiles, ax, ay);

        StringBuilder history = new StringBuilder(saved.history);
        boolean waitingForQ = false;

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                
                if (waitingForQ) {
                    if (c == 'Q' || c == 'q') {
                        SaveQuit(saved.seed, history.toString());
                    }
                    waitingForQ = false;
                    continue;
                }
                
                if (c == ':') {
                    waitingForQ = true;
                    continue;
                }
                
                if (c == 'M' || c == 'm') {
                    musicOnOff();
                    continue;
                }
                
                c = Character.toLowerCase(c);
                int newX = ax;
                int newY = ay;
                if (c == 'w') {
                    newY += 1;
                    history.append(c);
                }
                if (c == 's') {
                    newY -= 1;
                    history.append(c);
                }
                if (c == 'a') {
                    newX -= 1;
                    history.append(c);
                }
                if (c == 'd') {
                    newX += 1;
                    history.append(c);
                }
                if (isInBounds(newX, newY) && Walkplace(tiles, newX, newY)) {
                    ax = newX;
                    ay = newY;
                }
            }
            renderAvatar(tiles, ax, ay);
            StdDraw.pause(1);
        }
    }

    private static void replay(World world, String history) {
        int[] pos = world.getAvatar();
        int ax = pos[0];
        int ay = pos[1];
        TETile[][] tiles = world.getTiles();

        for (char c : history.toCharArray()) {
            int newX = ax;
            int newY = ay;
            if (c == 'w') newY += 1;
            if (c == 's') newY -= 1;
            if (c == 'a') newX -= 1;
            if (c == 'd') newX += 1;
            
            if (isInBounds(newX, newY) && Walkplace(tiles, newX, newY)) {
                ax = newX;
                ay = newY;
            }
        }
        
        tiles[ax][ay] = Tileset.AVATAR;
    }

    private static void SaveQuit(long seed, String history) {
        try (PrintWriter pw = new PrintWriter(new File("save.txt"))) {
            pw.println(seed);
            pw.println(history);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
        stopAllMusic();
        System.exit(0);
    }

    private static SavedState load() {
        if (!new File("save.txt").exists()) {
            return null;
        }
        
        try (Scanner sc = new Scanner(new File("save.txt"))) {
            long seed = Long.parseLong(sc.nextLine());
            String history = sc.hasNextLine() ? sc.nextLine() : "";
            return new SavedState(seed, history);
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
            return null;
        }
    }

    private static boolean isInBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static void renderAvatar(TETile[][] tiles, int ax, int ay) {
        TETile[][] copy = TETile.copyOf(tiles);
        copy[ax][ay] = Tileset.AVATAR;
        StdDraw.clear(Color.BLACK);
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                copy[x][y].draw(x, y);
            }
        }
        drawHUD(copy);
        StdDraw.show();
    }

    private static boolean Walkplace(TETile[][] tiles, int x, int y) {
        return tiles[x][y] == Tileset.FIELD || tiles[x][y] == Tileset.LADDER || tiles[x][y] == Tileset.FLOOR;
    }

    private static void drawHUD(TETile[][] tiles) {
        int mx = (int) StdDraw.mouseX();
        int my = (int) StdDraw.mouseY();

        StdDraw.setPenColor(Color.BLACK);
        StdDraw.filledRectangle(WIDTH / 2.0, HEIGHT - 0.5, WIDTH / 2.0, 0.5);

        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(new Font("Monaco", Font.PLAIN, 16));

        if (mx >= 0 && mx < WIDTH && my >= 0 && my < HEIGHT) {
            String desc = tiles[mx][my].description();
            StdDraw.textLeft(1, HEIGHT - 0.5, desc);
        } else {
            StdDraw.textLeft(1, HEIGHT - 0.5, "nothing");
        }

        String musicStatus = musicOn ? "♪ ON" : "♪ OFF";
        String locationText = inDungeon ? "DUNGEON" : "GARDEN";
        StdDraw.textRight(WIDTH - 1, HEIGHT - 0.5, musicStatus + " | " + locationText + " | Press M to toggle music");
    }

    private static void initMusic() {
        try {
            new File("assets/music").mkdirs();
            loadGarden();
            loadDungeon();
        } catch (Exception e) {
            System.out.println("Music disabled - could not load audio files: " + e.getMessage());
            musicOn = false;
        }
    }

    private static void loadGarden() {
        try {
            File gFile = new File("assets/music/GardenMusic1.wav");
            if (gFile.exists()) {
                bgClip = AudioSystem.getClip();
                bgClip.open(AudioSystem.getAudioInputStream(gFile));
            }
        } catch (Exception e) {
            System.out.println("Garden music load failed");
        }
    }

    private static void loadDungeon() {
        try {
            File dFile = new File("assets/music/DLmusic.wav");
            if (dFile.exists()) {
                dungeonClip = AudioSystem.getClip();
                dungeonClip.open(AudioSystem.getAudioInputStream(dFile));
            }
        } catch (Exception e) {
            System.out.println("Dungeon music load failed");
        }
    }

    private static void playmusic() {
        if (canPlayGarden()) {
            haltAudio();
            startAudio(bgClip);
        }
    }

    private static void playDungeonMusic() {
        if (canPlayDungeon()) {
            haltAudio();
            startAudio(dungeonClip);
        }
    }

    private static boolean canPlayGarden() {
        return musicOn && bgClip != null && !inDungeon;
    }

    private static boolean canPlayDungeon() {
        return musicOn && dungeonClip != null && inDungeon;
    }

    private static void haltAudio() {
        stopAllMusic();
    }

    private static void startAudio(Clip clip) {
        setVolume(clip, vol);
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private static void stopAllMusic() {
        stopClip(bgClip);
        stopClip(dungeonClip);
    }

    private static void stopClip(Clip clip) {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    private static void setVolume(Clip clip, float volume) {
        if (clip != null) {
            try {
                FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
                volumeControl.setValue(dB);
            } catch (Exception e) {
            }
        }
    }

        private static void musicOnOff() {
        musicOn = !musicOn;
        if (musicOn) {
            activateMusic();
        } else {
            stopAllMusic();
        }
    }

    private static void activateMusic() {
        if (inDungeon) {
            playDungeonMusic();
        } else {
            playmusic();
        }
    }

    private static void backtolife() {
        if (musicOn) {
            playmusic();
        }
    }

    private static void getindreamland() {
        if (musicOn) {
            playDungeonMusic();
        }
    }
}
