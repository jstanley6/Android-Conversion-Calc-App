package com.jasonstanl3y.helloworld;

import java.util.Locale;
import java.util.Random;
import java.util.Arrays;

public final class ConversionEngineChecks {
    private static int passed;
    private static void check(boolean ok, String description) {
        if (!ok) throw new AssertionError(description);
        passed++;
    }
    private static void near(double actual, double expected, double tolerance, String description) {
        check(Math.abs(actual - expected) <= tolerance * Math.max(1.0, Math.abs(expected)),
              description + ": expected " + expected + ", got " + actual);
    }
    private static void reject(Runnable body, String description) {
        try { body.run(); } catch (IllegalArgumentException expected) { passed++; return; }
        throw new AssertionError("Accepted invalid input: " + description);
    }
    public static void main(String[] args) {
        // Each of the 40 visible conversion choices gets an independent known-value check.
        double[][] examples = {
            {1,2.54},{2.54,1},{10,1},{1,3.280839895},{3,1},{1,0.9144},{1,3},
            {5280,1},{1,5280},{1,1.609344},{1.609344,1},{32,0},{100,212},
            {1,2},{1,2},{1,4},{16,1},{0.45359237,1},{1,0.45359237},{16,1},
            {1,33.8140227018},{3,1},{1,2000},{4,1},{24,1},{7,1},
            {52.1775,12},{12,1},{1,10},{1,100},{1,0.3048},{0.3048,1},
            {1,35.3146667215},{16.387064,1},{1,145037.7377302},{1,100},{1,3.386389},
            {60,1},{60,1},{273.15,0}
        };
        check(examples.length == ConversionEngine.COUNT, "conversion count");
        for (int i = 0; i < examples.length; i++)
            near(ConversionEngine.convert(i, examples[i][0]), examples[i][1], 1e-8, "conversion " + i);

        near(ConversionEngine.convert(11,-40),-40,1e-12,"Fahrenheit crossing");
        near(ConversionEngine.convert(12,-40),-40,1e-12,"Celsius crossing");
        near(ConversionEngine.convert(39,0),-273.15,1e-12,"Kelvin zero");
        near(ConversionEngine.parseInput(" -2.5 ",Locale.US),-2.5,1e-12,"signed decimal");
        near(ConversionEngine.parseInput("1,5",Locale.FRANCE),1.5,1e-12,"French decimal");
        near(ConversionEngine.parseInput("1,5",new Locale("es","ES")),1.5,1e-12,"Spanish decimal");
        near(ConversionEngine.parseInput("1.5",Locale.FRANCE),1.5,1e-12,"calculator decimal");
        near(ConversionEngine.parseInput("1e3",Locale.US),1000,1e-12,"scientific notation");
        near(ConversionEngine.parseInput("\u22122,5",Locale.FRANCE),-2.5,1e-12,"Unicode minus");
        check(ConversionEngine.format(1.5,Locale.FRANCE).equals("1,5"),"localized result");
        check(Arrays.equals(ConversionEngine.splitLabels("Celsius to Fahrenheit","to"),new String[]{"Celsius","Fahrenheit"}),"label direction");
        check(Arrays.equals(ConversionEngine.splitLabels("Metros á Pies","á"),new String[]{"Metros","Pies"}),"translated labels");
        check(Arrays.equals(ConversionEngine.splitLabels("Malformed", "to"),new String[]{"Malformed",""}),"label fallback");
        for (String s : new String[]{"", " ", ".", "-", "NaN", "Infinity", "1,234", "1.2.3", "3x", "1e999", "+", "3 4", "0x1.0p1"})
            reject(() -> ConversionEngine.parseInput(s,Locale.US),"input " + s);
        reject(() -> ConversionEngine.parseInput(null,Locale.US),"null");
        reject(() -> ConversionEngine.parseInput("1,2.3",Locale.FRANCE),"mixed separators");
        reject(() -> ConversionEngine.convert(-1,1),"negative index");
        reject(() -> ConversionEngine.convert(40,1),"out of range index");
        reject(() -> ConversionEngine.convert(0,Double.NaN),"NaN");
        reject(() -> ConversionEngine.convert(0,Double.POSITIVE_INFINITY),"infinite");
        reject(() -> ConversionEngine.convert(0,Double.MAX_VALUE),"overflow");

        Random random = new Random(20261226L);
        int[][] pairs = {{0,1},{4,6},{7,8},{9,10},{11,12},{17,18},{30,31}};
        for (int j = 0; j < 100; j++) {
            double value = (random.nextDouble()-0.5)*100000.0;
            for (int[] pair : pairs)
                near(ConversionEngine.convert(pair[1],ConversionEngine.convert(pair[0],value)),value,1e-10,"round trip");
        }
        System.out.println("Conversion engine: " + passed + " checks passed; 0 failures.");
    }
}
