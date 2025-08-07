package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;

public class Main {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 40;

    public static void main(String[] args) {
        initDraw();

        drawMainMenu();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);
                if (c == 'n') {
                    long seed = getSeedFromUser();
                    startGame(seed);
                    break;
                } else if (c == 'l') {
                    System.out.println("Load not implemented yet.");
                } else if (c == 'q') {
                    System.exit(0);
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

    private static void drawMainMenu() {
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

        StdDraw.show();
    }

    private static long getSeedFromUser() {
        String seedStr = "";
        drawSeedScreen(seedStr);

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 's' || c == 'S') {
                    break;
                }
                if (Character.isDigit(c)) {
                    seedStr += c;
                    drawSeedScreen(seedStr);
                }
            }
        }

        return Long.parseLong(seedStr);
    }

    private static void drawSeedScreen(String current) {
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
        ter.renderFrame(tiles);
    }
}


