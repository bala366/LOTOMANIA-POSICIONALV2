package com.lotomania.posicional;

import android.content.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import java.io.*;
import java.util.*;

public class PdfReport {
    public static Uri create(Context ctx, AnalysisResult r) throws Exception {
        PdfDocument pdf=new PdfDocument(); PdfDocument.PageInfo pi=new PdfDocument.PageInfo.Builder(595,842,1).create();
        PdfDocument.Page page=pdf.startPage(pi); Canvas c=page.getCanvas(); Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.rgb(242,183,5)); c.drawRect(0,0,595,75,p);
        p.setColor(Color.WHITE); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(24); c.drawText("☘ LOTOMANIA POSICIONAL",24,34,p);
        p.setTextSize(14); c.drawText("P01 → P20 • 00 = 100",24,58,p);
        p.setColor(Color.DKGRAY); p.setTextSize(11); p.setTypeface(Typeface.DEFAULT); c.drawText("Laranja = jogo final de 50 dezenas | Vermelho = falha",24,96,p);
        Set<Integer> game=new HashSet<>(r.final50); float cell=54, startX=28, startY=130;
        for(int i=1;i<=100;i++){ int row=(i-1)/10,col=(i-1)%10; float cx=startX+col*cell, cy=startY+row*49;
            p.setColor(game.contains(i)?Color.rgb(245,124,0):Color.rgb(211,47,47)); c.drawCircle(cx,cy,18,p);
            p.setColor(Color.WHITE); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(11); String s=i==100?"00":String.format(Locale.US,"%02d",i); c.drawText(s,cx-7,cy+4,p);
        }
        int y=635; p.setColor(Color.BLACK); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(13); c.drawText("RESUMO DO MOTOR",24,y,p); y+=20;
        p.setTypeface(Typeface.DEFAULT); p.setTextSize(10);
        c.drawText("Tendência 1: "+fmt(r.trend1),24,y,p); y+=15;
        c.drawText("Tendência 2: "+fmt(r.trend2),24,y,p); y+=15;
        c.drawText("10 do último: "+fmt(r.last10),24,y,p); y+=15;
        c.drawText("Final 50: "+fmt(r.final50),24,y,p); y+=15;
        c.drawText("Último concurso: "+r.lastContest+" | Resultado: "+fmt(r.lastResult),24,y,p); y+=18;
        c.drawText("Histórico + Pareto + talo sem reset + dois últimos ciclos + P01–P20.",24,y,p);
        pdf.finishPage(page);

        String name="Lotomania_Posicional_"+r.lastContest+".pdf";
        Uri uri;
        OutputStream os;
        if(Build.VERSION.SDK_INT>=29){
            ContentValues cv=new ContentValues(); cv.put(MediaStore.Downloads.DISPLAY_NAME,name); cv.put(MediaStore.Downloads.MIME_TYPE,"application/pdf"); cv.put(MediaStore.Downloads.RELATIVE_PATH,"Download/Lotomania Posicional");
            uri=ctx.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv); os=ctx.getContentResolver().openOutputStream(uri);
        }else{
            File dir=new File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS),"Lotomania Posicional"); dir.mkdirs(); File f=new File(dir,name); uri=Uri.fromFile(f); os=new FileOutputStream(f);
        }
        pdf.writeTo(os); os.close(); pdf.close(); return uri;
    }
    private static String fmt(Collection<Integer> a){ StringBuilder sb=new StringBuilder(); for(int n:a){ if(sb.length()>0) sb.append(' '); sb.append(n==100?"00":String.format(Locale.US,"%02d",n)); } return sb.toString(); }
}
