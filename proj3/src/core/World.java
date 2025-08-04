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
    
    private class Room {
        int x, y;
        int width, height;
        
        Room(int x,int y,int width,int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        boolean overlap(Room other) {
            boolean xOverlap = !(this.x + this.width+1 < other.x || other.x + other.width+1 < this.x);
            boolean yOverlap = !(this.y + this.height+1 < other.y || other.y + other.height +1 < this.y);
            return xOverlap && yOverlap;
        }
        
        int[] center() {
            return new int[]{x + width / 2, y + height / 2};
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
        List<Room> rooms = genRooms();
        connectRooms(rooms);
        fixWalls();
    }

    private List<Room> genRooms() {
        List<Room> rooms = new ArrayList<>();
        
        int minR = Math.max(4, width*height / 350);
        int maxR = Math.max(8, width*height / 200);
        int numR = RandomUtils.uniform(rand, minR , maxR + 1);
        int tries = 0;
        while (rooms.size() < numR && tries < 1000) {
            int rw =5+rand.nextInt(6);
            int rh = 5+rand.nextInt(6);
            
            int x = 2+rand.nextInt(width - rw - 4);
            int y= 2+rand.nextInt(height - rh - 4);
            
            Room newRoom = new Room(x, y, rw, rh);
            
            boolean overlap = false;
            for (Room r: rooms) {
                if (newRoom.overlap(r)) {
                    overlap = true;
                    break;
                }
            }
            
            if (!overlap) {
                rooms.add(newRoom);
                drawRoom(newRoom);
            }
            tries++;
        }
        return rooms;
    }
    
    private void drawRoom(Room r) {
        for (int x = 0; x < r.width; x++) {
            for (int y = 0; y < r.height;y++) {
                tiles[r.x + x][r.y + y] = Tileset.FLOOR;
            }
        }
        
        for (int x= 0; x < r.width; x++) {
            tiles[r.x + x][r.y - 1]=Tileset.WALL;
            tiles[r.x + x][r.y + r.height]= Tileset.WALL;
        }
        
        for (int y= -1;y <= r.height;y++) {
            if (inBounds(r.x - 1, r.y +y)) {
                tiles[r.x - 1][r.y+ y] = Tileset.WALL;
            }
            if (inBounds(r.x + r.width, r.y + y)) {
                tiles[r.x + r.width][r.y + y] = Tileset.WALL;
            }
        }
    }
    
    private void connectRooms(List<Room> rooms) {
        if (rooms.size() <= 1) {
            return;
        }
        
        for (int i = 0; i < rooms.size() - 1; i++) {
            Room r1 = rooms.get(i);
            Room r2 = rooms.get(i + 1);
            makeHall(r1,r2);
        }
        
        int extra = rand.nextInt(rooms.size() / 2 + 1);
        for (int i= 0;i <extra; i++) {
            int a= rand.nextInt(rooms.size());
            int b = (a + 1 + rand.nextInt(rooms.size() - 1)) % rooms.size();
            makeHall(rooms.get(a), rooms.get(b));
        }
    }
    
    private void makeHall(Room r1, Room r2) {
        int[] c1 = r1.center();
        int[] c2 = r2.center();
        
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
    
    private void fixWalls() {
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
}
