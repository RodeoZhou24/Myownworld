package core;

import tileengine.TETile;
import tileengine.Tileset;

public class WorldTest {
    public static void main(String[] args) {
        System.out.println("Testing improved World generation...");
        
        // Test with a smaller world for easier debugging
        World world = new World(40, 20, 12345L);
        world.enableDebug();
        world.generateWorld();
        
        TETile[][] tiles = world.getTiles();
        
        // Print the world as text for verification
        System.out.println("\nGenerated World:");
        printWorld(tiles);
        
        // Analyze the world
        analyzeWorld(tiles);
    }
    
    private static void printWorld(TETile[][] tiles) {
        int width = tiles.length;
        int height = tiles[0].length;
        
        for (int y = height - 1; y >= 0; y--) {
            for (int x = 0; x < width; x++) {
                if (tiles[x][y] == Tileset.WALL) {
                    System.out.print('#');
                } else if (tiles[x][y] == Tileset.FLOOR) {
                    System.out.print('.');
                } else {
                    System.out.print(' ');
                }
            }
            System.out.println();
        }
    }
    
    private static void analyzeWorld(TETile[][] tiles) {
        int width = tiles.length;
        int height = tiles[0].length;
        
        int wallCount = 0;
        int floorCount = 0;
        int nothingCount = 0;
        int isolatedWalls = 0;
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tiles[x][y] == Tileset.WALL) {
                    wallCount++;
                    // Check if this wall is isolated (not adjacent to any floor)
                    boolean adjacentToFloor = false;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            if (dx == 0 && dy == 0) continue;
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                                if (tiles[nx][ny] == Tileset.FLOOR) {
                                    adjacentToFloor = true;
                                    break;
                                }
                            }
                        }
                        if (adjacentToFloor) break;
                    }
                    if (!adjacentToFloor) {
                        isolatedWalls++;
                    }
                } else if (tiles[x][y] == Tileset.FLOOR) {
                    floorCount++;
                } else {
                    nothingCount++;
                }
            }
        }
        
        System.out.println("\nWorld Analysis:");
        System.out.println("Walls: " + wallCount);
        System.out.println("Floors: " + floorCount);
        System.out.println("Nothing: " + nothingCount);
        System.out.println("Isolated walls (potential issue): " + isolatedWalls);
        
        if (isolatedWalls == 0) {
            System.out.println("✓ No isolated walls found - hallway wall issue appears to be fixed!");
        } else {
            System.out.println("⚠ Found " + isolatedWalls + " isolated walls - may need further improvement");
        }
    }
}
