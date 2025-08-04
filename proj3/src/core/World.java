package core;

import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class World {
    private int width;
    private int height;
    private TETile[][] tiles;
    private Random rand;
    private long seed;
    
    private int zoneCount = 0;
    private int hallCount = 0;
    private boolean debug = false;
    
    private class Zone {
        int x, y;
        int width, height;
        
        Zone(int x,int y,int width,int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        boolean overlap(Zone other) {
            boolean xOverlap = !(this.x + this.width+1 < other.x || other.x + other.width+1 < this.x);
            boolean yOverlap = !(this.y + this.height+1 < other.y || other.y + other.height +1 < this.y);
            return xOverlap && yOverlap;
        }
        
        int[] center() {
            return new int[]{x + width / 2, y + height / 2};
        }
        
        public String toString() {
            return "Zone(" + x + "," + y + "," + width + "," + height + ")";
        }
    }

    public World(int width, int height, long seed) {
        this.width = width;
        this.height = height;
        this.seed= seed;
        this.rand = new Random(seed);
        this.tiles =new TETile[width][height];
        initEmptyWorld();
    }
    
    private void initEmptyWorld() {
        for (int x = 0; x < width;x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }
    }
    
    public void generateWorld() {
        List<Zone> zones = genZones();
        connectZones(zones);
        addWalls();
        
        if (debug) {
            System.out.println("Generated: " + zoneCount + " zones, " + hallCount + " halls");
        }
        
        fixBorderTiles();
    }
    
    private void fixBorderTiles() {
        for (int x = 0; x < width; x++) {
            if (tiles[x][0] == Tileset.FLOOR) {
                tiles[x][0] = Tileset.WALL;
            }
            if (tiles[x][height-1] == Tileset.FLOOR) {
                tiles[x][height-1] = Tileset.WALL;
            }
        }
        
        for (int y = 0; y < height; y++) {
            if (tiles[0][y] == Tileset.FLOOR) {
                tiles[0][y] = Tileset.WALL;
            }
            if (tiles[width-1][y] == Tileset.FLOOR) {
                tiles[width-1][y] = Tileset.WALL;
            }
        }
    }

    private List<Zone> genZones() {
        List<Zone> zones = new ArrayList<>();
        
        int minZ = Math.max(4, width*height / 350);
        int maxZ = Math.max(8, width*height / 200);
        int numZ = RandomUtils.uniform(rand, minZ , maxZ + 1);
        int tries = 0;
        while (zones.size() < numZ && tries < 1000) {
            int zw =5+rand.nextInt(6);
            int zh = 5+rand.nextInt(6);
            
            int x = 2+rand.nextInt(width - zw - 4);
            int y= 2+rand.nextInt(height - zh - 4);
            
            Zone newZone = new Zone(x, y, zw, zh);
            
            boolean overlap = false;
            for (Zone z: zones) {
                if (newZone.overlap(z)) {
                    overlap = true;
                    break;
                }
            }
            
            if (!overlap) {
                zones.add(newZone);
                drawZone(newZone);
                zoneCount++;
            }
            tries++;
        }
        return zones;
    }
    
    private void drawZone(Zone z) {
        for (int x = 0; x < z.width; x++) {
            for (int y = 0; y < z.height;y++) {
                tiles[z.x + x][z.y + y] = Tileset.FLOOR;
            }
        }
        
        for (int x= 0; x < z.width; x++) {
            tiles[z.x + x][z.y - 1]=Tileset.WALL;
            tiles[z.x + x][z.y + z.height]= Tileset.WALL;
        }
        
        for (int y= -1;y <= z.height;y++) {
            if (inBounds(z.x - 1, z.y +y)) {
                tiles[z.x - 1][z.y+ y] = Tileset.WALL;
            }
            if (inBounds(z.x + z.width, z.y + y)) {
                tiles[z.x + z.width][z.y + y] = Tileset.WALL;
            }
        }
    }
    
    private void connectZones(List<Zone> zones) {
        if (zones.size() <= 1) {
            return;
        }
        
        for (int i = 0; i < zones.size() - 1; i++) {
            Zone z1 = zones.get(i);
            Zone z2 = zones.get(i + 1);
            makeHall(z1,z2);
        }
        
        int extra = rand.nextInt(zones.size() / 2 + 1);
        for (int i= 0;i <extra; i++) {
            int a= rand.nextInt(zones.size());
            int b = (a + 1 + rand.nextInt(zones.size() - 1)) % zones.size();
            makeHall(zones.get(a), zones.get(b));
        }
    }
    
    private void makeHall(Zone z1, Zone z2) {
        int[] c1 = z1.center();
        int[] c2 = z2.center();
        
        boolean horizFirst = rand.nextBoolean();
        
        int x = c1[0];
        int y =c1[1];
        
        if (horizFirst) {
            drawHorizHall(x, y, c2[0]);
            drawVertHall(c2[0], y, c2[1]);
        } else{
            drawVertHall(x, y, c2[1]);
            drawHorizHall(x, c2[1], c2[0]);
        }
        
        hallCount++;
    }
    
    private void drawHorizHall(int x1, int y, int x2) {
        int left = Math.min(x1,x2);
        int right = Math.max(x1,x2);
        for (int x = left; x <= right; x++) {
            if (inBounds(x, y)) {
                tiles[x][y] = Tileset.FLOOR;
                
                if (inBounds(x, y - 1) && tiles[x][y - 1] == Tileset.NOTHING) {
                    tiles[x][y - 1] = Tileset.WALL;
                }
                if (inBounds(x, y + 1) && tiles[x][y + 1] == Tileset.NOTHING) {
                    tiles[x][y + 1] = Tileset.WALL;
                }
            }
        }
    }
    
    private void drawVertHall(int x, int y1, int y2) {
        int bot = Math.min(y1,y2);
        int top = Math.max(y1,y2);
        
        for (int y=bot;y <= top; y++) {
            if (inBounds(x, y)) {
                tiles[x][y] = Tileset.FLOOR;
                
                if (inBounds(x-1, y) && tiles[x-1][y] == Tileset.NOTHING) {
                    tiles[x - 1][y] = Tileset.WALL;
                }
                if (inBounds(x+1, y) && tiles[x+1][y] == Tileset.NOTHING) {
                        tiles[x+1][y] = Tileset.WALL;
                }
            }
        }
    }
    
    private void addWalls() {
        for (int x=0; x < width; x++) {
            for (int y=0; y < height; y++) {
                if (tiles[x][y] == Tileset.FLOOR) {
                    for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                            if (dx == 0 && dy == 0) {
                                continue;
                            }                         
                            int nx = x + dx;
                            int ny = y + dy;
                        if (inBounds(nx, ny) && tiles[nx][ny] == Tileset.NOTHING) {
                                tiles[nx][ny] = Tileset.WALL;
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
    
    public TETile[][] getTiles() {
        return tiles;
    }
    
    public long getSeed() {
        return seed;
    }
    
    public void enableDebug() {
        this.debug = true;
        System.out.println("Debug mode enabled");
    }
    
    public int getZoneCount() {
        return zoneCount;
    }
    
    public int getHallCount() {
        return hallCount;
    }
}
