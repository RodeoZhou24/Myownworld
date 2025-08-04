package core;

import tileengine.TERenderer;
import tileengine.TETile;

public class Main {
    public static void main(String[] args) {
        int w;
        w = 80;
        
        int h;
        h = 40;
        
        TERenderer disp;
        disp = new TERenderer();
        
        disp.initialize(w, h);
        
        long s;
        s = 6578897764558030256L;
        
        int flg;
        flg = 0;
        
        String inp;
        inp = "";
        
        boolean showStats = false;
        
        if (args.length > 0) {
            inp = args[0];
            flg = 1;
            
            if (args.length > 1) {
                if (args[1].equals("--stats") || args[1].equals("-s")) {
                    showStats = true;
                }
            }
        } else {
            flg = 0;
        }
        
        if (flg==1) {
            int valid;
            valid = 0;

            try{
                s = Long.parseLong(inp);
                valid =1;
            }catch (NumberFormatException e1){
                valid= 0;
                System.out.println("Bad number for seed: " + s);
            }catch (Exception e2) {valid = 0;
                System.out.println("Problem with seed: " + s);
            }
            
            if(valid== 1) {
                System.out.println("Using seed: " + s);
            }
        } else {
            System.out.println("No arg found: " + s);
        }
        
        World map;
        map = null;
        
        map = new World(w, h, s);
        
        if (showStats) {
            map.enableDebug();
        }
        
        System.out.println("Creating map");
        
        long startTime = System.currentTimeMillis();
        map.generateWorld();
        
        long endTime = System.currentTimeMillis();
        System.out.println("Map created.");
        
        if (showStats) {
            System.out.println("Generation time: " + (endTime - startTime) + "ms");
            System.out.println("Zones created: " +map.getZoneCount());
            System.out.println("Halls created: " + map.getHallCount());
        }
        
        TETile[][] area;
        area = map.getTiles();
        
        if(area != null){
            disp.renderFrame(area);
        }else{
            System.out.println("Error: map is null");
        }
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
        }
    }
}
