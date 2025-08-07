package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class WorldGenerator {

    public static TETile[][] genDungeon(long seed, int ladderX, int ladderY, int width, int height) {
        long dungeonSeed = seed ^ ((long) ladderX * 7693) ^ ((long) ladderY * 1663);
        Random rand = new Random(dungeonSeed);

        TETile[][] dungeon = new TETile[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                dungeon[x][y] = Tileset.FIELD;
            }
        }

        int roomWidth = 6 + rand.nextInt(6);
        int roomHeight = 6 + rand.nextInt(6);

        int roomX = (width - roomWidth) / 2;
        int roomY = (height - roomHeight) / 2;

        for (int x = roomX; x < roomX + roomWidth; x++) {
            for (int y = roomY; y < roomY + roomHeight; y++) {
                dungeon[x][y] = Tileset.FLOOR;
            }
        }

        for (int x = roomX - 1; x <= roomX + roomWidth; x++) {
            for (int y = roomY - 1; y <= roomY + roomHeight; y++) {
                if (x >= 0 && x < width && y >= 0 && y < height && dungeon[x][y] == Tileset.FIELD) {
                    dungeon[x][y] = Tileset.WALL;
                }
            }
        }

        int ladderInX = roomX + rand.nextInt(roomWidth);
        int ladderInY = roomY + rand.nextInt(roomHeight);
        dungeon[ladderInX][ladderInY] = Tileset.LADDER;

        return dungeon;
    }
}

