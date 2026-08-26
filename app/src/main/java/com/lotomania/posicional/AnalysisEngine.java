package com.lotomania.posicional;

import java.io.*;
import java.util.*;
import java.util.regex.*;

public class AnalysisEngine {
    public interface Progress { void onProgress(String text, int percent); }

    static class Draw {
        int contest;
        int[] nums;
        Draw(int c, int[] n){ contest=c; nums=n; }
    }

    static class ScoreRow {
        int n;
        double pos, talo, cycle, recent, pareto, total;
    }

    public AnalysisResult analyze(InputStream in, Progress cb) throws Exception {
        cb.onProgress("Lendo histórico...", 5);
        List<Draw> draws = read(in);
        if (draws.size() < 30) throw new IllegalArgumentException("Histórico muito pequeno.");

        cb.onProgress("Estudando P01 até P20 na história inteira...", 15);
        double[] centers = positionalCenters(draws);

        cb.onProgress("Calculando arrasto / engrossando o talo...", 30);
        List<ScoreRow> rows = scoreNumbers(draws, centers);

        cb.onProgress("Classificando matriz de Pareto...", 45);
        assignPareto(rows);

        cb.onProgress("Estudando os dois últimos ciclos completos...", 58);
        double[] cycleBoost = cycleBoost(draws);
        for (ScoreRow r: rows) {
            r.cycle = cycleBoost[r.n];
            r.total = 0.34*r.pos + 0.28*r.talo + 0.18*r.cycle + 0.12*r.recent + 0.08*r.pareto;
        }
        rows.sort((a,b)->Double.compare(b.total,a.total));

        Draw last = draws.get(draws.size()-1);
        Set<Integer> lastSet = new HashSet<>();
        for(int n:last.nums) lastSet.add(n);

        cb.onProgress("Montando Tendência 1 de 20 dezenas...", 68);
        List<Integer> t1 = choose20(rows, Collections.emptySet(), lastSet, 5);

        cb.onProgress("Montando Tendência 2 sem repetir a Tendência 1...", 76);
        Set<Integer> used = new HashSet<>(t1);
        int alreadyLast = 0;
        for(int n:t1) if(lastSet.contains(n)) alreadyLast++;
        int remainingLastQuota = Math.max(0, 10 - alreadyLast);
        List<Integer> t2 = choose20(rows, used, lastSet, remainingLastQuota);
        used.addAll(t2);

        cb.onProgress("Buscando 10 dezenas do último resultado...", 86);
        List<Integer> last10 = chooseLast10(rows, lastSet, used);

        cb.onProgress("Fechando conjunto final de 50 dezenas únicas...", 94);
        List<Integer> final50 = new ArrayList<>();
        final50.addAll(t1); final50.addAll(t2); final50.addAll(last10);
        if(new HashSet<>(final50).size()!=50){
            // fallback: complete with best unused numbers, keeping 50 únicas
            Set<Integer> s = new LinkedHashSet<>(final50);
            for(ScoreRow r: rows){ if(s.size()>=50) break; s.add(r.n); }
            final50 = new ArrayList<>(s);
        }
        Collections.sort(t1); Collections.sort(t2); Collections.sort(last10); Collections.sort(final50);

        AnalysisResult out = new AnalysisResult();
        out.trend1=t1; out.trend2=t2; out.last10=last10; out.final50=final50;
        out.positionalCenters=centers; out.lastContest=last.contest;
        for(int n:last.nums) out.lastResult.add(n);
        out.cycleSummary = cycleSummary(draws);
        out.explanation = "Motor: histórico inteiro + P01–P20 + Pareto + arrasto/talo sem reset + dois últimos ciclos completos. " +
                "T1 e T2 não repetem entre si. As 10 finais saem do último resultado e fecham 50 dezenas únicas. 00 é tratado internamente como 100.";
        cb.onProgress("Análise concluída.", 100);
        return out;
    }

