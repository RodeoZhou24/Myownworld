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
        
        if (args.length > 0) {
            inp = args[0];
            flg = 1;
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
                System.out.println("Bad seed:" + s);
            }catch (Exception e2) {valid = 0;
                System.out.println("Problem with seed:" + s);
            }
            
            if(valid== 1) {
                System.out.println("Using seed:" + s);
            }
        } else {
            System.out.println("No arg found:" + s);
        }
        
        World map;
        map = null;
        
        map = new World(w, h, s);
        
        map.enableDebug();
        
        System.out.println("Creating map");
        int genCount = 0;
        map.generateWorld();
        genCount = map.getZoneCount() + map.getHallCount();
        System.out.println("Map created.");
        
        System.out.println("Gen complexity:" + genCount);
        System.out.println("Zones:" + map.getZoneCount());
        System.out.println("Halls:" + map.getHallCount());
        
        TETile[][] area;
        area = map.getTiles();
        
        if(area != null){
            disp.renderFrame(area);
        }else{
            System.out.println("Map null");
        }
    }
}
