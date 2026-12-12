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
    double[] goalPositionTipped = {57.5,89.6};
    double[] goalPositionUp = {57.5,51.5};

    public double baseTranslationTimeAhead = 0.2; // For X/Y field-relative prediction
    public double baseRotationTimeAhead = 0.2;    // For robot heading rotation compensation

    PositionGetter posGet;

    DcMotorEx turret;

    Telemetry telemetry;

    //public double timeAhead = 0.23; // In seconds

    double xPositionWithVelocity = 0;
    double yPositionWithVelocity = 0;

    double turretVelocity = 0;
    private long lastLoopTime = 0;
    private double estimatedDt = 0.020;

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor, Telemetry telemetry){
        this(positionGetter,turretMotor);

        this.telemetry = telemetry;
        UpdatePositionWithVelocity(0);
    }

    public TurretPinpoint(PositionGetter positionGetter, DcMotorEx turretMotor){ // ADD OFFSET
        posGet = positionGetter;
        turret = turretMotor;
    }

    double range = maxPosition - minPosition;

    public void DoTurret(){
        double rotation = posGet.r();
        double rotationVelocity = posGet.getVr();

        double yPosition = posGet.y();
        double[] goalPosition;
        if (yPosition > goalPositionUp[1] && yPosition < goalPositionTipped[1]){
            goalPosition = new double[] {57.5, 72};
        }else {
            goalPosition = yPosition > 72 ? goalPositionTipped : goalPositionUp; // Update to toggle
        }

        double rotationCompensation = rotation + rotationVelocity * 0.05;

        double turretTargetPosition = MiscUtils.getMotorPositionFromDegrees(-rotationCompensation, 537.7);

        if (turretTargetPosition > maxPosition || turretTargetPosition < minPosition) {
            turretTargetPosition = minPosition + ((turretTargetPosition - minPosition) % range + range) % range;
        }

        turret.setTargetPosition((int) turretTargetPosition);







//        long currentTime = System.currentTimeMillis(); // Or your own timer
//        if (lastLoopTime != 0) {
//            estimatedDt = (double) (currentTime - lastLoopTime) / 1000;
//        }
//        lastLoopTime = currentTime;
//
//        estimatedDt = Math.max(0.005, Math.min(estimatedDt, 0.100));
//
//        // If your motor/hub takes roughly 2 fixed loop cycles to process a command:
//        double hardwareLatencyBuffer = estimatedDt * 2.0;
//
//        // Combine with your base tuning parameter
//        double dynamicTranslationTimeAhead = baseTranslationTimeAhead + hardwareLatencyBuffer;
//        double dynamicRotationTimeAhead = baseRotationTimeAhead + hardwareLatencyBuffer;
//
//        UpdatePositionWithVelocity(dynamicTranslationTimeAhead);
//
//        double rotation = posGet.r();
//        double rotationVelocity = posGet.getVr();
////        double rotationVelocityCompensation = rotationVelocity * dynamicRotationTimeAhead;
//
//        double disX = goalPosition[0] - xPositionWithVelocity;
//        double disY = goalPosition[1] - yPositionWithVelocity;
//
//        double angle = Math.toDegrees(Math.atan2(disX,disY));
//
//        // double relativeAngle = angle - rotation + rotationVelocityCompensation;
//
////        double turretTargetPosition = MiscUtils.getMotorPositionFromDegrees(relativeAngle, 537.7);
////
//
//
//        double tx = rotation + angle - MiscUtils.getDegreesFromMotor(turret.getCurrentPosition(), 537.7);
//        double turretTargetPosition = turret.getCurrentPosition() + MiscUtils.getMotorPositionFromDegrees(-tx * 1.1 + rotationVelocity * 0.05, 537.7);
//
//        if (turretTargetPosition > maxPosition || turretTargetPosition < minPosition) {
//            turretTargetPosition = minPosition + ((turretTargetPosition - minPosition) % range + range) % range;
//        }
//
//        turret.setTargetPosition((int) turretTargetPosition);

       // turret.setPower(Math.max(0.7, Math.abs(turret.getCurrentPosition() - turretTargetPosition)) / 500);
//        double velocity = GetTurretVelocity((int) turretTargetPosition, turret.getCurrentPosition());
//        turret.setVelocity(velocity);

        turret.setPower(Math.max(0.85, Math.abs(turret.getCurrentPosition() - turretTargetPosition) / 100));

        if (telemetry != null){
            telemetry.addData("Turret Target Position", turretTargetPosition);
            //telemetry.addData("Global Angle to Goal", angle);
            telemetry.addData("Robot Heading", rotation);
            telemetry.addData("SimX", xPositionWithVelocity);
            telemetry.addData("SimY", yPositionWithVelocity);
            // telemetry.addData("Turret Velocity", velocity);
        }
    }

    private void UpdatePositionWithVelocity(double dynamicTranslationTimeAhead){
        double yPosition = posGet.y();
        double xPosition = posGet.x();

        float[] velocity = posGet.getVxVy();

        xPositionWithVelocity = xPosition + (velocity[0] * dynamicTranslationTimeAhead);
        yPositionWithVelocity = yPosition + (velocity[1] * dynamicTranslationTimeAhead);
    }

    public double GetTurretVelocity(int wantedPosition, int currentPosition){
        int positionDistance = Math.abs(wantedPosition - currentPosition);
        return Math.max(100, Math.min(3000, positionDistance * 8));
    }

    public void UpdateBaseTranslationTimeAhead(int value){
        baseTranslationTimeAhead = value;
    }

    public void UpdateBaseRotationTimeAhead(int value){
        baseRotationTimeAhead = value;
    }
}
