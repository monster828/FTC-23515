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

    public double timeAhead = 0.2; // In seconds

    double xPositionWithVelocity = 0;
    double yPositionWithVelocity = 0;

    double turretVelocity = 0;

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor, Telemetry telemetry){
        this(positionGetter,turretMotor);

        this.telemetry = telemetry;
        UpdatePositionWithVelocity();
    }

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor){ // ADD OFFSET
        posGet = positionGetter;
        turret = turretMotor;
    }

    double range = maxPosition - minPosition;

    public void DoTurret(){
        UpdatePositionWithVelocity();

        double rotation = posGet.r();
        double rotationVelocity = posGet.getVr();
        double rotationVelocityCompensation = rotationVelocity * timeAhead;

        double[] goalPosition = goalPositionTipped; // Update to toggle
        double disX = goalPosition[0] - xPositionWithVelocity;
        double disY = goalPosition[1] - yPositionWithVelocity;

        double angle = Math.toDegrees(Math.atan2(disX,disY));

        double relativeAngle = angle - rotation - rotationVelocityCompensation;

        double turretTargetPosition = MiscUtils.getMotorPositionFromDegrees(relativeAngle, 537.7);

        if (turretTargetPosition > maxPosition || turretTargetPosition < minPosition) {
            turretTargetPosition = minPosition + ((turretTargetPosition - minPosition) % range + range) % range;
        }

        turret.setTargetPosition((int) turretTargetPosition);

       // turret.setPower(Math.max(0.7, Math.abs(turret.getCurrentPosition() - turretTargetPosition)) / 500);
        double velocity = GetTurretVelocity((int) turretTargetPosition, turret.getCurrentPosition());
        turret.setVelocity(velocity);

        if (telemetry != null){
            telemetry.addData("Turret Target Position", turretTargetPosition);
            telemetry.addData("Global Angle to Goal", angle);
            telemetry.addData("Robot Heading", rotation);
            telemetry.addData("SimX", xPositionWithVelocity);
            telemetry.addData("SimY", yPositionWithVelocity);
            telemetry.addData("Turret Velocity", velocity);
        }
    }

    private void UpdatePositionWithVelocity(){
        double yPosition = posGet.y();
        double xPosition = posGet.x();

        float[] velocity = posGet.getVxVy();

        xPositionWithVelocity = xPosition + velocity[0] * timeAhead;
        yPositionWithVelocity = yPosition + velocity[1] * timeAhead;
    }

    public double GetTurretVelocity(int wantedPosition, int currentPosition){
        int positionDistance = Math.abs(wantedPosition - currentPosition);
        return Math.min(100, Math.max(2700, positionDistance * 8));
    }
}
