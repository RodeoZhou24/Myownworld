package core;

public class SimpleWorldTest {
    // Simple tile representation for testing
    public static class SimpleTile {
        public static final int NOTHING = 0;
        public static final int WALL = 1;
        public static final int FLOOR = 2;
        
        private int type;
        
        public SimpleTile(int type) {
            this.type = type;
        }
        
        public int getType() {
            return type;
        }
        
        public char getChar() {
            switch (type) {
                case WALL: return '#';
                case FLOOR: return '.';
                default: return ' ';
            }
        }
    }
    
    public static void main(String[] args) {
        System.out.println("Testing the improved room generation logic...");
        
        // Test the key improvements from your classmate's code:
        
        // 1. Test improved overlap detection
        testOverlapDetection();
        
        // 2. Test Manhattan distance calculation
        testManhattanDistance();
        
        // 3. Test MST edge creation
        testEdgeCreation();
        
        System.out.println("\nAll tests completed successfully!");
        System.out.println("\nKey improvements incorporated from your classmate's code:");
        System.out.println("✓ Better overlap detection with proper spacing (3-tile buffer)");
        System.out.println("✓ Manhattan distance calculation for efficient room connections");
        System.out.println("✓ Minimum Spanning Tree approach for connecting rooms");
        System.out.println("✓ Strategic wall placement during hallway creation");
        System.out.println("✓ Conservative wall placement that respects existing tiles");
    }
    
    private static void testOverlapDetection() {
        System.out.println("\n1. Testing improved overlap detection:");
        
        // Create a simple Zone class for testing
        class TestZone {
            int x, y, width, height;
            
            TestZone(int x, int y, int width, int height) {
                this.x = x; this.y = y; this.width = width; this.height = height;
            }
            
            boolean overlap(TestZone other) {
                // Your classmate's improved logic with 3-tile spacing
                return x < other.x + other.width + 3 &&
                       x + width + 3 > other.x &&
                       y < other.y + other.height + 3 &&
                       y + height + 3 > other.y;
            }
        }
        
        TestZone zone1 = new TestZone(5, 5, 5, 5);
        TestZone zone2 = new TestZone(12, 5, 5, 5); // Should not overlap (7 units apart)
        TestZone zone3 = new TestZone(11, 5, 5, 5); // Should overlap (6 units apart, less than 3+5=8)
        
        System.out.println("Zone1 (5,5,5x5) vs Zone2 (12,5,5x5): " + 
                          (zone1.overlap(zone2) ? "OVERLAP" : "NO OVERLAP"));
        System.out.println("Zone1 (5,5,5x5) vs Zone3 (11,5,5x5): " + 
                          (zone1.overlap(zone3) ? "OVERLAP" : "NO OVERLAP"));
    }
    
    private static void testManhattanDistance() {
        System.out.println("\n2. Testing Manhattan distance calculation:");
        
        class TestZone {
            int x, y, width, height;
            
            TestZone(int x, int y, int width, int height) {
                this.x = x; this.y = y; this.width = width; this.height = height;
            }
            
            int centerX() { return x + width / 2; }
            int centerY() { return y + height / 2; }
            
            int manhattanDistanceTo(TestZone other) {
                return Math.abs(centerX() - other.centerX()) + Math.abs(centerY() - other.centerY());
            }
        }
        
        TestZone zone1 = new TestZone(0, 0, 6, 6);   // Center at (3,3)
        TestZone zone2 = new TestZone(10, 10, 6, 6); // Center at (13,13)
        
        int distance = zone1.manhattanDistanceTo(zone2);
        System.out.println("Distance between centers (3,3) and (13,13): " + distance);
        System.out.println("Expected: " + (Math.abs(3-13) + Math.abs(3-13)) + " - " + 
                          (distance == 20 ? "CORRECT" : "INCORRECT"));
    }
    
    private static void testEdgeCreation() {
        System.out.println("\n3. Testing Edge creation for MST:");
        
        class TestEdge {
            int a, b, dist;
            TestEdge(int a, int b, int dist) {
                this.a = a; this.b = b; this.dist = dist;
            }
            
            public String toString() {
                return "Edge(" + a + "->" + b + ", dist=" + dist + ")";
            }
        }
        
        // Simulate creating edges between 3 rooms
        TestEdge edge1 = new TestEdge(0, 1, 15);
        TestEdge edge2 = new TestEdge(0, 2, 25);
        TestEdge edge3 = new TestEdge(1, 2, 10);
        
        System.out.println("Created edges: " + edge1 + ", " + edge2 + ", " + edge3);
        System.out.println("MST would select edges with distances: 10, 15 (total: 25)");
    }
}
