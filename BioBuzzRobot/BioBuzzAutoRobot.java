package org.firstinspires.ftc.teamcode.BioBuzzRobot;

import com.qualcomm.hardware.limelightvision.LLResult;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.AutoOptions.AutonomousIntOption;
import org.firstinspires.ftc.teamcode.AutoOptions.AutonomousOptions;
import org.firstinspires.ftc.teamcode.AutoOptions.AutonomousTextOption;
import org.firstinspires.ftc.teamcode.DriveTrains.MecDrive;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineCommands;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineDriveCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineIntakeCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineShooterCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineWaitCommand;
import org.firstinspires.ftc.teamcode.Tools.Vector;

public class BioBuzzAutoRobot extends BioBuzzRobot {


    public boolean isRobotOccupied = true;
    public AutonomousOptions autoOptions = new AutonomousOptions();
    public AutonomousTextOption allianceColor = autoOptions.addTextOption("Alliance", "red", new String[]{"red", "blue"});
    public AutonomousTextOption startPosition = autoOptions.addTextOption("Start Position", "uptilt", new String[]{"uptilt", "downtilt", "sidewall"});
    public AutonomousIntOption startDelay = autoOptions.addIntOption("Start Delay", 0, 0, 20);
    public AutonomousTextOption firstCollection = autoOptions.addTextOption("First Collection", "garden", new String[]{"garden", "flower 1", "side wall", "flower 2", "none"});
    public AutonomousTextOption secondCollection = autoOptions.addTextOption("Second Collection", "flower 1", new String[]{"garden", "flower 1", "side wall", "flower 2", "none"});
    public AutonomousTextOption thirdCollection = autoOptions.addTextOption("Third Collection", "side wall", new String[]{"garden", "flower 1", "side wall", "flower 2", "none"});
    public AutonomousTextOption fourthCollection = autoOptions.addTextOption("Fourth Collection", "flower 2", new String[]{"garden", "flower 1", "side wall", "flower 2", "none"});

    public WaitComponent waitComponent = new WaitComponent();

    public StateMachineCommands autoCommands = new StateMachineCommands();

    public Vector UP_TILT_HOME = new Vector(80.0, 50.0, 7.0 * Math.PI/6.0);
    public Vector DOWN_TILT_HOME = new Vector(120.0, 298.0, Math.PI/2.0);
    public Vector UP_TILT_PARK = new Vector(60.0, 225.0, 0.0);
    public Vector DOWN_TILT_PARK = new Vector(60.0, 305.0, 0.0);

    public Vector UP_TILT_PARK_ADJ = new Vector(60.0, 240.0, 0.0);


