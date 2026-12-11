package org.firstinspires.ftc.teamcode.BioBuzz;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.NueralNetworks.Classes.BallsTargetingSystem;
import org.firstinspires.ftc.teamcode.Utils.Controls.ControlsTrigger;
import org.firstinspires.ftc.teamcode.Utils.Controls.GamepadButton;
import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;

import java.util.ArrayList;
import java.util.List;

@TeleOp(name = "Run Network Auto Loop")
public class AutoLoop extends LinearOpMode2026 {

    @Override
    public void runOpMode() throws InterruptedException {

        config();
        BallsTargetingSystem.setup();

        ControlsTrigger runNetwork = new ControlsTrigger(gamepad1, GamepadButton.GButton.right_trigger_pressed);

        ArrayList<BallsTargetingSystem.Ball> testPredictedBalls = new ArrayList<>(
                List.of(
                        new BallsTargetingSystem.Ball(1, 3, true),
                        new BallsTargetingSystem.Ball(-1, 2, true),
                        new BallsTargetingSystem.Ball(1, -1, true)
                )
        );

        waitForStart();

        while (opModeIsActive()){
            if (runNetwork.IsTriggered()){

                ArrayList<BallsTargetingSystem.Ball> predictedBalls = new ArrayList<>();
                ArrayList<BallsTargetingSystem.Ball> balls = testPredictedBalls;

                while (!balls.isEmpty()){
                    double[] inputs = BallsTargetingSystem.getInputs((BallsTargetingSystem.Ball[]) balls.toArray());

                    int predictedBall = BallsTargetingSystem.predict(inputs);

                    predictedBalls.add(balls.get(predictedBall));
                    balls.remove(predictedBall);
                }

                // Path finding

                // Moving to points

            }
        }







    }
}
