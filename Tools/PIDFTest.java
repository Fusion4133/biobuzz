package org.firstinspires.ftc.teamcode.Tools;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.Intake;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.Shooter;


@TeleOp
public class PIDFTest extends OpMode {


    BioBuzzRobot robot = new BioBuzzRobot();

    ElapsedTime shootTime = new ElapsedTime();

    public double tempPollenVelocity;
    public double tempNectarVelocity;
    public double inc = 100;

    double shootTimer = 0;
    double oldShootTimer = 0;
    double pollenRpm =  0;
    double oldPollen =  0;
    double newPollen =  0;
    double rpmCoeficent = 60 / 28;

    double pollenTargetVelo = 1800;

    double pollenPIDF = 0;
    double pollenF = 0;
    double pollenB = 0;
    double pollenKV = 0.000179;
    double pollenP = 0;
    double pollenKP = 0.00009;

    @Override
    public void init() {
        robot.robotInit(hardwareMap, telemetry);
        //robot.drivetrain.initOdoPos(15.2,221.0,Math.PI/2); //TODO figure out how to pass ending position from auto into this

        tempNectarVelocity = Shooter.NECTAR_MOTOR_VELOCITY;
        tempPollenVelocity = Shooter.POLLEN_MOTOR_VELOCITY;

    }


    @Override
    public void start() {
        super.start();
//        robot.drivetrain.initOdoPos(0.0,180.3,(3.0 * Math.PI/2.0)); //TODO figure out how to pass ending position from auto into this
        robot.drivetrain.initOdoPos(0.0,180.3,0.0); //TODO figure out how to pass ending position from auto into this

    }


    @Override
    public void loop() {

        oldShootTimer = shootTimer;
        shootTimer = shootTime.seconds();
        oldPollen = newPollen;
        newPollen = robot.shooter.pollenMotor.getCurrentPosition();
        //difference in encoder ticks per second and difference in time
        pollenRpm = rpmCoeficent * (newPollen - oldPollen) / (shootTimer - oldShootTimer);

        pollenP = pollenKP * (pollenTargetVelo - pollenRpm);
        pollenF = pollenKV * pollenTargetVelo + pollenB;

        if (gamepad1.dpadUpWasPressed()){
            pollenB += .001;
        } else if (gamepad1.dpadDownWasPressed()){
            pollenB -= .001;
        }

        if (gamepad1.triangleWasPressed()) {
            pollenKP += .00001;
        }else if (gamepad1.crossWasPressed()){
            pollenKP -= .00001;
        }

        if (gamepad1.circleWasPressed()) {
            pollenKV += .000001;
        }else if (gamepad1.squareWasPressed()){
            pollenKV -= .000001;
        }


        pollenPIDF = pollenP + pollenF;

        robot.shooter.pollenMotor.setPower(pollenPIDF);

        telemetry.addData("Pollen Base Power", pollenB);
        telemetry.addData("Pollen RPM", pollenRpm);
        telemetry.addData("PollenKP", pollenKP);
        telemetry.addData("PollenKV", pollenKV*100.0);
        telemetry.update();
    }


}
