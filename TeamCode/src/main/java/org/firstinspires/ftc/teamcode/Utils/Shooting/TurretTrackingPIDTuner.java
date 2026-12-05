package org.firstinspires.ftc.teamcode.Utils.Shooting;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;
import org.firstinspires.ftc.teamcode.Utils.MiscUtils;

import java.io.File;

@Autonomous
public class TurretTrackingPIDTuner extends LinearOpMode2026 {
    String path = MiscUtils.dataFolder + "/TurretPID.txt";

    public float loss;
    // Test targets in degrees (large and small changes)
    public double[] dataset = {0.0, 90.0, 180.0, 45.0, 5.0};
    public long refresh = 2000; // Time spent at each target in ms
    public float adjust = 2.0f;

    double P = 0.05f;
    double I = 0.02f;
    double D = 0.0f;

    double integralSum = 0;
    double lastError = 0;

    String done = null;

    // Motor encoder constant (e.g., 537.7 for GOBUILDA 5202 series / TETRIX / etc.)
    double countsPerRev = 537.7;

    @Override
    public void runOpMode() throws InterruptedException {
        config();
        loss = -1;

        if (MiscUtils.checkFile(path)) {
            String s = new String(MiscUtils.readFile(path));
            int i = s.indexOf("Proportional: ");
            int b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) P = Double.parseDouble(s.substring(i + 14, b));

            i = s.indexOf("Integral: ");
            b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) I = Double.parseDouble(s.substring(i + 10, b));

            i = s.indexOf("Adjust: ");
            b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) adjust = Float.parseFloat(s.substring(i + 8, b));

            i = s.indexOf("Derivative: ");
            b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) D = Double.parseDouble(s.substring(i + 12, b));

            i = s.indexOf("Loss: ");
            b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) loss = Float.parseFloat(s.substring(i + 6, b));

            i = s.indexOf("Done: ");
            b = s.indexOf("\n", i);
            if (b < 0) b = s.length();
            if (i > 0) done = s.substring(i + 6, b);
        } else {
            String def = "Proportional: 0.05\nIntegral: 0.02\nDerivative: 0\nAdjust: 2";
            MiscUtils.writeFile(path, def.getBytes());
        }

        waitForStart();

        if (loss == -1) {
            loss = (float) getLoss(P, I, D);
        }

        while (opModeIsActive()) {
            if (done == null && P > 0) {
                double nP = P;

                double tLoss = getLoss(P / (adjust + 1), I, D);
                printTestTem(P / (adjust + 1), I, D, tLoss);
                if (tLoss < loss) {
                    nP = P / (adjust + 1);
                    loss = (float) tLoss;
                }

                tLoss = getLoss(P * (adjust + 1), I, D);
                printTestTem(P * (adjust + 1), I, D, tLoss);
                if (tLoss < loss) {
                    nP = P * (adjust + 1);
                    loss = (float) tLoss;
                }
                P = nP;
                done = "P";
                save();
            }

            if ("P".equals(done) && opModeIsActive() && I > 0) {
                double nI = I;

                double tLoss = getLoss(P, I / (adjust + 1), D);
                printTestTem(P, I / (adjust + 1), D, tLoss);
                if (tLoss < loss) {
                    nI = I / (adjust + 1);
                    loss = (float) tLoss;
                }

                tLoss = getLoss(P, I * (adjust + 1), D);
                printTestTem(P, I * (adjust + 1), D, tLoss);
                if (tLoss < loss) {
                    nI = I * (adjust + 1);
                    loss = (float) tLoss;
                }
                I = nI;
                done = "I";
                save();
            }

            if (opModeIsActive() && D > 0) {
                double nD = D;

                double tLoss = getLoss(P, I, D / (adjust + 1));
                printTestTem(P, I, D / (adjust + 1), tLoss);
                if (tLoss < loss) {
                    nD = D / (adjust + 1);
                    loss = (float) tLoss;
                }

                tLoss = getLoss(P, I, D * (adjust + 1));
                printTestTem(P, I, D * (adjust + 1), tLoss);
                if (tLoss < loss) {
                    nD = D * (adjust + 1);
                    loss = (float) tLoss;
                }
                D = nD;
                save();
            }
            done = null;
            adjust /= 1.5f;
        }
    }

    public double getLoss(double kp, double ki, double kd) {
        integralSum = 0;
        lastError = 0;
        double totalLoss = 0;

        for (int i = 0; i < dataset.length; i++) {
            double targetDegrees = dataset[i];
            long start = System.currentTimeMillis();
            long prevTime = System.nanoTime();

            while (System.currentTimeMillis() - start < refresh && opModeIsActive()) {
                double currentDegrees = MiscUtils.getDegreesFromMotor(turret.getCurrentPosition(), countsPerRev);
                double error = targetDegrees - currentDegrees;

                long now = System.nanoTime();
                double dt = (now - prevTime) / 1_000_000_000.0;
                prevTime = now;

                if (dt > 0) {
                    integralSum += error * dt;
                    double derivative = (error - lastError) / dt;
                    double power = (kp * error) + (ki * integralSum) + (kd * derivative);

                    turret.setPower(power);
                }
                lastError = error;

                totalLoss += Math.abs(error) * dt;
            }
        }
        turret.setPower(0);
        return totalLoss;
    }

    public void save() {
        String s = "Proportional: " + P + "\nIntegral: " + I + "\nDerivative: " + D + "\nAdjust: " + adjust + "\nLoss: " + loss;
        if (done != null) s = s + "\nDone: " + done;

        File f = new File(path);
        if (f.exists()) {
            f.delete();
        }
        MiscUtils.writeFile(path, s.getBytes());
    }

    public void printTestTem(double testP, double testI, double testD, double currentLoss) {
        telemetry.addLine("Testing Turret PID:");
        telemetry.addData("P", testP);
        telemetry.addData("I", testI);
        telemetry.addData("D", testD);
        telemetry.addData("Loss so far", currentLoss);
        telemetry.update();
    }
}