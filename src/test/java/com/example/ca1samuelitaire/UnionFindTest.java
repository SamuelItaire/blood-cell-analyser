package com.example.ca1samuelitaire;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UnionFindTest {

    @Test
    public void testInitialization() {
        UnionFind uf = new UnionFind(10);
        assertEquals(10, uf.getCount());
        
        // Initially, each element should be in its own set
        for (int i = 0; i < 10; i++) {
            assertEquals(i, uf.find(i));
            assertEquals(1, uf.getSize(i));
        }
    }
    
    @Test
    public void testUnion() {
        UnionFind uf = new UnionFind(10);
        
        // Union elements 0 and 1
        uf.union(0, 1);
        assertEquals(9, uf.getCount());
        assertEquals(uf.find(0), uf.find(1));
        assertEquals(2, uf.getSize(0));
        assertEquals(2, uf.getSize(1));
        
        // Union elements 2 and 3
        uf.union(2, 3);
        assertEquals(8, uf.getCount());
        assertEquals(uf.find(2), uf.find(3));
        assertEquals(2, uf.getSize(2));
        assertEquals(2, uf.getSize(3));
        
        // Union elements 0 and 2 (which unions their sets)
        uf.union(0, 2);
        assertEquals(7, uf.getCount());
        assertEquals(uf.find(0), uf.find(2));
        assertEquals(uf.find(1), uf.find(3));
        assertEquals(4, uf.getSize(0));
        assertEquals(4, uf.getSize(1));
        assertEquals(4, uf.getSize(2));
        assertEquals(4, uf.getSize(3));
    }
    
    @Test
    public void testFind() {
        UnionFind uf = new UnionFind(10);
        
        // Initially, each element is its own root
        for (int i = 0; i < 10; i++) {
            assertEquals(i, uf.find(i));
        }
        
        // Create a chain: 0->1->2->3
        uf.union(0, 1);
        uf.union(1, 2);
        uf.union(2, 3);
        
        // All elements should have the same root
        int root = uf.find(0);
        assertEquals(root, uf.find(1));
        assertEquals(root, uf.find(2));
        assertEquals(root, uf.find(3));
        
        // Size should be 4 for all elements
        assertEquals(4, uf.getSize(0));
        assertEquals(4, uf.getSize(1));
        assertEquals(4, uf.getSize(2));
        assertEquals(4, uf.getSize(3));
    }
    
    @Test
    public void testPathCompression() {
        UnionFind uf = new UnionFind(5);
        
        // Create a chain: 0->1->2->3->4
        uf.union(0, 1);
        uf.union(1, 2);
        uf.union(2, 3);
        uf.union(3, 4);
        
        // Find the root of 4, which should compress the path
        int root = uf.find(4);
        
        // All elements should now point directly to the root
        assertEquals(root, uf.find(0));
        assertEquals(root, uf.find(1));
        assertEquals(root, uf.find(2));
        assertEquals(root, uf.find(3));
        assertEquals(root, uf.find(4));
    }
}