package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import java.util.function.ToIntFunction;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import static com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.BLOCKED;

/** Run with the JDK alone. No game, saves or mod loader required. */
public final class SmpPathfinderTest {
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    private static void checkRoute(Point start, Set<Point> targets, ToIntFunction<Point> height) {
        var path=SmpPathfinder.link(start,targets,height,6000);
        var reversed=new LinkedHashSet<>(targets);
        check(path.equals(SmpPathfinder.link(start,reversed.reversed(),height,6000)), "Order-dependent route");
        // Independent flood fill on a finite surface gives the set of reachable targets.
        var seen=new HashSet<Point>();
        var queue=new ArrayDeque<Point>();
        if(height.applyAsInt(start)!=BLOCKED) {
            seen.add(start);
            queue.add(start);
        }
        while(!queue.isEmpty()) {
            var p=queue.remove();
            for(var n:List.of(p.move(0,1),p.move(0,-1),p.move(1,0),p.move(-1,0))) {
                int y=height.applyAsInt(n);
                if(y!=BLOCKED && Math.abs(y-height.applyAsInt(p))<=1 && seen.add(n))queue.add(n);
            }
        }
        check(path.isEmpty()==Collections.disjoint(seen,targets), "Reachability mismatch");
        if(path.isEmpty())return;
        check(path.getFirst().equals(start) && targets.contains(path.getLast()), "Bad endpoints");
        check(path.size()==new HashSet<>(path).size(),"Loop");
        for(int i=1;i<path.size();i++) {
            var a=path.get(i-1);
            var b=path.get(i);
            check(a.distance(b)==1 && seen.contains(b) &&
                    Math.abs(height.applyAsInt(a)-height.applyAsInt(b))<=1,"Invalid step");
        }
    }

    public static void main(String[] args) {
        var start=new Point(-4,0);
        var end=new Point(4,0);
        var targets=Set.of(end);
        check(start.chunk()==4294967295L && new Point(-16,-16).chunk()==-1L
                && new Point(16,16).chunk()==4294967297L,"Chunk key");
        check(SmpPathfinder.link(start,targets,p->64,2).isEmpty(),"Budget");
        check(SmpPathfinder.link(start,Set.of(),p->64,100).isEmpty(),"No goals");
        checkRoute(start,targets,p->BLOCKED);
        checkRoute(start,targets,p->Math.abs(p.x())>5 || Math.abs(p.z())>4?BLOCKED:p.x()<0?65:67);
        var flat=SmpPathfinder.link(start,targets,p->p.equals(new Point(0,0))?65:64,100);
        check(flat.size()==11 && !flat.contains(new Point(0,0)),"Prefer flat bypass");
        for(int seed=0;seed<500;seed++) {
            var random=new SplittableRandom(seed);
            var surface=new HashMap<Point,Integer>();
            for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++)
                if(random.nextDouble()>.23)surface.put(new Point(x,z),64+random.nextInt(3));
            checkRoute(start,Set.of(end,new Point(7,8),new Point(-8,5)),p->surface.getOrDefault(p,BLOCKED));
        }
        System.out.println("500 deterministic terrains + stairs, cliffs, blocked endpoints, budgets and chunk keys passed");
    }
}
