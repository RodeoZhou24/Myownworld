package core;

import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class World {
    private int width;
    private int height;
    private TETile[][] tiles;
    private Random rand;
    private long seed;

    private int zoneCount = 0;
    private int hallCount = 0;

    private List<int[]> ladders = new ArrayList<>();

    private static class Zone {
        int x,y;
        int width,height;

        Zone(int x,int y,int width,int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        boolean overlap(Zone other) {
            return x < other.x + other.width + 2 &&
                    x + width + 2>other.x &&
                    y < other.y + other.height + 2 &&
                    y + height + 2>other.y;
        }
        int[] center() {
            return new int[]{x + width / 2, y + height / 2};
        }

        int centerX() {
            return x + width / 2;
        }

        int centerY() {
            return y + height / 2;
        }

        int distTo(Zone other) {
            return Math.abs(centerX() - other.centerX()) + Math.abs(centerY() - other.centerY());
        }

        public String toString() {
            return "Zone(" + x +","+ y + "," + width + "," + height + ")";
        }
    }

    private static class Edge {
        int a, b, dist;
        Edge(int a,int b,int dist) {
            this.a = a;
            this.b =b;
            this.dist = dist;
        }
    }

    public World(int width, int height, long seed) {
        this.width =width;
        this.height = height;
        this.seed= seed;
        this.rand = new Random(seed);
        this.tiles =new TETile[width][height];
        initEmptyWorld();
    }
    
    private void initEmptyWorld() {
        for (int x = 0; x < width;x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = Tileset.SKY;
            }
        }
    }
    
    public void generateWorld() {
        List<Zone> zones = genZones();
        connectZones(zones);
        addBUSH();
        fixBorderTiles();
        addLadders(4);
    }
    
    private void fixBorderTiles() {
        for (int x = 0; x < width; x++) {
            if (tiles[x][0] == Tileset.FIELD) {
                tiles[x][0] = Tileset.BUSH;
            }
            if (tiles[x][height-1] == Tileset.FIELD) {
                tiles[x][height-1] = Tileset.BUSH;
            }
        }
        
        for (int y = 0; y < height; y++) {
            if (tiles[0][y] == Tileset.FIELD) {
                tiles[0][y] = Tileset.BUSH;
            }
            if (tiles[width-1][y] == Tileset.FIELD) {
                tiles[width-1][y] = Tileset.BUSH;
            }
        }
    }

    private List<Zone> genZones() {
        List<Zone> zones = new ArrayList<>();
        int minZ = Math.max(8, width*height / 180);
        int maxZ = Math.max(15, width*height / 100);
        int numZ = RandomUtils.uniform(rand, minZ , maxZ + 1);
        int tries = 0;
        while (zones.size() < numZ && tries < 2000) {
            int zw = 3 + rand.nextInt(6);
            int zh = 3 + rand.nextInt(6);
            
            int x = 2+rand.nextInt(width-zw-4);
            int y= 2+rand.nextInt(height-zh-4);
            
            Zone newZone = new Zone(x,y,zw,zh);
            
            boolean overlap = false;
            for (Zone z:zones) {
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
            for (int y = 0; y < z.height; y++) {
                tiles[z.x + x][z.y + y] = Tileset.FIELD;
            }
        }

        for (int x = z.x - 1; x <= z.x + z.width; x++) {
            for (int y = z.y - 1; y <= z.y + z.height; y++) {
                if (inBounds(x, y) && tiles[x][y] == Tileset.SKY) {
                    boolean adjacentToFIELD = false;
                    for (int dx=-1; dx<= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int nx = x + dx;
                            int ny =y + dy;
                            if (inBounds(nx, ny) && tiles[nx][ny] == Tileset.FIELD) {
                                adjacentToFIELD = true;
                                break;
                            }
                        }
                        if (adjacentToFIELD) break;
                    }
                    if (adjacentToFIELD) {
                        tiles[x][y] = Tileset.BUSH;
                    }
                }
            }
        }
    }
    
    private void connectZones(List<Zone> zones) {
        if (zones.size() <= 1) {
            return;
        }

        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < zones.size(); i++) {
            for (int j =i + 1; j <zones.size(); j++) {
                int dist = zones.get(i).distTo(zones.get(j));
                edges.add(new Edge(i, j, dist));
            }
        }
        boolean[] visited = new boolean[zones.size()];
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.dist));

        visited[0] =true;
        for (Edge e : edges) {
            if (e.a == 0 || e.b == 0) {
                pq.offer(e);
            }
        }

        while (!pq.isEmpty()) {
            Edge e = pq.poll();
            if (visited[e.a] && visited[e.b]) continue;
            int newZone = visited[e.a] ? e.b : e.a;
            visited[newZone] = true;
            makeHall(zones.get(e.a), zones.get(e.b));

            for (Edge next : edges) {
                if ((next.a == newZone && !visited[next.b]) || (next.b == newZone && !visited[next.a])) {
                    pq.offer(next);
                }
            }
        }
        int extraConnections = rand.nextInt(Math.max(1, zones.size() / 4));
        for (int i = 0; i < extraConnections; i++) {
            int a = rand.nextInt(zones.size());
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
            drawVertHall(c2[0],y, c2[1]);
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
                tiles[x][y] = Tileset.FIELD;
                if (inBounds(x, y - 1) && tiles[x][y - 1] == Tileset.SKY) {
                    tiles[x][y - 1] = Tileset.BUSH;
                }
                if (inBounds(x, y + 1) && tiles[x][y + 1] == Tileset.SKY) {
                    tiles[x][y + 1] = Tileset.BUSH;
                }
            }
        }
        surroundPoint(left, y);
        surroundPoint(right, y);
    }
    
    private void drawVertHall(int x, int y1, int y2) {
        int bot = Math.min(y1,y2);
        int top = Math.max(y1,y2);

        for (int y=bot;y <= top; y++) {
            if (inBounds(x, y)) {
                tiles[x][y] = Tileset.FIELD;

                if (inBounds(x-1, y) && tiles[x-1][y] == Tileset.SKY) {
                    tiles[x - 1][y] = Tileset.BUSH;
                }
                if (inBounds(x+1, y) && tiles[x+1][y] == Tileset.SKY) {
                        tiles[x+1][y] = Tileset.BUSH;
                }
            }
        }
        surroundPoint(x, bot);
        surroundPoint(x, top);
    }

    private void surroundPoint(int x, int y) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;
                if (inBounds(nx, ny) && tiles[nx][ny] == Tileset.SKY) {
                    tiles[nx][ny] = Tileset.BUSH;
                }
            }
        }
    }
    
    private void addBUSH() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] == Tileset.SKY) {
                    boolean adjacentToFIELD = false;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            if (dx == 0 && dy == 0) continue;
                            int nx = x + dx;
                            int ny = y + dy;
                            if (inBounds(nx, ny) && tiles[nx][ny] == Tileset.FIELD) {
                                adjacentToFIELD = true;
                                break;
                            }
                        }
                        if (adjacentToFIELD) break;
                    }
                    if (adjacentToFIELD) {
                        tiles[x][y] = Tileset.BUSH;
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

    public int[] getAvatar() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] == Tileset.FIELD) {
                    return new int[]{x, y};
                }
            }
        }
        return new int[]{width / 2, height / 2};
    }

    private void addLadders(int count) {
        List<int[]> FIELDPositions = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] == Tileset.FIELD) {
                    FIELDPositions.add(new int[]{x, y});
                }
            }
        }
        Collections.shuffle(FIELDPositions, rand);
        for (int i = 0; i < Math.min(count, FIELDPositions.size()); i++) {
            int[] pos = FIELDPositions.get(i);
            tiles[pos[0]][pos[1]] = Tileset.LADDER;
            ladders.add(pos);
        }
    }

    public List<int[]> getLadders() {
        return ladders;
    }
}
