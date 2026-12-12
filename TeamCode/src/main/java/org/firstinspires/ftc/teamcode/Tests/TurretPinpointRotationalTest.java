package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Utils.Controls.ControlsTrigger;
import org.firstinspires.ftc.teamcode.Utils.Controls.GamepadButton;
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

        posGet.Reset();

        teleopMovementUtil = new TeleopMovementUtil(gamepad1, mot, true);
        turretPinpoint = new TurretPinpoint(posGet, turret, telemetry);

        ControlsTrigger increaseRotationTimeAhead = new ControlsTrigger(gamepad1, GamepadButton.GButton.dpad_up);
        ControlsTrigger decreaseRotationTimeAhead = new ControlsTrigger(gamepad1, GamepadButton.GButton.dpad_down);
        ControlsTrigger increaseMovementTimeAhead = new ControlsTrigger(gamepad1, GamepadButton.GButton.dpad_right);
        ControlsTrigger decreaseMovementTimeAhead = new ControlsTrigger(gamepad1, GamepadButton.GButton.dpad_left);

        waitForStart();

        while (opModeIsActive()){
            teleopMovementUtil.UpdateDrive();
            turretPinpoint.DoTurret();

            if (increaseMovementTimeAhead.IsTriggered()){
                turretPinpoint.baseTranslationTimeAhead += 0.05;
            }

            if (decreaseMovementTimeAhead.IsTriggered()){
                turretPinpoint.baseTranslationTimeAhead -= 0.05;
            }

            if (increaseRotationTimeAhead.IsTriggered()){
                turretPinpoint.baseRotationTimeAhead += 0.05;
            }

            if (decreaseRotationTimeAhead.IsTriggered()){
                turretPinpoint.baseRotationTimeAhead -= 0.05;
            }

            telemetry.addData("Rotation Time Ahead", turretPinpoint.baseRotationTimeAhead);
            telemetry.addData("Movement Time Ahead", turretPinpoint.baseTranslationTimeAhead);
            telemetry.update();
        }
    }
}
