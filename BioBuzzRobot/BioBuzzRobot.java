package org.firstinspires.ftc.teamcode.BioBuzzRobot;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.DriveTrains.OdoMecDrive;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineCommands;

public class BioBuzzRobot {

    public OdoMecDrive drivetrain = new OdoMecDrive();
   public Intake intake = new Intake();
   public Shooter shooter = new Shooter();

   public Limelight3A limelight;

   public static final int RED_UPTILT_PIPELINE = 0;
    public static final int RED_DOWNTILT_PIPELINE = 1;
    public static final int BLUE_UPTILT_PIPELINE = 2;
    public static final int BLUE_DOWNTILT_PIPELINE = 3;

    public void robotInit (HardwareMap hwMap, Telemetry telem) {
        drivetrain.driveInit(hwMap, telem);
        intake.intakeInit(hwMap, telem);
        shooter.shooterInit(hwMap, telem);
        limelight = hwMap.get(Limelight3A.class, "limelight");





    }




}