    public void driveToUptilt (){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        if (allianceColor.getValue().equals("red")) {
            limelight.pipelineSwitch(RED_UPTILT_PIPELINE);
        }
        else if (allianceColor.getValue().equals("blue")) {
            limelight.pipelineSwitch(BLUE_UPTILT_PIPELINE);
        }
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 240.0, Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_HOME));
    }

    public void driveToDowntilt (){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        if (allianceColor.getValue().equals("red")) {
            limelight.pipelineSwitch(RED_DOWNTILT_PIPELINE);
        }
        else if (allianceColor.getValue().equals("blue")) {
            limelight.pipelineSwitch(BLUE_DOWNTILT_PIPELINE);
        }
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 240.0, Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_HOME));
    }

    public void collectUptiltFlower (){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(70.0, 120.0, Math.PI)));
        //TODO drop the bar
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(40.0, 120.0, Math.PI)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITTIME, StateMachineCommand.SystemTypes.DRIVE, 1000));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(70.0, 120.0, Math.PI)));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        //TODO move bar up
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_HOME));
    }

    public void shootUptilt (){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.TURNON));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(141.0, 22.5, 3.0 * Math.PI/2.0)));

        //wait for robot to get to postition before shooting
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.SHOOTER, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.SHOOT));

        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVEABOUTPOS, 0.8, new Vector(141.0, 40.0, 3.0 * Math.PI / 2.0)));

        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_HOME));
    }
    public void collectDowntiltFlower (){
        //TODO drop the bar
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(120.0, 322.0, Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITTIME, StateMachineCommand.SystemTypes.DRIVE, 1000));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_HOME));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        //TODO move bar up
      }
    public void shootDowntilt() {
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.TURNON));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(141.0, 338.0, Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.SHOOTER, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.SHOOT));
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_HOME));

    }
    public void collectPreloaded(){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 240.0, Math.PI)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(75.0, 179.0, Math.PI)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.4, 500));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(75.0, 179.0, Math.PI)));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 240.0, Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_HOME));

    }

    public void collectLoadingZoneToDowntiltHome(){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(62.0, 270.0, Math.PI)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.4, 750));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(62.0, 270.0, Math.PI)));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_HOME));
    }

    public void collectLoadingZoneToUptiltHome(){
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(62.0, 270.0, Math.PI)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.4, 750));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(62.0, 270.0, Math.PI)));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_HOME));
    }

    /*
    public void pushRobotToUptiltPark(){
        //TODO figure out how to add time to the "PARK_TIME" when we have to push the other robot
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(56.0, 152.0, 3.0 * Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.STRAFETIME, 0.4, 1000)); //drive backwards into wall, intake is facing the hive structure
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, -0.8, 2000));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 180.0, 3.0 * Math.PI/2.0))); //move backwards and out of the way to avoid hitting other robot
        goPark(); //TODO figure out if this is ok to do??

    }

    public void pushRobotToDowntiltPark(){
        //TODO figure out how to add time to the "PARK_TIME" when we have to push the other robot
        isRobotOccupied = true;
        autoCommands = new StateMachineCommands();
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(56.0, 152.0, 3.0 * Math.PI/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.STRAFETIME, 0.4, 1000)); //drive backwards into wall, intake is facing the hive structure
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, -0.8, 3000));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 180.0, 3.0 * Math.PI/2.0))); //move backwards and out of the way to avoid hitting other robot
        goPark(); //TODO figure out if this is ok to do??
        }
    */

    public void goPark() {
        isRobotOccupied = true;
        stopAndReset();
        autoCommands = new StateMachineCommands();

        if (drivetrain.pos.y > 270.0 ) {
            autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVEABOUTPOS, 0.8, DOWN_TILT_HOME));

            if (startPosition.getValue().equals("uptilt")) {
                autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_PARK_ADJ));
            } else  {
                autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_PARK));
            }
        }else {
            if (drivetrain.pos.y < 90.0 ) {
                autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVEABOUTPOS, 0.8, UP_TILT_HOME));
            }

            if (startPosition.getValue().equals("uptilt")) {
                autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_PARK));
            } else  {
                autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, DOWN_TILT_PARK));
            }
        }


        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, -0.3, 900));
    }


    public void stopAndReset() {
        drivetrain.drivetrainStopAndReset();
        shooter.shooterStopAndReset();
        intake.intakeStopAndReset();
    }

    public void setupSidewall(){
        drivetrain.pose2D = new Pose2D(DistanceUnit.CM, 0.0, 180.3, AngleUnit.RADIANS, 0.0);
       autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8,  new Vector(15.2,290.1, 0.0)));
    }

    public void setupUpTilt(){
      //  drivetrain.initOdoPos(121.9, 0.0, 0.0);
        drivetrain.pose2D = new Pose2D(DistanceUnit.CM, 147.5, 332.0, AngleUnit.RADIANS, Math.PI/2.0);
        //drivetrain.pose2D = new Pose2D(DistanceUnit.CM, 51.5, 123.5, AngleUnit.RADIANS, Math.PI);
       //drivetrain.pose2D = new Pose2D(DistanceUnit.CM, 139.5, 29.0, AngleUnit.RADIANS, 3.0 * Math.PI/2.0);
        //autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.TURNON));
        //wait for shooter to be ready to shoot (built in)
        //autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.SHOOT));
        // wait 2 seconds for balls to shoot before stopping (built in)
        //autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVEABOUTPOS, 0.8, new Vector(139.5, 46.0, 3.0 * Math.PI / 2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(101.0, 29.0, Math.PI)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.STRAFETIME, -0.4, 500));
        // wait till we drive to postition to turn on intake
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.35, 1750));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, -0.35, 500));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETIME, 0.35, 500));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, UP_TILT_HOME));
/*
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.35, new Vector(40.0, 22.0, Math.PI)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.35, new Vector(50.0, 22.0, Math.PI)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.35, new Vector(27.0, 22.0, Math.PI)));
        // wait for 1 second for intake to collect balls
        //TODO
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(80.0, 45.0, Math.PI)));
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));


        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.TURNON));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(141.0, 22.5, 3.0 * Math.PI/2.0)));

//        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(144.8, 348.0, (3.0 * Math.PI)/2)));
        //wait for robot to get to postition before shooting
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.SHOOTER, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.SHOOT));
        // wait 2 second to shoot all balls (built in)
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.STOP));



        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector( 75.0, 60.0, (3.0*Math.PI)/2.0)));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(45.0,230.1, 0.0)));
        // wait for robot to get to pos
        /*
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITCOMPONENT, StateMachineCommand.SystemTypes.INTAKE, StateMachineCommand.SystemTypes.DRIVE));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.COLLECT));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS,0.8, new Vector(61.0, 197.9,0)));
       // waiting 1 sec for intake to finish collection
        autoCommands.addCommand(new StateMachineWaitCommand(WaitComponent.WaitCommand.WAITTIME, StateMachineCommand.SystemTypes.INTAKE, 1000));
        autoCommands.addCommand(new StateMachineIntakeCommand(Intake.IntakeCommand.STOP));
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector (121.9, 0.0, 0.0)));
        autoCommands.addCommand(new StateMachineShooterCommand(Shooter.ShooterCommand.TURNON));
        // programming for in one shoot, will add another if needed
        autoCommands.addCommand(new StateMachineDriveCommand(MecDrive.DriveCommand.DRIVETOPOS, 0.8, new Vector(15.2,231.1,0)));

*/

    }

    public boolean isHiveTipped(){
        LLResult result;
        for (int i = 0; i < 3; i ++ ){
            result = limelight.getLatestResult();
            if (result.isValid() && result.getFiducialResults().size() >= 1) {
                return false;
            }

        }
        return true;
    }



    public void checkRobotState(){
        drivetrain.checkDriveState(autoCommands);
        intake.checkIntakeState(autoCommands);
        shooter.checkShooterState(autoCommands);
        waitComponent.checkWaitState(autoCommands, this); //this bc we are already in the BioBuzzAutoRobot (see WaitComponent class)

        if (autoCommands.getCurrentType() == StateMachineCommand.SystemTypes.END &&
        drivetrain.currentDriveState == MecDrive.DriveState.STOPPED &&
        intake.currentIntakeState == Intake.IntakeState.READY &&
                (shooter.currentShooterState == Shooter.ShooterState.STOPPED ||
                        shooter.currentShooterState == Shooter.ShooterState.READYTOSHOOT)) // || = or
        {
            isRobotOccupied = false;
        }
    }




}
