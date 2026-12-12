package org.firstinspires.ftc.teamcode.Tests.Tuner;


import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;
import org.firstinspires.ftc.teamcode.Utils.Movement.TeleopMovementUtil;
import org.firstinspires.ftc.teamcode.Utils.Shooting.TurretPinpoint;

import java.util.Random;

@Autonomous
public class TuneRotationalVelocityTurret extends LinearOpMode2026 {
    TeleopMovementUtil teleopMovementUtil;
    TurretPinpoint turretPinpoint;

    @Override
    public void runOpMode() throws InterruptedException {
        config();

        posGet.Reset();

        teleopMovementUtil = new TeleopMovementUtil(gamepad1, mot, true);
        turretPinpoint = new TurretPinpoint(posGet, turret, telemetry);
        Random random = new Random();

        int[] waitTime = {250, 500, 750, 1000};

        waitForStart();

        boolean goingRight;
        double rotationVelocityCompensation = 0.5;

        while (opModeIsActive()){
            goingRight = true;

            long startTime = System.currentTimeMillis();

            int runTime = waitTime[random.nextInt(waitTime.length - 1)];

            boolean wentOverRight = false;

            RotateRobotRight();

            while (System.currentTimeMillis() - startTime < runTime){
                turretPinpoint.DoTurret();
            }

            teleopMovementUtil.DeadDrive();

            long startWaitTime = System.currentTimeMillis();

            if (turret.getCurrentPosition() > turret.getTargetPosition()){
                wentOverRight = true;
            }

            while (Math.abs(turret.getCurrentPosition() - turret.getTargetPosition()) < 10){

            }

            long totalRightWaitTime = System.currentTimeMillis() - startWaitTime;
            boolean wentOverLeft = false;

            goingRight = false;
            startTime = System.currentTimeMillis();
            RotateRobotLeft();

            while (System.currentTimeMillis() - startTime < runTime){
                turretPinpoint.DoTurret();
            }

            teleopMovementUtil.DeadDrive();

            startWaitTime = System.currentTimeMillis();

            if (turret.getCurrentPosition() > turret.getTargetPosition()){
                wentOverLeft = true;
            }

            while (Math.abs(turret.getCurrentPosition() - turret.getTargetPosition()) < 10){

            }

            long totalLeftWaitTime = System.currentTimeMillis() - startWaitTime;

            if (totalLeftWaitTime + totalRightWaitTime > 100){
                if (wentOverRight && !wentOverLeft){
                    rotationVelocityCompensation -= Math.max((double) (totalLeftWaitTime + totalRightWaitTime) / 100, 0.2);
                }

                if (!wentOverRight && wentOverLeft){
                    rotationVelocityCompensation += Math.max((double) (totalLeftWaitTime + totalRightWaitTime) / 100, 0.2);
                }

                rotationVelocityCompensation += (double) ((totalRightWaitTime + totalLeftWaitTime)) / 2000;
            }else {
                break;
            }

            telemetry.addData("Rotation Velocity Compensation", rotationVelocityCompensation);
            telemetry.update();
        }

        while (opModeIsActive()){
            telemetry.addLine("--Training Complete--");
            telemetry.addData("Final Rotation Velocity Compensation", rotationVelocityCompensation);
            telemetry.update();
        }
    }

    public void RotateRobotRight(){
        double rx = 0.5;      // rotate
        double denominator = Math.max(Math.abs(rx), 1);
        mot[2].setPower((rx) / denominator);
        mot[0].setPower((rx) / denominator);
        mot[3].setPower((rx) / denominator);
        mot[1].setPower((rx) / denominator);
    }

    public void RotateRobotLeft(){
        double rx = -0.5;      // rotate
        double denominator = Math.max(Math.abs(rx), 1);
        mot[2].setPower((rx) / denominator);
        mot[0].setPower((rx) / denominator);
        mot[3].setPower((rx) / denominator);
        mot[1].setPower((rx) / denominator);
    }
}
