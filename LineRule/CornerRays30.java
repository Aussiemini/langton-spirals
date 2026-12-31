/* Finite and ray checks for the first remote corner in the O3 test. */
import java.util.*;
import java.util.concurrent.*;

public final class CornerRays30 {
    static final int W=1024, M=W/2, CENTER=M*W+M, LIMIT=2_000_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static final int[] CELLS=Arrays.copyOf(LineRunner30.CELLS,10);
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
        int extra, anchorOnset;
        boolean example;
        int firstV;
        boolean misses(int low,int high,int shift){
            int sx=Integer.signum(x(CENTER+firstV)),sy=Integer.signum(y(CENTER+firstV));
            int X=sx*x(extra),Y=sy*y(extra);
            require(X>15&&Y>15);
            for(int i=low;i<high;i++){
               int u=sx*x(r.path[i]),v=sy*y(r.path[i]);
               if(shift==1){ // full translation by n periods
                  if((u==X && v<=15)||(v==Y && u<=15))return false;
               }else if(shift==0){ // unshifted
                  if((u>=X && Math.abs(v)<=15)||(v>=Y && Math.abs(u)<=15))return false;
               }else{ // inserted copies, translated by l periods for 0<=l<=n
                  if((u>=X && v<=15)||(v>=Y && u<=15))return false;
               }
            }
            return true;
        }
        // Can x_j + 2 k = X + 2 n with |y_j + 2 k|<=15 on the final highway?
        boolean rayOK(int u,int v,int du,int dv,int X,int shift){
            if(shift==1){
              int j=(X-u)/du;
              return j<0 || u+j*du!=X || v+j*dv>15;
            }
            for(int j=0;j<=W;j++)if(Math.abs(v+j*dv)<=15 && u+j*du>=X)return false;
            return Math.abs(v+(W+1)*dv)>15 && (v+(W+1)*dv)*dv>0;
        }
        boolean escape(int from,int shift){
            if(!misses(from,r.end,shift))return false;
            int sx=Integer.signum(x(CENTER+firstV)),sy=Integer.signum(y(CENTER+firstV));
            for(int i=r.end-104;i<r.end;i++){
                int u=sx*x(r.path[i]),v=sy*y(r.path[i]);
                if(!rayOK(u,v,sx*r.vx,sy*r.vy,sx*x(extra),shift))return false;
                if(!rayOK(v,u,sy*r.vy,sx*r.vx,sy*y(extra),shift))return false;
            }
            return true;
        }
        Proof(int mask,Runner r) {this.mask=mask;this.r=r;}

