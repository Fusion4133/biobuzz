package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.BioBuzzAutoRobot;
import org.firstinspires.ftc.teamcode.DriveTrains.MecDrive;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineDriveCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineWaitCommand;
import org.firstinspires.ftc.teamcode.Tools.Vector;

@Autonomous
public class OutstandingAuto extends LinearOpMode {
    // have to use LinearOpMode to use AutoOptions

    BioBuzzAutoRobot robot = new BioBuzzAutoRobot();
    public ElapsedTime autonomousTimer = new ElapsedTime();
    public static final double PARK_TIME = 15000;


    @Override
    public void runOpMode() throws InterruptedException {
        robot.robotInit(hardwareMap, telemetry);
        robot.autoOptions.selectOptions(this);

        if (robot.allianceColor.getValue().equals("red") && robot.startPosition.getValue().equals("uptilt")){
            robot.limelight.pipelineSwitch(robot.RED_UPTILT_PIPELINE);
        }
       else if (robot.allianceColor.getValue().equals("red") && robot.startPosition.getValue().equals("downtilt")){
            robot.limelight.pipelineSwitch(robot.RED_DOWNTILT_PIPELINE);
        }
       else if (robot.allianceColor.getValue().equals("blue") && robot.startPosition.getValue().equals("uptilt")){
            robot.limelight.pipelineSwitch(robot.BLUE_UPTILT_PIPELINE);
        }
        else if (robot.allianceColor.getValue().equals("blue") && robot.startPosition.getValue().equals("downtilt")){
            robot.limelight.pipelineSwitch(robot.BLUE_DOWNTILT_PIPELINE);
        }


        if (robot.startPosition.getValue().equals("sidewall")){
           // robot.setupSidewall();
            robot.drivetrain.pose2D = new Pose2D(DistanceUnit.CM, 0.0, 0.0, AngleUnit.RADIANS, 0.0);
            robot.autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.15, 500));
           // robot.autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 0.0, 0.0)));
        } else if (robot.startPosition.getValue().equals("uptilt")){
            robot.setupUpTilt();
        }
        waitForStart();

        autonomousTimer.reset();

        robot.limelight.start();
        robot.drivetrain.initOdoPos(robot.drivetrain.pose2D.getX(DistanceUnit.CM), robot.drivetrain.pose2D.getY(DistanceUnit.CM), robot.drivetrain.pose2D.getHeading(AngleUnit.RADIANS));
        sleep((long) robot.startDelay.getValue() * 1000);

        while (opModeIsActive() && !isStopRequested() && robot.isRobotOccupied && autonomousTimer.milliseconds() < PARK_TIME) {
            //line below refreshes the odometry every time the robot begins auto.
            robot.drivetrain.odoLogic();
            telemetry.addData("x: ", robot.drivetrain.pos.x);
            telemetry.addData("y: ", robot.drivetrain.pos.y);
            telemetry.addData("h: ", robot.drivetrain.pos.theta);
            telemetry.update();
            robot.checkRobotState();
        }

        robot.goPark();

        while (opModeIsActive() && !isStopRequested()  /* robot.isRobotOccupied*/ ) {
            robot.drivetrain.odoLogic();
            telemetry.addData("x: ", robot.drivetrain.pos.x);
            telemetry.addData("y: ", robot.drivetrain.pos.y);
            telemetry.addData("h: ", robot.drivetrain.pos.theta);
            telemetry.update();
            robot.checkRobotState();
        }


        robot.limelight.stop();
        while (opModeIsActive() && !isStopRequested()) {
            sleep(500);
        }



    }


}
