package com.lotomania.posicional;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.util.*;

public class MainActivity extends Activity {
    private Uri fileUri; private AnalysisResult result; private TextView status, output; private ProgressBar progress; private NumberBoardView board;
    @Override public void onCreate(Bundle b){ super.onCreate(b); buildUi(); }

    private void buildUi(){
        ScrollView scroll=new ScrollView(this); LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24,20,24,30); scroll.addView(root);
        TextView head=new TextView(this); head.setText("☘  LOTOMANIA POSICIONAL\nP01 → P20 • 00 = 100"); head.setTextColor(Color.WHITE); head.setTextSize(25); head.setGravity(Gravity.CENTER); head.setPadding(15,24,15,24); head.setBackgroundColor(Color.rgb(242,183,5)); root.addView(head,new LinearLayout.LayoutParams(-1,-2));
        Button imp=button("IMPORTAR RESULTADOS"); root.addView(imp); imp.setOnClickListener(v->pick());
        Button ana=button("ANALISAR TENDÊNCIAS"); root.addView(ana); ana.setOnClickListener(v->analyze());
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setMax(100); root.addView(progress,new LinearLayout.LayoutParams(-1,28));
        status=new TextView(this); status.setText("Importe o histórico da Lotomania."); status.setTextSize(16); status.setPadding(0,14,0,14); root.addView(status);
        board=new NumberBoardView(this); root.addView(board,new LinearLayout.LayoutParams(-1,660));
        output=new TextView(this); output.setTextSize(16); output.setTextColor(Color.DKGRAY); output.setPadding(0,12,0,18); root.addView(output);
        Button pdf=button("GERAR PDF DO VOLANTE"); root.addView(pdf); pdf.setOnClickListener(v->makePdf());
        setContentView(scroll);
    }
    private Button button(String s){ Button b=new Button(this); b.setText(s); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,18,0,0); b.setLayoutParams(lp); return b; }
    private void pick(){ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("text/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,10); }
    @Override protected void onActivityResult(int req,int res,Intent data){ super.onActivityResult(req,res,data); if(req==10&&res==RESULT_OK&&data!=null){ fileUri=data.getData(); status.setText("Arquivo selecionado. Toque em ANALISAR TENDÊNCIAS."); } }
    private void analyze(){ if(fileUri==null){ Toast.makeText(this,"Importe o arquivo primeiro.",Toast.LENGTH_SHORT).show(); return; }
        progress.setProgress(0); output.setText(""); status.setText("Iniciando...");
        new Thread(()->{ try(InputStream in=getContentResolver().openInputStream(fileUri)){
            AnalysisResult r=new AnalysisEngine().analyze(in,(txt,pct)->runOnUiThread(()->{ status.setText(txt); progress.setProgress(pct); }));
            result=r; runOnUiThread(()->showResult(r));
        }catch(Exception e){ runOnUiThread(()->status.setText("Erro: "+e.getMessage())); } }).start();
    }
    private void showResult(AnalysisResult r){ board.setSelected(r.final50); StringBuilder sb=new StringBuilder();
        sb.append("TENDÊNCIA 1 — 20 DEZENAS\n").append(fmt(r.trend1)).append("\n\n");
        sb.append("TENDÊNCIA 2 — 20 DEZENAS (SEM REPETIR T1)\n").append(fmt(r.trend2)).append("\n\n");
        sb.append("10 DEZENAS DO ÚLTIMO RESULTADO\n").append(fmt(r.last10)).append("\n\n");
        sb.append("JOGO FINAL — 50 DEZENAS ÚNICAS\n").append(fmt(r.final50)).append("\n\n");
        sb.append("POSICIONAL P01 → P20\n"); for(int i=0;i<20;i++) sb.append(String.format(Locale.US,"P%02d centro %.2f\n",i+1,r.positionalCenters[i]));
        sb.append("\n").append(r.cycleSummary).append("\n").append(r.explanation); output.setText(sb.toString()); status.setText("Análise concluída. 50 dezenas montadas."); }
    private String fmt(Collection<Integer> a){ StringBuilder sb=new StringBuilder(); for(int n:a){ if(sb.length()>0)sb.append(' '); sb.append(n==100?"00":String.format(Locale.US,"%02d",n)); } return sb.toString(); }
    private void makePdf(){ if(result==null){ Toast.makeText(this,"Faça a análise primeiro.",Toast.LENGTH_SHORT).show(); return; } try{ PdfReport.create(this,result); Toast.makeText(this,"PDF salvo em Downloads/Lotomania Posicional",Toast.LENGTH_LONG).show(); }catch(Exception e){ Toast.makeText(this,"Erro no PDF: "+e.getMessage(),Toast.LENGTH_LONG).show(); } }
}
