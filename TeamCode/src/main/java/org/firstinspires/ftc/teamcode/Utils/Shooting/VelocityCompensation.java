package org.firstinspires.ftc.teamcode.Utils.Shooting;

import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.teamcode.Utils.Movement.PosGetters.PositionGetter;
import org.firstinspires.ftc.teamcode.Utils.Positioning.DistanceToHive;

public class VelocityCompensation {

    private PositionGetter positionGetter;
    private DistanceToHive distanceToHive;

    public double XCompensation;
    public double YCompensation;
    public double RotationCompensation;

    private Limelight3A limelight;

    public VelocityCompensation(PositionGetter positionGetter, Limelight3A limelight, DistanceToHive distanceToHive){
        this.positionGetter = positionGetter;
        this.limelight = limelight;
        this.distanceToHive = distanceToHive;
    }




    public void Update(){
        float[] velocityXY = positionGetter.getVxVy();
        double velocityRotation = positionGetter.getVr();

        double angleToHive  = distanceToHive.GetFieldAngleToHive();
        double hiveDistance = distanceToHive.GetDistance();
    }




}
