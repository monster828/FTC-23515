package org.firstinspires.ftc.teamcode.Utils;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;

public class ThreadSafeTelemetry {

    Telemetry tem;
    ArrayList<String> labels = new ArrayList<>();
    ArrayList<String> data = new ArrayList<>();
    ArrayList<Object> from = new ArrayList<>();
    ArrayList<Boolean> fresh = new ArrayList<>();

    public ThreadSafeTelemetry(Telemetry tem) {
        this.tem = tem;
    }

    public synchronized void addData(Object from, String label, String data) {
        if(labels.contains(label)) {
            int i = labels.indexOf(label);
            this.data.set(i,data);
            this.from.set(i,from);
            fresh.set(i,true);
        } else {
            this.from.add(from);
            labels.add(label);
            this.data.add(data);
            fresh.add(true);
        }
        printTem();
    }
    public synchronized void addLine(Object from, String line) {
        this.from.add(from);
        labels.add(null);
        this.data.add(line);
        fresh.add(true);
        printTem();
    }

    private synchronized void printTem() {
        for(int i = 0; i < labels.size(); i++) {
            if(labels == null) {
                tem.addLine(data.get(i));
            } else {
                tem.addData(labels.get(i), data.get(i));
            }
            fresh.set(i,false);
        }
        tem.update();
    }

    public synchronized void update(Object from) {
        for(int i = 0; i < labels.size(); i++) {
            if(this.from.get(i) == from && !fresh.get(i)) {
                labels.remove(i);
                data.remove(i);
                fresh.remove(i);
                this.from.remove(i);
            }
        }
        printTem();
    }
    public synchronized void clear(Object from) {
        for(int i = 0; i < labels.size(); i++) {
            if(this.from.get(i) == from) {
                labels.remove(i);
                data.remove(i);
                fresh.remove(i);
                this.from.remove(i);
            }
        }
        printTem();
    }

}
