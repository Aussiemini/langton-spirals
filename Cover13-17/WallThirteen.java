/*
 * Keep 11 of the 13 marked cells and add one distinct cell anywhere.
 * Proof adapted from Aussiemini/langton-spirals, Extensions.java.
 * Channels and insertions follow Baris Ari and Hao Ke.
 * The partition excludes the eleven fixed cells.
 *
 * 1. A block certificate. Let C and E be the sets of black cells before
 * and after 104 steps, G the cells read, v the displacement. Heading
 * repeats. On U = union_{j>=0}(G+jv) the checker verifies E(q+v)=C(q)
 * using the flip parity of G to recover C. Outside the bounding square
 * both sets are empty, and a ray leaving it from inside never re-enters.
 * The next block therefore copies these turns translated by v. Since
 * U+v is contained in U, the same comparison holds after each block.
 * The code also checks the primitive turn word against the empty board.
 * Backtracking while the preceding turns agree gives the exact onset.
 *
 * 2. Partition. At T = onset + 60*104 of each unmodified base, take
 * one more certified block. Its 22 new cells h lie on distinct directed
 * classes modulo v. Their forward rays miss the prefix and starting set.
 * Every other cell of the block reaches a head after finitely many shifts,
 * passing only through prefix cells. Thus all possible additions are
 * prefix cells, h+n*v for n>=0, or cells never read. The first are run
 * individually, and the last cannot affect any turn.
 *
 * 3. Infinite families. Write + for symmetric difference between boards,
 * and X_n(A,s) for the XOR of A+j*s over 0<=j<n. Let C be the base board
 * at T, E its board at T+104, D=C XOR (E translated by -v). At T+104*n
 * realign the base by -n*v. Its board is C XOR X_n(D,-v), by telescoping.
 * The addition at h+n*v has not yet been read, hence in this frame it
 * becomes h. Compared to the anchor (the run with h added) at time T,
 * the difference is X_n(D,-v). The algorithm never enumerates n.
 *
 * 4. Insertion. Suppose the aligned difference is X_n(A,s). While all
 * rays A+j*s miss the anchor reads, the two ants follow identical steps.
 * At a chosen anchor time b consider 104 steps restoring heading and
 * moving by s. Write C,E for the boards at their start and end. Define
 * A' = C XOR ((E XOR A) translated by -s). If both families A+j*s and
 * A'-j*s miss this block, we can insert n extra copies. After r copies,
 * realigned by -r*s, the difference from C is exactly
 *
 *       X_(n-r)(A,s) XOR X_r(A',-s),   0 <= r <= n.
 *
 * Indeed, the two sums miss the block. Flipping its cells, translating
 * back by s and applying the definition of A' gives the next identity.
 * At r=n the direction of the difference rays has reversed. Resume the
 * anchor at b, including its original block. Recursion requires the new
 * rays to miss that block too. Insertions are disjoint and chronological.
 * The final guard checks every remaining read AND the infinite certified
 * highway, by exact ray intersection. The search for suitable insertions
 * is heuristic, but any failed guard or incomplete proof aborts the run.
 *
 */
import java.util.*;
import java.util.concurrent.*;