    private List<Draw> read(InputStream in) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(in));
        List<Draw> list = new ArrayList<>();
        String line; Pattern p=Pattern.compile("\\d+"); int seq=0;
        while((line=br.readLine())!=null){
            Matcher m=p.matcher(line); List<Integer> vals=new ArrayList<>();
            while(m.find()) vals.add(Integer.parseInt(m.group()));
            if(vals.size()<20) continue;
            int contest = vals.size()>=21 ? vals.get(0) : ++seq;
            List<Integer> raw = vals.subList(vals.size()-20, vals.size());
            TreeSet<Integer> set=new TreeSet<>();
            for(int x:raw) set.add(x==0?100:x);
            if(set.size()!=20) continue;
            int[] a=new int[20]; int i=0; for(int x:set) a[i++]=x;
            list.add(new Draw(contest,a));
        }
        list.sort(Comparator.comparingInt(d->d.contest));
        return list;
    }

    private double[] positionalCenters(List<Draw> draws){
        double[] c=new double[20];
        for(int p=0;p<20;p++){
            double sw=0, sv=0; int idx=1;
            for(Draw d:draws){ double w=Math.log(2+idx++); sv+=d.nums[p]*w; sw+=w; }
            c[p]=sv/sw;
        }
        return c;
    }

    private List<ScoreRow> scoreNumbers(List<Draw> draws, double[] centers){
        int n=draws.size(); int recentStart=Math.max(0,n-24); int taloStart=Math.max(0,n-80);
        int[] freqAll=new int[101], freqRecent=new int[101];
        for(int i=0;i<n;i++) for(int x:draws.get(i).nums){ freqAll[x]++; if(i>=recentStart) freqRecent[x]++; }
        List<ScoreRow> rows=new ArrayList<>();
        for(int x=1;x<=100;x++){
            ScoreRow r=new ScoreRow(); r.n=x;
            double best=0;
            for(double center:centers){ double z=Math.abs(x-center)/5.5; best=Math.max(best, Math.exp(-0.5*z*z)); }
            r.pos=100*best;
            List<Integer> hits=new ArrayList<>();
            for(int i=taloStart;i<n;i++){ int hit=0; for(int y:draws.get(i).nums) if(y==x){hit=1;break;} hits.add(hit); }
            double slope=slope(hits); double weighted=0, sw=0;
            for(int i=0;i<hits.size();i++){ double w=i+1; weighted+=hits.get(i)*w; sw+=w; }
            r.talo=Math.max(0,Math.min(100, 72*(weighted/sw)+28*Math.max(0,slope*18)));
            r.recent=100.0*freqRecent[x]/Math.max(1,n-recentStart);
            r.cycle=50; r.pareto=50;
            rows.add(r);
        }
        return rows;
    }

    private double slope(List<Integer> v){
        int n=v.size(); if(n<2)return 0; double xm=(n-1)/2.0, ym=0; for(int x:v) ym+=x; ym/=n;
        double num=0,den=0; for(int i=0;i<n;i++){ num+=(i-xm)*(v.get(i)-ym); den+=(i-xm)*(i-xm); }
        return den==0?0:num/den;
    }

    private void assignPareto(List<ScoreRow> rows){
        for(ScoreRow a:rows){ int dominators=0;
            for(ScoreRow b:rows){ if(a==b)continue;
                boolean ge=b.pos>=a.pos && b.talo>=a.talo && b.recent>=a.recent;
                boolean gt=b.pos>a.pos || b.talo>a.talo || b.recent>a.recent;
                if(ge&&gt) dominators++;
            }
            a.pareto=100.0/(1+dominators*0.18);
        }
    }

    private double[] cycleBoost(List<Draw> draws){
        List<int[]> cycles=new ArrayList<>(); Set<Integer> missing=new HashSet<>(); for(int i=1;i<=100;i++) missing.add(i); int start=0;
        for(int i=0;i<draws.size();i++){
            for(int x:draws.get(i).nums) missing.remove(x);
            if(missing.isEmpty()){ cycles.add(new int[]{start,i}); start=i+1; missing.clear(); for(int x=1;x<=100;x++) missing.add(x); }
        }
        double[] out=new double[101]; Arrays.fill(out,50);
        List<int[]> last = cycles.subList(Math.max(0,cycles.size()-2),cycles.size());
        if(last.isEmpty()) return out;
        int[] counts=new int[101]; int total=0;
        for(int[] c:last){ for(int i=c[0];i<=c[1];i++){ total++; for(int x:draws.get(i).nums) counts[x]++; } }
        for(int x=1;x<=100;x++) out[x]=100.0*counts[x]/Math.max(1,total);
        return out;
    }

    private List<Integer> choose20(List<ScoreRow> rows, Set<Integer> banned, Set<Integer> last, int maxLast){
        List<Integer> out=new ArrayList<>(); int usedLast=0;
        for(ScoreRow r:rows){ if(banned.contains(r.n)) continue; if(last.contains(r.n) && usedLast>=maxLast) continue;
            out.add(r.n); if(last.contains(r.n)) usedLast++; if(out.size()==20) break; }
        if(out.size()<20) for(ScoreRow r:rows){ if(!banned.contains(r.n)&&!out.contains(r.n)){ out.add(r.n); if(out.size()==20)break; } }
        return out;
    }

    private List<Integer> chooseLast10(List<ScoreRow> rows, Set<Integer> last, Set<Integer> used){
        List<Integer> out=new ArrayList<>();
        for(ScoreRow r:rows){ if(last.contains(r.n)&&!used.contains(r.n)){ out.add(r.n); if(out.size()==10)break; } }
        return out;
    }

    private String cycleSummary(List<Draw> draws){
        List<int[]> cycles=new ArrayList<>(); Set<Integer> missing=new HashSet<>(); for(int i=1;i<=100;i++)missing.add(i); int start=0;
        for(int i=0;i<draws.size();i++){ for(int x:draws.get(i).nums)missing.remove(x); if(missing.isEmpty()){cycles.add(new int[]{start,i}); start=i+1; missing.clear(); for(int x=1;x<=100;x++)missing.add(x);} }
        StringBuilder sb=new StringBuilder(); int from=Math.max(0,cycles.size()-2); int k=1;
        for(int i=from;i<cycles.size();i++){int[] c=cycles.get(i); sb.append("Ciclo ").append(k++).append(": concursos ").append(draws.get(c[0]).contest).append(" a ").append(draws.get(c[1]).contest).append("\n");}
        return sb.toString();
    }
}
