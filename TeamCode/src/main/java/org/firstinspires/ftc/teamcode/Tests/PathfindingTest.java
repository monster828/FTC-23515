package org.firstinspires.ftc.teamcode.Tests;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Utils.LinearOpMode2026;
import org.firstinspires.ftc.teamcode.Utils.MatrixDrawer;
import org.firstinspires.ftc.teamcode.Utils.Movement.PPRPHybrid;
import org.firstinspires.ftc.teamcode.Utils.Movement.Pathfinder;
import org.firstinspires.ftc.teamcode.Utils.Movement.Position;
import org.firstinspires.ftc.teamcode.Utils.Threads.FollowerThread;
import org.firstinspires.ftc.teamcode.Utils.Threads.PosiBasedDriveThread;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.Random;

@TeleOp
public class PathfindingTest extends LinearOpMode2026 {

    /*
    * The reason why pedro pathing isn't working is that you don't call follower.update() every loop.
     */

    @Override
    public void runOpMode() throws InterruptedException {
        config();
        //For starter bot
        //mot[1].setDirection(DcMotorSimple.Direction.FORWARD); mot[3].setDirection(DcMotorSimple.Direction.FORWARD);
        //posGet.setSetup(RobotOdoSetup.PINPOINTSTARTER2026);
        Random random = new Random();
        PosiBasedDriveThread dt = new PosiBasedDriveThread(this);
        Pathfinder.compileDefaultObstaclesLC(14);
        //MatrixDrawer.fillSquare(Pathfinder.obstacle,38,0,120,72,true);
        posGet.setOffset(9,9);
        waitForStart();
        dt.start();
        Position[] startLaunch = new Position[] {
                new Position(9,9,0),
                new Position(10,10,0),
                new Position(11,11,0),
                new Position(12,12,0),
                new Position(13,13,0),
                new Position(14,14,0),
                new Position(15,15,0),
                new Position(16,16,0)
        };
        dt.queuePath(startLaunch);
        sleep(500);
        while(!dt.idle()) {
        }

        int runs = 0;

        while(opModeIsActive() && !gamepad1.a) {
            if(Pathfinder.obstacle[(int) posGet.getPosi().x()][(int) posGet.getPosi().y()]) continue;
            int x = -1; int y = -1;
            for(int i = 0; i < 30; i++) {
                int x0 = random.nextInt(120)+10;
                int y0 = random.nextInt(120)+10;
                if(!Pathfinder.obstacle[x0][y0]) {
                    x = x0;
                    y = y0;
                    break;
                }
            }
            threadTelemetry.addData(this,"X", String.valueOf(x));
            threadTelemetry.update(this);
            if(x > 0) {
                Pathfinder.pathfind(
                        (int) posGet.getPosi().x(),
                        (int) posGet.getPosi().y(),
                        (int) posGet.getPosi().r(),
                        x,
                        y
                );
                threadTelemetry.addData(this,"Target pos", x+","+y);
                threadTelemetry.update(this);
                //Pathfinder.saveI(1,50,"PathfinderTest"+runs);
                dt.queuePath(Pathfinder.pos.toArray(new Position[0]));
                if(Pathfinder.pos.size() < 2) continue;
                sleep(40);
                while(!dt.idle() && opModeIsActive() && !gamepad1.a);
                runs++;
            }
        }

        dt.reset();
        Pathfinder.pathfind(
                (int) posGet.getPosi().x(),
                (int) posGet.getPosi().y(),
                (int) posGet.getPosi().r(),
                13,
                13
        );
        dt.queuePath(Pathfinder.pos.toArray(new Position[0]));
        while(!dt.idle() && opModeIsActive());
    }
}
