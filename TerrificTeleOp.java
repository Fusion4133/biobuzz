package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.Intake;
import org.firstinspires.ftc.teamcode.BioBuzzRobot.Shooter;

@TeleOp
public class TerrificTeleOp extends OpMode {


    BioBuzzRobot robot = new BioBuzzRobot();

    public double tempPollenVelocity;
    public double tempNectarVelocity;
    public double inc = 100;


    public double p = 0.91;
    public double i = 0.0;
    public double d = 0.0;
    public double f = 9.0792;
    public PIDFCoefficients pidfC = new PIDFCoefficients(p,i,d,f);


    @Override
    public void init() {
        robot.robotInit(hardwareMap, telemetry);
        //robot.drivetrain.initOdoPos(15.2,221.0,Math.PI/2); //TODO figure out how to pass ending position from auto into this

        tempNectarVelocity = Shooter.NECTAR_MOTOR_VELOCITY;
        tempPollenVelocity = Shooter.POLLEN_MOTOR_VELOCITY;

        robot.shooter.nectarMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfC);


    }


    @Override
    public void start() {
        super.start();
//        robot.drivetrain.initOdoPos(0.0,180.3,(3.0 * Math.PI/2.0)); //TODO figure out how to pass ending position from auto into this
        robot.drivetrain.initOdoPos(0.0,180.3,0.0); //TODO figure out how to pass ending position from auto into this

    }


    @Override
    public void loop() {
        robot.drivetrain.odoLogic();
//        robot.drivetrain.pinPoint.update();
        robot.drivetrain.pose2D = robot.drivetrain.pinPoint.getPosition();
        robot.drivetrain.fieldCentricDrive(gamepad1.left_stick_x, -gamepad1.left_stick_y, gamepad1.right_stick_x, robot.drivetrain.pos.theta, true);
        telemetry.addData("X Pod", robot.drivetrain.pose2D.getX(DistanceUnit.CM));
        telemetry.addData("y Pod", robot.drivetrain.pose2D.getY(DistanceUnit.CM));
        telemetry.addData("heading", robot.drivetrain.pose2D.getHeading(AngleUnit.RADIANS));

        telemetry.addData("nectar shooter velocity", robot.shooter.nectarMotor.getVelocity());
        telemetry.addData("pollen shooter velocity", robot.shooter.pollenMotor.getVelocity());
        telemetry.addData("p", p);
        telemetry.addData("increment", inc);

        if (gamepad1.right_trigger > 0.4) {
            robot.intake.intakeMotor.setPower(Intake.COLLECT_MOTOR_SPEED);
            robot.intake.intakePollenMotor.setPower(Intake.COLLECT_MOTOR_SPEED);
        }
        else if (gamepad1.left_trigger > 0.4) {
            robot.intake.intakeMotor.setPower(Intake.EJECT_MOTOR_SPEED);
            robot.intake.intakePollenMotor.setPower(Intake.EJECT_MOTOR_SPEED);
        }
        else {
            robot.intake.intakeMotor.setPower(0.0);
            robot.intake.intakePollenMotor.setPower(0.0);
        }

        if (gamepad2.left_trigger > 0.4){
            robot.shooter.pollenMotor.setVelocity(tempPollenVelocity);
          //  robot.shooter.pollenMotor.setVelocity(Shooter.POLLEN_MOTOR_VELOCITY);
        }
        else {
            robot.shooter.pollenMotor.setPower(0.0);
        }

        if (gamepad2.right_trigger > 0.4){
            robot.shooter.nectarMotor.setVelocity(tempNectarVelocity);
           // robot.shooter.nectarMotor.setVelocity(Shooter.NECTAR_MOTOR_VELOCITY);

        }
        else {
            robot.shooter.nectarMotor.setPower(0.0);
        }

        if (gamepad2.left_bumper) {
            robot.shooter.pollenServo.setPosition(Shooter.POLLEN_SERVO_OPEN);
        }
        else {
            robot.shooter.pollenServo.setPosition(Shooter.POLLEN_SERVO_CLOSED);
        }

        if (gamepad2.right_bumper) {
            robot.shooter.nectarServo.setPosition(Shooter.NECTAR_SERVO_OPEN);
        }
        else {
            robot.shooter.nectarServo.setPosition(Shooter.NECTAR_SERVO_CLOSED);
        }

        if (gamepad1.triangleWasPressed()) {
            robot.drivetrain.pinPoint.setHeading(0.0,AngleUnit.RADIANS);
        }

        if (gamepad2.dpadUpWasPressed()) {
            // += is shorthand for tempPollenVelocity = tempPollenVelocity + inc
            if (gamepad2.right_trigger > 0.4) {
                tempNectarVelocity += inc;
                //p += inc;
                //pidfC.p = p;
                //robot.shooter.nectarMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfC);
            }

            if (gamepad2.left_trigger >0.4) {
               tempPollenVelocity += inc;

            }
        }

        if (gamepad2.dpadDownWasPressed()) {
            if (gamepad2.right_trigger >0.4) {
                tempNectarVelocity -= inc;
                //p -= inc;
                //pidfC.p = p;
                //robot.shooter.nectarMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfC);
            }

            if (gamepad2.left_trigger > 0.4) {
                tempPollenVelocity -= inc;
            }

        }

        if (gamepad2.dpadLeftWasPressed()) {
            inc /= 10.0;
        }

        if (gamepad2.dpadRightWasPressed()) {
            inc *= 10.0;
        }





    }


}
