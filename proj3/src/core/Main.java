package core;

import tileengine.TERenderer;
import tileengine.TETile;

public class Main {
    public static void main(String[] args) {
        int w;
        w = 80;
        
        int h;
        h = 40;
        TERenderer display;
        display = new TERenderer();
        display.initialize(w, h);
        long num;
        num = 6578897764558030256L;
        int ct;
        ct = 0;
        
        String input;
        input = "";
        
        if (args.length > 0) {
            input = args[0];
            ct = 1;
        } else {
            ct = 0;
        }
        
        if (ct == 1) {
            int ok = 0;
            try {
                num = Long.parseLong(input);
                ok = 1;
            } catch (NumberFormatException bad) {
                ok = 0;
                System.out.println("Bad seed input. Using: " + num);
            } catch (Exception other) {
                ok = 0;
                System.out.println("Error with seed. Using: " + num);
            }
            if (ok == 1) {
                System.out.println("Seed value: " + num);
            }
        } else {
            System.out.println("No seed given. Using: " + num);
        }

        World place;
        place = null;
        place = new World(w, h, num);
        System.out.println("Starting world build...");
        place.generateWorld();
        System.out.println("World build done.");
        TETile[][] grid;
        grid = place.getTiles();
        if (grid != null) {
            display.renderFrame(grid);
        } else {
            System.out.println("Error: world tiles are null");
        }
    }
}
