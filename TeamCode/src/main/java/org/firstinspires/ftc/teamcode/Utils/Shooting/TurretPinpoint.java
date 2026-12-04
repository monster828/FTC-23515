package org.firstinspires.ftc.teamcode.Utils.Shooting;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.MiscUtils;
import org.firstinspires.ftc.teamcode.Utils.Movement.PosGetters.PositionGetter;

public class TurretPinpoint {

    public double maxPosition = MiscUtils.getMotorPositionFromDegrees(185, 537.7); //185
    public double minPosition = MiscUtils.getMotorPositionFromDegrees(-185,537.7);

    // THESE ARE NOT ACTUAL VALUES
    // x , y
    double[] goalPositionTipped = {0,0};
    double[] goalPositionUp = {0,0};

    PositionGetter posGet;

    DcMotorEx turret;

    Telemetry telemetry;

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor, Telemetry telemetry){
        this(positionGetter,turretMotor);

        this.telemetry = telemetry;
    }

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor){ // ADD OFFSET
        posGet = positionGetter;
        turret = turretMotor;
    }

    double range = maxPosition - minPosition;

    public void DoTurret(){
        double yPosition = posGet.y();
        double xPosition = posGet.x();
        double rotation = posGet.r();

        double[] goalPosition = goalPositionTipped; // Update to toggle
        double disX = goalPosition[0] - xPosition;
        double disY = goalPosition[1] - yPosition;
        double angle = Math.toDegrees(Math.atan2(disX,disY));

        double turretTargetPosition = MiscUtils.getMotorPositionFromDegrees(angle + rotation, 537.7);

        if (turretTargetPosition > maxPosition || turretTargetPosition < minPosition) {
            turretTargetPosition = minPosition + ((turretTargetPosition - minPosition) % range + range) % range;
        }

        turret.setTargetPosition((int) turretTargetPosition);

        turret.setPower(Math.max(0.7, Math.abs(turret.getCurrentPosition() - turretTargetPosition)) / 500);

        if (telemetry != null){
            telemetry.addData("Turret Target Position", turretTargetPosition);
        }
    }
}
