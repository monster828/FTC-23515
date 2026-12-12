package org.firstinspires.ftc.teamcode.BioBuzz;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.NueralNetworks.Classes.BallsTargetingSystem;
import org.firstinspires.ftc.teamcode.Utils.Detection.LimelightBallDetection;
import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;
import org.firstinspires.ftc.teamcode.Utils.MiscUtils;
import org.firstinspires.ftc.teamcode.Utils.Movement.Pathfinder;
import org.firstinspires.ftc.teamcode.Utils.Movement.Position;
import org.firstinspires.ftc.teamcode.Utils.Threads.FollowerThread;
import org.firstinspires.ftc.teamcode.Utils.Threads.PosiBasedDriveThread;

import java.util.ArrayList;

public class AutoAuto {
    public static Telemetry tem;
    LinearOpMode2026 opMode;
    Status status = Status.SEARCHING;
    Status oStatus = Status.COLLECTING;
    int tick = 0;
    int step = 0;
    int runs = 0;
    boolean active = false;
    ArrayList<BallsTargetingSystem.Ball> balls = new ArrayList<>();
    long oTime = System.currentTimeMillis();
    PosiBasedDriveThread dt;
    LimelightBallDetection ballDetect;

    public AutoAuto(LinearOpMode2026 op, String network) {
        opMode = op;
        BallsTargetingSystem.setup();
//        nn = NNFileReader.readC(network);
        //fT = new FollowerThread(op,op.follower);
        dt = new PosiBasedDriveThread(op);
        Pathfinder.compileDefaultObstaclesLC(13);
        ballDetect = new LimelightBallDetection(op.limelight);
    }

    public void init() {
        //fT.start();
        dt.start();
        active = true;

        opMode.flywheel.setVelocity(1250);
        opMode.intake.setPower(opMode.INTAKE_POWER);
    }

    public void tick() {
        if(!active) init();
        tick += (int) (System.currentTimeMillis()-oTime);
        oTime = System.currentTimeMillis();
        if(oStatus != status) {
            tick = 0;
            step = 0;
            oStatus = status;
        }
        switch(status) {
            case SEARCHING: {
                if(tick == 0) {
                    opMode.lla.setPosition(0.5);
                    opMode.turret.setTargetPosition((int) MiscUtils.getMotorPositionFromDegrees(-20,opMode.TICKS_PER_REV));
                } else {
                    opMode.turret.setTargetPosition((int) MiscUtils.getMotorPositionFromDegrees(-20+(tick/37.5f),opMode.TICKS_PER_REV));
                }
                BallsTargetingSystem.Ball[] balls0 = ballDetect.DetectBalls(tem, false);
                for(int i = 0 ; i < balls0.length; i++) {
                    if(!balls.contains(balls0[i])) {
                        balls.add(balls0[i]);
                    }
                }
                if(tick > 1500) {
                    status = Status.COLLECTING;
                    balls = GetNetworkOrderOfBalls(balls,4);
                }
                break;
            }
            case COLLECTING: {
                if(step == 0) {
                    float[] ballPos = balls.get(0).toFieldCoords(opMode.posGet.getPosi().x(),
                            opMode.posGet.getPosi().y(),
                            opMode.posGet.getPosi().r());
                    Pathfinder.pathfind(
                            (int) opMode.posGet.getPosi().x(),
                            (int) opMode.posGet.getPosi().y(),
                            (int) opMode.posGet.getPosi().r(),
                            (int) ballPos[0],
                            (int) ballPos[1]);
                    if(Pathfinder.pos.size() > 1) {
                        dt.queuePath(Pathfinder.pos.toArray(new Position[0]));
                        Pathfinder.saveI(1,50,"PathfinderTest"+runs);
                        step = 1;
                    }
                }
                if(step == 1) {
                    if(dt.idle()) status = Status.TERMINAL;
                }
                break;
            }
            case TERMINAL: {

                break;
            }
            case RETURNING: {

                break;
            }
            case SHOOTING: {
                if (tick < 1000) {
                    opMode.lift.setPower(opMode.LIFT_POWER);
                } else {
                    opMode.lift.setPower(0);
                }
                if(tick > 1000) {
                    status = Status.SEARCHING;
                }
                break;
            }
        }
    }

    public void stop() {
        //fT.interrupt();
        dt.interrupt();
        active = false;
    }

    enum Status {
        SEARCHING,
        COLLECTING,
        TERMINAL,
        RETURNING,
        SHOOTING
    }

    public static ArrayList<BallsTargetingSystem.Ball> GetNetworkOrderOfBalls(ArrayList<BallsTargetingSystem.Ball> ballsInput, int maxBallsOutput){
        ArrayList<BallsTargetingSystem.Ball> ordered = new ArrayList<>();

        int i = 0;
        while (i < maxBallsOutput && ballsInput.size() != ordered.size()){
            double[] input = BallsTargetingSystem.getInputs((BallsTargetingSystem.Ball[]) ballsInput.toArray());
            int predicted = BallsTargetingSystem.predict(input);
            ordered.add(ballsInput.get(predicted));
            ballsInput.remove(predicted);
        }

        return ordered;
    }
}