        // Current anchor pose matches and board difference is X_n(a,s).
        // Return the number of insertion sites or -1 for a failed check.
        int suffix(Rays incoming,int from,int limit) {
            int shift=incoming.s==-firstV?1:0; int clash=from;
            while (clash<r.end && !incoming.has(r.path[clash])) clash++;
            if (clash==r.end) {
                boolean ok=true;
                for (int i=r.end-104;i<r.end;i++)
                    if (incoming.meets(r.path[i],r.vx,r.vy)) {ok=false;break;}
                if (ok && escape(from,shift)) return 0;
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
                if(!misses(from,b,shift)||!misses(b,b+104,2))continue;
                Rays out=new Rays(difference(r,mask,extra,b,s,incoming.a),-s);
                int result=suffix(out,b,limit-1);
                if (result>=0) {
                    if (example) {
                        require(b+104<anchorOnset);
                        System.out.println("Insertion at anchor time "+b+" shift "+pair(CENTER+s));
                    }
                    return result+1;
                }
            }
            return -1;
        }
    }

    static final class Cases {
        final LineRunner30.Runner test=new LineRunner30.Runner();
        int[] a=new int[12];
        long bases,finite,starts,open;
        long[] rays=new long[5];
        boolean possible(int p){
           return (y(p)&1)==0 && ((x(p)&1)==0)==(y(CELLS[9])==9);
        }
        void work(int omit,Runner r,int periods,boolean early) {
            int mask=1023^(1<<omit),idx=0;
            for(int i=0;i<10;i++)if(i!=omit)a[idx++]=CELLS[i];
            int onset=r.run(mask,-1);
            int T=onset+104*periods;
            require(r.run(mask,-1,T+104)==onset);
            int v=r.vx+W*r.vy;
            var heads=new TreeSet<Integer>();var prior=new BitSet(W*W);
            for(int i=0;i<T;i++)prior.set(r.path[i]);
            var used=board(r,mask,-1,0);
            for(int i=T;i<T+104;i++)if(!prior.get(r.path[i]))heads.add(r.path[i]);
            require(heads.size()==22);
            var hb=new BitSet(W*W);
            for(int p:heads)hb.set(p);
            var seen=new Rays(hb,v);
            for(int p:heads)require(!seen.has(moved(p,-v)));
            for(int j=T;j<T+104;j++){
                int p=r.path[j];
                while(!heads.contains(p)){require(prior.get(p));p=moved(p,v);}
            }
            var earlier=(BitSet)prior.clone();earlier.or(used);
            for(int p=earlier.nextSetBit(0);p>=0;p=earlier.nextSetBit(p+1))require(!seen.has(p));
            var incoming=new Rays(difference(r,mask,-1,T,v,null),-v);
            var proof=new Proof(mask,r);proof.firstV=v;
            for(int p:heads)if(possible(p)){
                proof.extra=p;proof.anchorOnset=r.run(mask,p);
                require(r.end>=T+104);
                int steps=proof.suffix(incoming,T,4);
                if(steps<0)throw new AssertionError("open "+mask+" "+pair(CELLS[9])+" "+pair(p));
                if(steps>0)System.out.println("extra insertions "+steps+" omitted "+omit+" fourth "+pair(CELLS[9])+" head "+pair(p)+" shift "+pair(CENTER+v)+" onset "+proof.anchorOnset);
                rays[steps]++;
            }
            if(early)for(int p=prior.nextSetBit(0);p>=0;p=prior.nextSetBit(p+1)){
                int X=x(p),Y=y(p);
                if(Math.abs(X)<=15||Math.abs(Y)<=15||!possible(p))continue;
                finite++;a[9]=p;
                if((X&1)==0)a[10]=pos(9,Y);else a[10]=pos(X,9);
                for(int i=-15;i<=15;i++){
                   if((X&1)==0){
                      if((i&1)==0||i==9)continue;
                      a[11]=pos(X,i);
                   }else{
                      if((i&1)!=0)continue;
                      a[11]=pos(i,Y);
                   }
                   starts++;
                   if(test.run(a,12)<0){open++;System.out.println("OPEN "+LineSearch30.show(a,12));}
                }
            }
            bases++;
        }
    }
    public static void main(String[] args)throws Exception{
       int periods=Integer.parseInt(args[0]),nt=Integer.parseInt(args[1]);
       var empty=new Runner();require(empty.run(0,-1)==9977);
       standard=word(empty.turn,empty.end).repeat(2);
       // CELLS[9] is changed between batches, never during a parallel batch.
       var all=new Cases();Runner[] rs=new Runner[nt];Cases[] cs=new Cases[nt];
       for(int j=0;j<nt;j++){rs[j]=new Runner();cs[j]=new Cases();}
       try(var pool=Executors.newFixedThreadPool(nt)){
          for(int u=-15;u<=15;u++)if(u!=9){
             CELLS[9]=(u&1)==1?pos(u,9):pos(9,u);
             List<Future<?>> fs=new ArrayList<>();
             for(int w=0;w<nt;w++){int j=w;
               fs.add(pool.submit(()->{
                 for(int o=j;o<9;o+=nt)cs[j].work(o,rs[j],periods,args.length>2);
               }));
             }
             for(var f:fs)f.get();
          }
       }
       for(Cases c:cs){
          all.bases+=c.bases;all.starts+=c.starts;all.open+=c.open;all.finite+=c.finite;
          for(int j=0;j<5;j++)all.rays[j]+=c.rays[j];
       }
       System.out.println("periods="+periods+" bases="+all.bases+" finite="+all.finite+" trials="+all.starts+" open="+all.open+" ray depth counts="+Arrays.toString(all.rays));
    }
}