public final class WallThirteen {
    static final int W=1024, M=W/2, CENTER=M*W+M, LIMIT=2_000_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static final int[] CELLS={pos(-3,-2),pos(-4,-2),pos(-5,-1),pos(-3,1),pos(-9,-6),pos(-8,-7),pos(-7,-8),pos(-6,-7),pos(-6,-6),pos(-3,9),pos(-1,15),pos(9,-2),pos(-1,14)};
    static final int[] SEEDS={8191};
    static int pos(int x,int y) {return CENTER+x+W*y;}
    static int x(int p) {return p%W-M;}
    static int y(int p) {return p/W-M;}
    static int radius(int p) {return Math.max(Math.abs(x(p)),Math.abs(y(p)));}
    static String pair(int p) {return "("+x(p)+","+y(p)+")";}
    static String describe(int mask,int extra) {
        var b=new ArrayList<String>();
        for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) b.add(pair(CELLS[i]));
        if (extra>=0) b.add(pair(extra));
        return b.toString();
    }

    static final class Runner {
        // Byte values 0,1,2 represent untouched white, black, touched white.
        final byte[] a=new byte[W*W], parity=new byte[W*W], turn=new byte[LIMIT];
        final int[] used=new int[W*W], path=new int[LIMIT+1];
        int size, end, vx, vy;
        boolean certificate(int t) {
            int b=t-104;
            vx=x(path[t])-x(path[b]);
            vy=y(path[t])-y(path[b]);
            if (Math.abs(vx)!=2 || Math.abs(vy)!=2) return false;
            if (path[t]-path[t-1]!=path[b]-path[b-1]) return false;
            if (!Arrays.equals(turn,b,t,turn,b-104,b)) return false;
            int v=vx+W*vy;
            for (int i=b;i<t;i++) parity[path[i]]^=1;
            int bound=0;
            for (int u=0;u<size;u++) bound=Math.max(bound,radius(used[u]));
            boolean good=true;
            outer: for (int i=b;i<t;i++) {
                int q=path[i], xx=x(q), yy=y(q);
                while (true) {
                    boolean old=((a[q]&1)^parity[q])!=0;
                    xx+=vx; yy+=vy;
                    if (Math.abs(xx)>bound || Math.abs(yy)>bound) {
                        if (old) {good=false; break outer;}
                        break;
                    }
                    q+=v;
                    if ((a[q]==1)!=old) {good=false; break outer;}
                }
            }
            for (int i=b;i<t;i++) parity[path[i]]^=1;
            return good;
        }
        int run(int mask,int extra) {return run(mask,extra,0);}
        int run(int mask,int extra,int target) {
            while (size>0) a[used[--size]]=0;
            for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) {
                a[CELLS[i]]=1; used[size++]=CELLS[i];
            }
            if (extra>=0) {
                if (a[extra]!=0) throw new AssertionError("Duplicate");
                a[extra]=1; used[size++]=extra;
            }
            int p=CENTER, d=0;
            path[0]=p;
            for (int i=0;i<LIMIT;i++) {
                if (p<W || p>=W*(W-1) || p%W==0 || p%W==W-1)
                    throw new AssertionError("Edge at "+i+" "+describe(mask,extra));
                int c=a[p];
                if (c==0) used[size++]=p;
                turn[i]=(byte)(c&1);
                a[p]=(byte)(1+(c&1));
                d=(d+1-2*(c&1))&3;
                p+=DIRECTIONS[d];
                int t=i+1;
                path[t]=p;
                if ((target==0 ? (t&255)==0 : t==target) && certificate(t)) {
                    end=t;
                    int onset=t-104;
                    while (onset>0 && turn[onset-1]==turn[onset+103]) onset--;
                    // The only proper maximal divisors of 104 are 8 and 52.
                    for (int k : new int[]{8,52}) {
                        if (Arrays.equals(turn,t-104,t,turn,t-104-k,t-k))
                            throw new AssertionError("Period shorter than 104");
                    }
                    checkWord(turn,t);
                    return onset;
                }
            }
            throw new AssertionError("Limit "+describe(mask,extra));
        }
    }

    // Require precisely the empty-board highway turn word up to rotation.
    // Bit i is 1 when the square was black. Reference is itself certified.
    static String standard;
    static String word(byte[] turns,int t) {
        var st=new StringBuilder();
        for (int i=t-104;i<t;i++) st.append(turns[i]==1?'L':'R');
        return st.toString();
    }
    static void checkWord(byte[] turns,int t) {
        if (standard!=null && !standard.contains(word(turns,t)))
            throw new AssertionError("Different 104-turn word");
    }

    static void require(boolean ok) {if (!ok) throw new AssertionError();}
    static int moved(int p,int v) {
        int q=p+v;
        require(q>=0 && q<W*W && Math.abs(x(q)-x(p))==2 && Math.abs(y(q)-y(p))==2);
        return q;
    }
    static BitSet board(Runner r,int mask,int extra,int t) {
        var bits=new BitSet(W*W);
        for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) bits.set(CELLS[i]);
        if (extra>=0) bits.set(extra);
        for (int i=0;i<t;i++) bits.flip(r.path[i]);
        return bits;
    }
    // The difference at t after a block of 104, realigned by -s.
    // An optional previous difference is translated by -s as well.
    static BitSet difference(Runner r,int mask,int extra,int t,int s,BitSet prev) {
        var a=board(r,mask,extra,t);
        var b=(BitSet)a.clone();
        for (int i=t;i<t+104;i++) b.flip(r.path[i]);
        if (prev!=null) b.xor(prev);
        for (int j=b.nextSetBit(0);j>=0;j=b.nextSetBit(j+1)) a.flip(moved(j,-s));
        return a;
    }

    static final class Rays {
        final int sx,sy,s;
        final BitSet a;
        final int[] lo=new int[4*W+4];
        Rays(BitSet bits,int s) {
            a=bits;this.s=s;
            sy=Integer.signum(s);
            sx=(s-2*W*sy)/2;
            require(Math.abs(sx)==1 && s==2*(sx+W*sy));
            Arrays.fill(lo,Integer.MAX_VALUE);
            for (int j=a.nextSetBit(0);j>=0;j=a.nextSetBit(j+1)) {
                int key=key(x(j),y(j));
                lo[key]=Math.min(lo[key],sx*x(j));
            }
        }
        int key(int x,int y) {return 2*(sx*x-sy*y+W)+(x&1);}
        boolean has(int x,int y) {
            int key=key(x,y);
            return key>=0 && key<lo.length && sx*x>=lo[key];
        }
        boolean has(int p) {return has(x(p),y(p));}
        // Does a semi-infinite ray of the final certified highway hit us?
        boolean meets(int p,int dx,int dy) {
            require(Math.abs(dx)==2 && Math.abs(dy)==2);
            int xx=x(p),yy=y(p);
            if (dx==2*sx && dy==2*sy) return lo[key(xx,yy)]!=Integer.MAX_VALUE;
            if (dx==-2*sx && dy==-2*sy) return has(p);
            // Perpendicular. sx*x-sy*y changes by +/-4 per step.
            // Its initial magnitude and all stored magnitudes are <= W.
            for (int j=0;j<=W/2;j++,xx+=dx,yy+=dy)
                if (has(xx,yy)) return true;
            return false;
        }
    }

    static final class Proof {
        final int mask;
        final Runner r;
        int extra;
        Proof(int mask,Runner r) {this.mask=mask;this.r=r;}

        // Current anchor pose matches and board difference is X_n(a,s).
        // Return the number of insertion sites or -1 for a failed check.
        int suffix(Rays incoming,int from,int limit) {
            int clash=from;
            while (clash<r.end && !incoming.has(r.path[clash])) clash++;
            if (clash==r.end) {
                boolean ok=true;
                for (int i=r.end-104;i<r.end;i++)
                    if (incoming.meets(r.path[i],r.vx,r.vy)) {ok=false;break;}
                if (ok) return 0;
            }
            if (limit==0) return -1;
            int s=incoming.s;
            int tries=0;
            for (int b=clash-104;b>=from;b--) {
                if (r.path[b+104]-r.path[b]!=s ||
                    Math.abs(x(r.path[b+104])-x(r.path[b]))!=2 ||
                    r.path[b]-r.path[b-1]!=r.path[b+104]-r.path[b+103]) continue;
                if(!Arrays.equals(r.turn,b,b+104,r.turn,b-104,b)) continue;
                if(++tries>6)break;
                Rays out=new Rays(difference(r,mask,extra,b,s,incoming.a),-s);
                int result=suffix(out,b,limit-1);
                if (result>=0) {
                    return result+1;
                }
            }
            return -1;
        }
    }

    static final class Stats {
        long bases,early,plain,once,twice,thrice;
        void add(Stats b) {
            bases+=b.bases;early+=b.early;plain+=b.plain;once+=b.once;
            twice+=b.twice;thrice+=b.thrice;
        }
        void work(int mask,Runner r,boolean demo) {
            int onset=r.run(mask,-1);
            int T=onset+104*60;
            require(r.run(mask,-1,T+104)==onset);
            int v=r.vx+W*r.vy;
            var heads=new TreeSet<Integer>();
            var prior=new BitSet(W*W);
            for (int i=0;i<T;i++) prior.set(r.path[i]);
            var used=board(r,mask,-1,0);
            for (int i=T;i<T+104;i++) {
                int p=r.path[i];
                if (!prior.get(p)) heads.add(p);
            }
            require(heads.size()==22);
            var hb=new BitSet(W*W);
            for (int p:heads) hb.set(p);
            var seen=new Rays(hb,v);
            // No head may have a previous point in its own class in heads.
            for (int p:heads) require(!seen.has(moved(p,-v)));
            for (int j=T;j<T+104;j++) {
                int p=r.path[j];
                while (!heads.contains(p)) {
                    require(prior.get(p));
                    p=moved(p,v);
                }
            }
            var earlier=(BitSet)prior.clone();
            earlier.or(used);
            for (int p=earlier.nextSetBit(0);p>=0;p=earlier.nextSetBit(p+1))
                require(!seen.has(p));
            var incoming=new Rays(difference(r,mask,-1,T,v,null),-v);
            var proof=new Proof(mask,r);
            for (int p:heads) {
                proof.extra=p;
                r.run(mask,p);
                require(r.end>=T+104);
                int steps=proof.suffix(incoming,T,3);
                switch (steps) {
                  case 0 -> plain++;
                  case 1 -> once++;
                  case 2 -> twice++;
                  case 3 -> thrice++;
                  default -> throw new AssertionError("Open family "+mask+" "+pair(p));
                }
            }
            prior.andNot(used);
            if (!demo) for (int p=prior.nextSetBit(0);p>=0;p=prior.nextSetBit(p+1)) {
                r.run(mask,p);
                early++;
            }
            bases++;
        }
    }
    public static void main(String[] args) throws Exception {
        int threads=5;
        var empty=new Runner();
        require(empty.run(0,-1)==9977);
        standard=word(empty.turn,empty.end).repeat(2);
        var grand=new Stats();
        for (int k=12;k>=12;k--) {
            var jobs=new ConcurrentLinkedQueue<Integer>();
            for (int m=0;m<(1<<CELLS.length);m++) if (Integer.bitCount(m)==k-1) {
                for (int seed:SEEDS) if ((m&seed)==m) {jobs.add(m);break;}
            }
            require(jobs.size()==78);
            var total=new Stats();
            try (var pool=Executors.newFixedThreadPool(threads)) {
                var answers=new ArrayList<Future<Stats>>();
                for (int i=0;i<threads;i++) answers.add(pool.submit(()->{
                    var r=new Runner();
                    var stats=new Stats();
                    Integer m;
                    while ((m=jobs.poll())!=null) {
                        stats.work(m,r,false);
                    }
                    return stats;
                }));
                for (var f:answers) total.add(f.get());
            }
            require(total.bases==78);
            require(total.plain+total.once+total.twice+total.thrice==22*total.bases);
            grand.add(total);
            System.out.printf("k=%d bases=%d early=%d rays=%d plain=%d once=%d twice=%d thrice=%d%n",
                k,total.bases,total.early,22*total.bases,total.plain,total.once,total.twice,total.thrice);
        }
        require(grand.bases==78 && grand.early==148921 && grand.plain==1713 && grand.once==3);
        System.out.printf("Passed: %d bases, %d finite additions, %d infinite rays.%n",
                          grand.bases,grand.early,22*grand.bases);
    }
}
