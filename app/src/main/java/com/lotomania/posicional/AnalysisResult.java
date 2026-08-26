package com.lotomania.posicional;

import java.util.*;

public class AnalysisResult {
    public List<Integer> trend1 = new ArrayList<>();
    public List<Integer> trend2 = new ArrayList<>();
    public List<Integer> last10 = new ArrayList<>();
    public List<Integer> final50 = new ArrayList<>();
    public double[] positionalCenters = new double[20];
    public int lastContest = -1;
    public List<Integer> lastResult = new ArrayList<>();
    public String cycleSummary = "";
    public String explanation = "";
}
