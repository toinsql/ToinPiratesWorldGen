package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import java.util.function.ToIntFunction;

/** Deterministic multi-goal A*. Only the supplied surface is queried, never a neighbouring chunk. */
final class SmpPathfinder {
    record Point(int x, int z) {
        Point move(int dx, int dz) { return new Point(x + dx, z + dz); }
        int distance(Point p) { return Math.abs(x - p.x) + Math.abs(z - p.z); }
        long chunk() { return (x >> 4 & 0xffffffffL) | ((long)(z >> 4) << 32); }
    }
    static final int BLOCKED = Integer.MIN_VALUE;
    private static final int[][] DIRECTIONS = {{1,0},{0,1},{-1,0},{0,-1}};
    private record Step(Point at, int cost, int estimate) {}

    static int distance(Point p, Set<Point> goals) {
        int nearest = Integer.MAX_VALUE;
        for (Point goal : goals) nearest = Math.min(nearest, p.distance(goal));
        return nearest;
    }

    static List<Point> link(Point start, Set<Point> goals, ToIntFunction<Point> surface, int limit) {
        if (goals.isEmpty() || surface.applyAsInt(start) == BLOCKED) return List.of();
        var queue = new PriorityQueue<>(Comparator.comparingInt(Step::estimate)
                .thenComparingInt(Step::cost).thenComparingInt(s -> s.at.x).thenComparingInt(s -> s.at.z));
        var from = new HashMap<Point,Point>();
        var costs = new HashMap<Point,Integer>();
        queue.add(new Step(start, 0, 0));
        costs.put(start, 0);
        while (!queue.isEmpty() && limit-- > 0) {
            var step = queue.remove();
            var a = step.at;
            if (step.cost != costs.get(a)) continue;
            if (goals.contains(a)) {
                var path = new ArrayList<Point>();
                for (Point p = a; p != null; p = from.get(p)) path.add(p);
                Collections.reverse(path);
                return path;
            }
            int y = surface.applyAsInt(a);
            for (var d : DIRECTIONS) {
                var b = a.move(d[0], d[1]);
                if (costs.getOrDefault(b, Integer.MAX_VALUE) <= step.cost + 10) continue;
                int h = surface.applyAsInt(b);
                if (h == BLOCKED || Math.abs(h - y) > 1) continue;
                int next = step.cost + 10 + 14 * Math.abs(h - y);
                if (next >= costs.getOrDefault(b, Integer.MAX_VALUE)) continue;
                from.put(b, a);
                costs.put(b, next);
                queue.add(new Step(b, next, next + 10 * distance(b, goals)));
            }
        }
        return List.of();
    }
}
