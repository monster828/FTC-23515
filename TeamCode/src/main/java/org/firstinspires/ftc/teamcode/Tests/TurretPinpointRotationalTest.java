package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;
import org.firstinspires.ftc.teamcode.Utils.Movement.TeleopMovementUtil;
import org.firstinspires.ftc.teamcode.Utils.Shooting.TurretPinpoint;

@TeleOp
public class TurretPinpointRotationalTest extends LinearOpMode2026 {

    TeleopMovementUtil teleopMovementUtil;
    TurretPinpoint turretPinpoint;

    @Override
    public void runOpMode() throws InterruptedException {
        config();

        teleopMovementUtil = new TeleopMovementUtil(gamepad1, mot, true);
        turretPinpoint = new TurretPinpoint(posGet, turret, telemetry);

        waitForStart();

        while (opModeIsActive()){
            teleopMovementUtil.UpdateDrive();
            turretPinpoint.DoTurret();
        }
    }
}
