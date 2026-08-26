package com.lotomania.posicional;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;

public class NumberBoardView extends View {
    private Set<Integer> selected = new HashSet<>();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    public NumberBoardView(Context c){ super(c); setMinimumHeight(700); }
    public void setSelected(Collection<Integer> nums){ selected.clear(); selected.addAll(nums); invalidate(); }
    @Override protected void onDraw(Canvas c){ super.onDraw(c); float w=getWidth()/10f; float h=64f;
        p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.DEFAULT_BOLD);
        for(int i=1;i<=100;i++){ int row=(i-1)/10,col=(i-1)%10; float cx=col*w+w/2, cy=row*h+34;
            p.setColor(selected.contains(i)?Color.rgb(245,124,0):Color.rgb(211,47,47)); c.drawCircle(cx,cy,23,p);
            p.setColor(Color.WHITE); p.setTextSize(18); String s=i==100?"00":String.format(Locale.US,"%02d",i); c.drawText(s,cx,cy+6,p);
        }
    }
    @Override protected void onMeasure(int ws,int hs){ int width=MeasureSpec.getSize(ws); setMeasuredDimension(width,660); }
}
