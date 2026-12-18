package com.main;

import com.jade.Window;

import java.io.*;

public class Main {
    public static void main(String[] args) {
        trueMain(args);
    }

    public static void trueMain(String[] args) {
        try {
            Window window = Window.getWindow();
            window.run();
        } catch (Throwable e) {
            System.out.println("Oh no! It looks like an error has occured. Details are in error.log.");

            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter("error.log"));
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                e.printStackTrace(pw);
                writer.write(sw.toString());
                writer.close();
            } catch (IOException e2) {
                System.out.println("A truly fatal error has occured. I cannot open a file to write the original application error.");
                e2.printStackTrace();
            }

            e.printStackTrace();
        }
    }
}
