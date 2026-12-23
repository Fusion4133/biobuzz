package org.firstinspires.ftc.teamcode.DriveTrains;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineCommand;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineCommands;
import org.firstinspires.ftc.teamcode.StateMachine.StateMachineDriveCommand;
import org.firstinspires.ftc.teamcode.Tools.OdoLogger;
import org.firstinspires.ftc.teamcode.Tools.Vector;


public class OdoMecDrive extends MecDrive {
    public DcMotor odoPodLeft, odoPodRight, odoPodMid;

    public StateMachineDriveCommand currentDriveCommand;
    
    public GoBildaPinpointDriver pinPoint;

    public Pose2D pose2D;
    public enum VectorFollow {
        xVector,
        yVector
    }


    //constants for odometry, measurements in centimeters
    static double L = 35.50 ; //length between left and right pod
    static double B = 0.2 ;// how far back the horizontal pod is from the middle of robot 0.635
    static double R = 2.4 ; //radius of the odometry wheels
    static double N  = 2000 ; // encoder ticks

    static double odoTicksPerCm = N / (2.0 * Math.PI * R);
    static double odoCmPerTick = (2.0 * Math.PI * R) / N;

    double vectorStart;
    double thetaStart;
    public Vector START_POS = new Vector (); //xy theta
    public Vector pos = new Vector();


    double currentRightPosition = 0;
    double currentLeftPosition = 0;
    double currentMidPosition = 0;
    double oldRightPosition = 0;
    double oldLeftPosition = 0;
    double oldMidPosition = 0;

    public double driveOdoTargetPos;

    double powerAdjust = 0.1;
    double angularAdjust = 0.81; //.51
    double adjustFactor = 1.0;
    VectorFollow vectorFollow;


    public boolean turnIsComplete;
    public boolean xIsComplete;
    public boolean yIsComplete;

    public double mValue;

    public double originalX = 0;
    public double originalY = 0;
    public double originalTheta = 0;
    public double adjustedTheta;

    //TODO
    public static final double rampDownDistance = 25.0;
    public static final double minimumMotorPower = 0.20;

    public ElapsedTime driveTimer = new ElapsedTime();
    //This is to display telemetry for odometry values in autonomous
    public OdoLogger odoLogger = new OdoLogger();


    public void fieldCentricDrive(double xInput, double yInput, double turnInput, double thetaInput, boolean driveModeHigh){
        double newX = xInput * Math.cos(pinPoint.getPosition().getHeading(AngleUnit.RADIANS)) + yInput * Math.sin(pinPoint.getPosition().getHeading(AngleUnit.RADIANS));
        double newY = yInput * Math.cos(pinPoint.getPosition().getHeading(AngleUnit.RADIANS)) - xInput * Math.sin(pinPoint.getPosition().getHeading(AngleUnit.RADIANS));


        setDrivePowers(newY + newX + turnInput, newY - newX + turnInput, newY - newX - turnInput, newY + newX - turnInput);

    }


    public void driveInit(HardwareMap hwMap, Telemetry telem) {
        super.driveInit(hwMap, telem);


        pinPoint = hwMap.get(GoBildaPinpointDriver.class, "pinpoint");

        //TODO get numbers
        pinPoint.setOffsets(0.0, 14.5, DistanceUnit.CM);
        pinPoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinPoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinPoint.resetPosAndIMU();

//        pinPoint.getHeading(AngleUnit.RADIANS);

//        pinPoint.setPosition(new Pose2D(DistanceUnit.CM, 0, 0, AngleUnit.RADIANS, 0));

    }

    public void initOdoPos(double startx, double starty, double startTheta){
       // pinPoint.update();

//        originalX = startx;
//        originalY = starty;
//        originalTheta = startTheta;

        pinPoint.setPosition(new Pose2D(DistanceUnit.CM, startx, starty, AngleUnit.RADIANS, startTheta));
        //pinPoint.setHeading(originalTheta, AngleUnit.RADIANS);
        //pinPoint.setPosX(originalX, DistanceUnit.CM);
        //pinPoint.setPosY(originalY, DistanceUnit.CM);
//        pose2D = pinPoint.getPosition();
//        pos.x = pinPoint.getPosition().getX(DistanceUnit.CM);
//        pos.y = pinPoint.getPosition().getY(DistanceUnit.CM);
//        pos.theta = pinPoint.getPosition().getHeading(AngleUnit.RADIANS);
        pos.x = startx;
        pos.y = starty;
        pos.theta = startTheta;
    }

    public void turnStartOdo(double iPower, double iHeading, TurnDirection iDir){
        //Heading negative if turning left, positive if turning right
        if (iDir == TurnDirection.RIGHTSPIN){
            setDrivePowers(iPower, iPower, -iPower, -iPower);
            currentDriveState = DriveState.TURNINGRIGHT;
        } else if (iDir == TurnDirection.LEFTSPIN){
            setDrivePowers(-iPower, -iPower, iPower, iPower);
            currentDriveState = DriveState.TURNINGLEFT;
        }

        driveOdoTargetPos = iHeading;
    }

    public void odoLogic(){

        pinPoint.update();
        pose2D = pinPoint.getPosition();

        pos.x = pose2D.getX(DistanceUnit.CM);
        pos.y = pose2D.getY(DistanceUnit.CM);
        pos.theta = pinPoint.getHeading(UnnormalizedAngleUnit.RADIANS);
        adjustedTheta = pinPoint.getHeading(AngleUnit.RADIANS);



    }

    public void driveOdoAdjust (double iPower){
        double mx = 0.0;

        telem.addData("Theta", pos.theta);
        telem.addData("Theta Start", thetaStart);
        telem.addData("Y Vector", pos.y);
        telem.addData("Vector Start", vectorStart);
        // telem.addData("power adjust", powerAdjust);
        // telem.addData("angular adjust", angularAdjust);
        telem.addData("leftOdo", -odoPodLeft.getCurrentPosition());
        telem.addData("rightOdo", odoPodRight.getCurrentPosition());

        if (Math.abs(pos.theta - thetaStart) > 0.05){
            mx = angularAdjust * (pos.theta - thetaStart);
            setDrivePowers(iPower + mx, iPower+ mx, iPower - mx, iPower - mx);
            telem.addData("mx:", mx);
        } else if (vectorFollow == VectorFollow.yVector && Math.abs(pos.x - vectorStart) > 1){
            mx = powerAdjust * (pos.x - vectorStart);
            setDrivePowers(iPower - mx, iPower + mx,  iPower + mx, iPower - mx);
            telem.addData("mx:", mx);
        } else if (vectorFollow == VectorFollow.xVector && Math.abs(pos.y - vectorStart) > 1){
            mx = powerAdjust * (pos.y - vectorStart)*(-1.0);
            setDrivePowers(iPower - mx, iPower + mx,  iPower + mx, iPower - mx);
            telem.addData("mx:", mx);
        }

        odoLogger.addLog(-odoPodLeft.getCurrentPosition(), odoPodRight.getCurrentPosition(), -odoPodMid.getCurrentPosition(), mx, pos, vectorStart, thetaStart);
        telem.update();
    }

    public void driveStartOdo(double iPower, double iDist, DriveDirection iDir, Vector startVector) {
        driveStartOdo(iPower, iDist, iDir, startVector,false);
    }

    public void driveStartOdo(double iPower, double iDist, DriveDirection iDir, Vector startVector, boolean isRampingDown) {
        int startPos = primaryDriveEncoder.getCurrentPosition();
        thetaStart = startVector.theta;
        double adjustedTheta = startVector.theta;

        adjustedTheta = adjustedTheta % (2.0 * Math.PI);
        if (adjustedTheta < 0.0){
            adjustedTheta += (2.0 * Math.PI);
        }

        if (adjustedTheta <= .17 || adjustedTheta >= 6.11){
            adjustFactor = 1.0;
            vectorStart = startVector.y;
            vectorFollow = VectorFollow.xVector;
        } else if (adjustedTheta <= 3.31 && adjustedTheta >=2.97){
            adjustFactor = -1.0;
            vectorStart = startVector.y;
            vectorFollow = VectorFollow.xVector;
        } else if (adjustedTheta <= 1.74 && adjustedTheta >= 1.4){
            adjustFactor = 1.0;
            vectorStart = startVector.x;
            vectorFollow = VectorFollow.yVector;
        } else if (adjustedTheta <= 4.88 && adjustedTheta >= 4.54){
            adjustFactor = -1.0;
            vectorStart = startVector.x;
            vectorFollow = VectorFollow.yVector;
        }

        powerAdjust = adjustFactor * 0.08;

        if (iDir == DriveDirection.FORWARD) {
            setDrivePowers(iPower,iPower,iPower,iPower);
            driveEncTargetPos = (int) (startPos - (iDist * odoTicksPerCm));
            //driveEncTargetPos = (int) (startPos - (iDist * odoTicksPerCm));
            currentDriveState = DriveState.DRIVINGFORWARD;
            if (isRampingDown){
                rampDownTargetPos = (int) (startPos - ((iDist - rampDownDist) * odoTicksPerCm));
                mValue = finalDrivePower - iPower / (double) (driveEncTargetPos - rampDownTargetPos);
            }else {
                rampDownTargetPos = driveEncTargetPos;
            }

        } else if (iDir == DriveDirection.BACKWARD) {
            setDrivePowers(-iPower,-iPower,-iPower,-iPower);
            driveEncTargetPos = (int) (startPos + (iDist * odoTicksPerCm));
            //driveEncTargetPos = (int) (startPos + (iDist * odoTicksPerCm));
            currentDriveState = DriveState.DRIVINGBACKWARD;
            if (isRampingDown){
                rampDownTargetPos = (int) (startPos + ((iDist - rampDownDist) * odoTicksPerCm));
                mValue = finalDrivePower - iPower / (double) (driveEncTargetPos - rampDownTargetPos);
            }else {
                rampDownTargetPos = driveEncTargetPos;
            }
        }

    }

    public void driveOdo (double iPower, double iDist, DriveDirection iDir, Vector startVector) throws InterruptedException {
        driveStartOdo(iPower, iDist, iDir, startVector);

        if (iDir == DriveDirection.FORWARD) {
            while (primaryDriveEncoder.getCurrentPosition() < driveEncTargetPos) {
                driveOdoAdjust(iPower);
            }
        } else {
            while (primaryDriveEncoder.getCurrentPosition() > driveEncTargetPos){
                driveOdoAdjust(-iPower);
            }
        }

        stopDriveMotors();
    }

    public void strafeStartOdo(double iPower, double iDist, StrafeDirection iDir, Vector startVector){
        int startPos = odoPodMid.getCurrentPosition();
        thetaStart = startVector.theta;
        double adjustedTheta = startVector.theta;

        adjustedTheta = adjustedTheta % (2.0 * Math.PI);
        if (adjustedTheta < 0.0){
            adjustedTheta += (2.0 * Math.PI);
        }

        if (adjustedTheta <= .17 || adjustedTheta >= 6.11){
            adjustFactor = 1.0;
            vectorStart = startVector.x;
            vectorFollow = VectorFollow.yVector;
        } else if (adjustedTheta <= 3.31 && adjustedTheta >=2.97){
            adjustFactor = -1.0;
            vectorStart = startVector.x;
            vectorFollow = VectorFollow.yVector;
        } else if (adjustedTheta <= 1.74 && adjustedTheta >= 1.4){
            adjustFactor = 1.0;
            vectorStart = startVector.y;
            vectorFollow = VectorFollow.xVector;
        } else if (adjustedTheta <= 4.88 && adjustedTheta >= 4.54){
            adjustFactor = -1.0;
            vectorStart = startVector.y;
            vectorFollow = VectorFollow.xVector;
        }

        powerAdjust = adjustFactor * 0.08;

        if (iDir == StrafeDirection.LEFTSTRAFE) {

            driveEncTargetPos = (startPos - (int) (iDist * odoTicksPerCm));
            setDrivePowers(-iPower, iPower, iPower, -iPower);
            currentDriveState = DriveState.STRAFINGLEFT;
        }else if (iDir == StrafeDirection.RIGHTSTRAFE) {

            driveEncTargetPos = (startPos + (int) (iDist * odoTicksPerCm));
            setDrivePowers(iPower, -iPower, -iPower, iPower);
            currentDriveState = DriveState.STRAFINGRIGHT;
        }
    }

    //TODO Strafe
    public void strafeOdoAdjust(double iPower){
        double mx = 0.0;

        //tolerance was 0.05
        if (Math.abs(pos.theta - thetaStart) > 0.1){
            mx = angularAdjust * (pos.theta - thetaStart);
            //setDrivePowers(-iPower + mx, iPower+ mx, iPower - mx, -iPower - mx);
            telem.addData("mx:", mx);
        } else if (vectorFollow == VectorFollow.yVector && Math.abs(pos.x - vectorStart) > 3){
            mx = powerAdjust * (pos.x - vectorStart);
            //setDrivePowers(-iPower - mx, iPower - mx,  iPower - mx, -iPower - mx);
            telem.addData("mx:", mx);
        } else if (vectorFollow == VectorFollow.xVector && Math.abs(pos.y - vectorStart) > 3){
            mx = powerAdjust * (pos.y - vectorStart);//*(-1.0);
            //setDrivePowers(-iPower - mx, iPower - mx,  iPower - mx, -iPower - mx);
            telem.addData("mx:", mx);
        }

    }

    public void strafeOdo (double iPower, double iDist, StrafeDirection iDir, Vector startVector) {
        strafeStartOdo(iPower, iDist, iDir, startVector);

        if (iDir == StrafeDirection.LEFTSTRAFE) {

            while (odoPodMid.getCurrentPosition() > driveEncTargetPos) {
                strafeOdoAdjust(iPower);
            }
        } else {
            while (odoPodMid.getCurrentPosition() < driveEncTargetPos) {
               strafeOdoAdjust(iPower);
            }
        }

        stopDriveMotors();
    }


    public void driveToPosOdo (double power, Vector destinationPosition){

        currentDriveState = DriveState.DRIVINGT0POS;

        double deltaX = destinationPosition.x - pos.x;
        double deltaY = destinationPosition.y - pos.y;
        double deltaTheta = AngleUnit.normalizeRadians(destinationPosition.theta) - pos.theta;

        if (deltaX == 0){
            deltaX = 0.0001;
        }
        if (deltaY == 0){
            deltaY = 0.0001;
        }

        double newTurn = power;
        if (deltaTheta > 0.0){
            newTurn *= -1.0;
        }

        if (Math.abs(deltaTheta) < 0.1){
            newTurn = 0.0;
            turnIsComplete = true;
        }
        else if(Math.abs(deltaTheta) < Math.PI/4) {
            newTurn *= 0.25;
            turnIsComplete = false;

        }
        else {
            turnIsComplete = false;
        }

        double driveTheta = Math.atan2(deltaY, deltaX);
        double distance = Math.hypot(deltaX, deltaY);

        double newForward = distance * Math.cos(driveTheta - pos.theta);
        double newStrafe = -distance * Math.sin(driveTheta - pos.theta);

        double scaleNormalizer = Math.max(Math.abs(newForward), Math.abs(newStrafe));
        newForward /= scaleNormalizer;
        newStrafe /= scaleNormalizer;

        double maxPower = power;
        if (Math.abs(distance) < 1.0) {
            xIsComplete = true;
            yIsComplete = true;
            newForward = 0.0;
            newStrafe = 0.0;

        }
        //TODO
        else if (Math.abs(distance) <rampDownDistance) {
           // maxPower = 0.25;
            maxPower = (((0.3 - minimumMotorPower) / (rampDownDistance)) * (Math.abs(distance))) + minimumMotorPower;


            xIsComplete = false;
            yIsComplete = false;
        }

        else {
            xIsComplete = false;
            yIsComplete = false;
        }

        driveMecanum(newForward, newStrafe, newTurn, maxPower); //if distance is closer, max power is lower
    }

    public void driveAboutPosOdo (double power, Vector destinationPosition){

        currentDriveState = DriveState.DRIVINGABOUTPOS;

        double deltaX = destinationPosition.x - pos.x;
        double deltaY = destinationPosition.y - pos.y;
        double deltaTheta = AngleUnit.normalizeRadians(destinationPosition.theta) - pos.theta;

        if (deltaX == 0){
            deltaX = 0.0001;
        }
        if (deltaY == 0){
            deltaY = 0.0001;
        }

        double newTurn = power;
        if (Math.abs(deltaTheta) < 0.2){
            newTurn = 0.0;
            turnIsComplete = true;
        }
        else if (deltaTheta > 0.0){
            newTurn *= -1.0;
            turnIsComplete = false;
        }
        else {
            turnIsComplete = false;
        }

        double driveTheta = Math.atan2(deltaY, deltaX);
        double distance = Math.hypot(deltaX, deltaY);

        double newForward = distance * Math.cos(driveTheta - pos.theta);
        double newStrafe = -distance * Math.sin(driveTheta - pos.theta);

        double scaleNormalizer = Math.max(Math.abs(newForward), Math.abs(newStrafe));
        newForward /= scaleNormalizer;
        newStrafe /= scaleNormalizer;

        double maxPower = power;
        if (Math.abs(distance) < 2.0) {
            xIsComplete = true;
            yIsComplete = true;
            newForward = 0.0;
            newStrafe = 0.0;

        }
        else {
            xIsComplete = false;
            yIsComplete = false;
        }

        driveMecanum(newForward, newStrafe, newTurn, maxPower); //if distance is closer, max power is lower
    }
    public void driveToOdo (double iPower, Vector finalVector){

        double dX = finalVector.x - pos.x;
        double dY = finalVector.y - pos.y;
        double driveTheta = Math.atan(dY/dX);
        double dTheta = pos.theta - finalVector.theta;
        double turnPower = 0.15 * iPower;


        if (dY < 0 ){
            driveTheta += Math.PI;

        }

        if (dTheta < 0){
            turnPower *= -1;

        }

        if (Math.abs(dTheta) <= 0.1){
            turnPower = 0;
            turnIsComplete = true;

        } else {
            turnIsComplete = false;

        }
        if (Math.abs(dX) <= 3){
            xIsComplete = true;

        } else {
            xIsComplete = false;

        }
        if (Math.abs(dY) <= 3){
            yIsComplete = true;

        } else {
            yIsComplete = false;

        }


//        if (dY > dX){
//            vectorFollow = VectorFollow.yVector;
//
//        }else {
//            vectorFollow = VectorFollow.xVector;
//
//        }
        //TODO name the powers properly
        double lfPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) + turnPower;
        double rfPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) + turnPower;
        double lbPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) - turnPower;
        double rbPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) - turnPower;


        double maxPower;

        if (Math.abs(lfPower) > Math.abs(rfPower) && Math.abs(lfPower) > Math.abs(lbPower) && Math.abs(lfPower) > Math.abs(rbPower)){
            maxPower = Math.abs(lfPower);

        } else if (Math.abs(lbPower) > Math.abs(rfPower) && Math.abs(lbPower) > Math.abs(rbPower)) {
            maxPower = Math.abs(lbPower);

        } else if (Math.abs(rbPower) > Math.abs(rfPower)) {
            maxPower = Math.abs(rbPower);

        } else {
            maxPower = Math.abs(rbPower);

        }

        currentDriveState = DriveState.DRIVINGT0POS;
        setDrivePowers((lfPower * iPower / maxPower), (rfPower * iPower / maxPower), (lbPower * iPower / maxPower), (rbPower * iPower / maxPower));

    }


    public void driveToOdoAdjustToTarget (double iPower, Vector finalVector){

        double dX = finalVector.x - pos.x;
        double dY = finalVector.y - pos.y;

        if (dX == 0){
            dX = 0.0001;
        }
        if (dY == 0){
            dY = 0.0001;
        }

       // double driveTheta = Math.atan(dY/dX);
        //TODO check the MATH.abs
        double dTheta = finalVector.theta - pos.theta;
        double turnPower = 1;

        if (dTheta > 0){
            turnPower *= -1;
        }

        double turnMx = 0.0;


        if (xIsComplete){
            if (Math.abs(dX) > 0){

            } else {
                //dX = 0.00001;
            }

        }


        if (Math.abs(dTheta) <= 0.025 || turnIsComplete){
            turnPower = 0;
            turnIsComplete = true;
        }
        //TODO check this value
        if (Math.abs(dY) < 1){
            yIsComplete = true;

        }
        if (Math.abs(dX) < 1){
            xIsComplete = true;
        }



        double xyAdjust;
        boolean xyDone;

        if (xIsComplete && yIsComplete){
            if (dX < 0.5 && dY < 0.5){
                xyAdjust = 0;
            }else {
                xyAdjust = 0.4;
            }

            xyDone = true;

        }else {
            xyAdjust = 1;
            xyDone = false;
        }

        telem.addData("turn:", turnIsComplete);
        telem.addData("y:", yIsComplete);
        telem.addData("x:", xIsComplete);

        if (Math.abs(pos.theta - thetaStart) > 0.01 &&  turnIsComplete){
            turnMx = angularAdjust * (pos.theta - finalVector.theta);
            if (Math.abs(turnMx) > 0.10 ){
                turnMx = 0.10;
            }

            telem.addData("turnMx:", turnMx);
        }

        double driveTheta = Math.atan(dY/dX);

        if (dX < 0 ){
            driveTheta += Math.PI;
        }

        if (Math.abs(dTheta) < Math.PI / 4){
            turnPower *= 0.25;
        }

        double rampNum = dY * dY + dX * dX;
        boolean readyRamp = false;

        if (Math.sqrt(rampNum) < 25.0 && !xyDone){
            xyAdjust *= 0.25;
            readyRamp = true;
//            if (xyAdjust * iPower < 0.15){
//                xyAdjust = 1;
//            }
        }

        //TODO name the powers properly

       /* double lfPower = Math.cos(driveTheta - pos.theta) * xyAdjust + Math.sin(driveTheta - pos.theta) * xyAdjust + turnPower + turnMx;
        double rfPower = Math.cos(driveTheta - pos.theta)* xyAdjust - Math.sin(driveTheta - pos.theta)* xyAdjust + turnPower + turnMx;
        double lbPower = Math.cos(driveTheta - pos.theta)* xyAdjust - Math.sin(driveTheta - pos.theta)* xyAdjust - turnPower - turnMx;
        double rbPower = Math.cos(driveTheta - pos.theta)* xyAdjust + Math.sin(driveTheta - pos.theta)* xyAdjust - turnPower - turnMx;

        if (driveTheta == 0) {

            lfPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) + turnPower;
            rfPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) + turnPower;
            lbPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) - turnPower;
            rbPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) - turnPower;
        }*/

        double newX = xyAdjust * Math.cos(driveTheta - pos.theta) + xyAdjust * Math.sin(driveTheta - pos.theta);
        double newY = xyAdjust * Math.cos(driveTheta - pos.theta) - xyAdjust * Math.sin(driveTheta - pos.theta);


        double lfPower = newY + newX + turnPower + turnMx;
        double lbPower = newY - newX + turnPower + turnMx;
        double rfPower = newY - newX - turnPower - turnMx;
        double rbPower = newY + newX - turnPower - turnMx;
/*
        if (driveTheta == 0) {

            lfPower = Math.sin(driveTheta + pos.theta) + Math.cos(driveTheta - pos.theta) + turnPower;
            lbPower = Math.sin(driveTheta + pos.theta) - Math.cos(driveTheta - pos.theta) + turnPower;
            rfPower = Math.sin(driveTheta + pos.theta) - Math.cos(driveTheta - pos.theta) - turnPower;
            rbPower = Math.sin(driveTheta + pos.theta) + Math.cos(driveTheta - pos.theta) - turnPower;
        }
*/

        double maxPower;

        if (Math.abs(lfPower) > Math.abs(rfPower) && Math.abs(lfPower) > Math.abs(lbPower) && Math.abs(lfPower) > Math.abs(rbPower)){
            maxPower = Math.abs(lfPower);

        } else if (Math.abs(lbPower) > Math.abs(rfPower) && Math.abs(lbPower) > Math.abs(rbPower)) {
            maxPower = Math.abs(lbPower);

        } else if (Math.abs(rbPower) > Math.abs(rfPower)) {
            maxPower = Math.abs(rbPower);

        } else {
            maxPower = Math.abs(rfPower);

        }

        if((xyDone || readyRamp)){

            maxPower = 1;
        }


        telem.addData("lf:", lfPower);
        telem.addData("lb:", lbPower);
        telem.addData("rf:", rfPower);
        telem.addData("rb:", rbPower);
        telem.addData("maxPower:", maxPower);
        telem.addData("turnPower:", turnPower);
        telem.addData("xycomplete:", xyAdjust);
        telem.addData("y:", pos.y);
        telem.addData("x:", pos.x);
        telem.addData("theta:", pos.theta);
        telem.addData("dY:", dY);
        telem.addData("dTheta:", dTheta);
        telem.addData("DX:", dX);
        setDrivePowers((lfPower * iPower / maxPower), (lbPower * iPower / maxPower), (rfPower * iPower / maxPower), (rbPower * iPower / maxPower));
        telem.update();
    }

    public void driveAboutOdoAdjustToTarget (double iPower, Vector finalVector){

        double dX = finalVector.x - pos.x;
        double dY = finalVector.y - pos.y;

        if (dX == 0){
            dX = 0.0001;
        }
        if (dY == 0){
            dY = 0.0001;
        }

        // double driveTheta = Math.atan(dY/dX);
        //TODO check the MATH.abs
        double dTheta = finalVector.theta - pos.theta;
        double turnPower = -1;

        if (dTheta > 0){
            turnPower *= -1;
        }

        if (Math.abs(dTheta) <= 0.1){
            turnPower = 0;
            turnIsComplete = true;

        } else {
            turnIsComplete = false;

        }
        if (Math.abs(dX) <= 3){
            xIsComplete = true;

        } else {
            xIsComplete = false;

        }
        if (Math.abs(dY) <= 3){
            yIsComplete = true;

        } else {
            yIsComplete = false;

        }

        double turnMx = 0.0;

        if (Math.abs(dTheta) <= 0.025 || turnIsComplete){
            turnPower = 0;
            turnIsComplete = true;
        }
        //TODO check this value
        if (Math.abs(dY) < 10){
            yIsComplete = true;

        }
        if (Math.abs(dX) < 10){
            xIsComplete = true;
        }



        double xyAdjust;
        boolean xyDone;

        if (xIsComplete && yIsComplete){
            if (dX < 0.5 && dY < 0.5){
                xyAdjust = 0;
            }else {
                xyAdjust = 0.4;
            }

            xyDone = true;

        }else {
            xyAdjust = 1;
            xyDone = false;
        }

        telem.addData("turn:", turnIsComplete);
        telem.addData("y:", yIsComplete);
        telem.addData("x:", xIsComplete);

        if (Math.abs(pos.theta - thetaStart) > 0.01 &&  turnIsComplete){
            turnMx = angularAdjust * (pos.theta - finalVector.theta);
            if (Math.abs(turnMx) > 0.10 ){
                turnMx = 0.10;
            }

            telem.addData("turnMx:", turnMx);
        }

        double driveTheta = Math.atan(dY/dX);

        if (dX < 0 ){
            driveTheta += Math.PI;
        }


        //TODO name the powers properly

        double lfPower = Math.cos(driveTheta - pos.theta) * xyAdjust + Math.sin(driveTheta - pos.theta) * xyAdjust + turnPower + turnMx;
        double rfPower = Math.cos(driveTheta - pos.theta)* xyAdjust - Math.sin(driveTheta - pos.theta)* xyAdjust + turnPower + turnMx;
        double lbPower = Math.cos(driveTheta - pos.theta)* xyAdjust - Math.sin(driveTheta - pos.theta)* xyAdjust - turnPower - turnMx;
        double rbPower = Math.cos(driveTheta - pos.theta)* xyAdjust + Math.sin(driveTheta - pos.theta)* xyAdjust - turnPower - turnMx;

        if (driveTheta == 0) {

            lfPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) + turnPower;
            rfPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) + turnPower;
            lbPower = Math.cos(driveTheta + pos.theta) - Math.sin(driveTheta - pos.theta) - turnPower;
            rbPower = Math.cos(driveTheta + pos.theta) + Math.sin(driveTheta - pos.theta) - turnPower;
        }

        double maxPower;

        if (Math.abs(lfPower) > Math.abs(rfPower) && Math.abs(lfPower) > Math.abs(lbPower) && Math.abs(lfPower) > Math.abs(rbPower)){
            maxPower = Math.abs(lfPower);

        } else if (Math.abs(lbPower) > Math.abs(rfPower) && Math.abs(lbPower) > Math.abs(rbPower)) {
            maxPower = Math.abs(lbPower);

        } else if (Math.abs(rbPower) > Math.abs(rfPower)) {
            maxPower = Math.abs(rbPower);

        } else {
            maxPower = Math.abs(rfPower);

        }



        telem.addData("lf:", lfPower);
        telem.addData("lb:", lbPower);
        telem.addData("rf:", rfPower);
        telem.addData("rb:", rbPower);
        telem.addData("maxPower:", maxPower);
        telem.addData("turnPower:", turnPower);
        telem.addData("xycomplete:", xyAdjust);
        telem.addData("y:", pos.y);
        telem.addData("x:", pos.x);
        telem.addData("theta:", pos.theta);
        telem.addData("dY:", dY);
        telem.addData("dTheta:", dTheta);
        telem.addData("DX:", dX);
        setDrivePowers((lfPower * iPower / maxPower), (rfPower * iPower / maxPower), (lbPower * iPower / maxPower), (rbPower * iPower / maxPower));
        telem.update();
    }


    public void checkDriveState(StateMachineCommands commandList) {
        //TODO let the orchestrator (BioBuzzRobot) handle end of file and next commands
        //if (commandList.currentOption >= commandList.stateMachineCommands.size() && currentDriveState == MecDrive.DriveState.STOPPED) {
           // break;
       // }

        switch (currentDriveState) {
            case STOPPED:
                //waitingOnDrive = false;
                if (commandList.getCurrentType() == StateMachineCommand.SystemTypes.DRIVE) {

                    currentDriveCommand = commandList.getDriveCommand();

                    switch (currentDriveCommand.command) {
                        case DRIVEFORWARD:
                            driveStartOdo(currentDriveCommand.power, currentDriveCommand.distance, MecDrive.DriveDirection.FORWARD, currentDriveCommand.startVector);
                            break;
                        case DRIVEBACKWARD:
                            driveStartOdo(currentDriveCommand.power, currentDriveCommand.distance, MecDrive.DriveDirection.BACKWARD, currentDriveCommand.startVector);
                            break;
                        case TURNRIGHT:
                            turnStartOdo(currentDriveCommand.power, currentDriveCommand.distance, MecDrive.TurnDirection.RIGHTSPIN);
                            break;
                        case TURNLEFT:
                            turnStartOdo(currentDriveCommand.power, currentDriveCommand.distance, MecDrive.TurnDirection.LEFTSPIN);
                            break;
                        case DRIVETOPOS:
                            driveToPosOdo(currentDriveCommand.power, currentDriveCommand.finalVector);
                            break;
                        case DRIVEABOUTPOS:
                            driveAboutPosOdo(currentDriveCommand.power, currentDriveCommand.finalVector);
                            break;
                        case DRIVETIME:
                            driveTimer.reset();
                            setDrivePowers(currentDriveCommand.power, currentDriveCommand.power, currentDriveCommand.power, currentDriveCommand.power);
                            currentDriveState = DriveState.DRIVINGTIME;
                            break;

                        case STRAFETIME:
                            //programmed so a positive strafes right and negative strafes left
                            driveTimer.reset();
                            setDrivePowers(currentDriveCommand.power, -currentDriveCommand.power, -currentDriveCommand.power, currentDriveCommand.power);
                            currentDriveState = DriveState.STRAFINGTIME;
                            break;
                    }


                }


                break;

            case DRIVINGFORWARD:
                if (primaryDriveEncoder.getCurrentPosition() < driveEncTargetPos) {
                    setDrivePowers(0, 0, 0, 0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                } else {
                    driveOdoAdjust(currentDriveCommand.power);
                }
                break;
            case DRIVINGBACKWARD:
                if (primaryDriveEncoder.getCurrentPosition() > driveEncTargetPos) {
                    setDrivePowers(0, 0, 0, 0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                } else {
                    driveOdoAdjust(-currentDriveCommand.power);
                }
                break;
            case TURNINGLEFT:
                if (pos.theta > driveOdoTargetPos) {
                    setDrivePowers(0, 0, 0, 0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                }
                break;
            case TURNINGRIGHT:
                if (pos.theta < driveOdoTargetPos) {
                    setDrivePowers(0, 0, 0, 0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                }
                break;
            case DRIVINGT0POS:
                if (turnIsComplete && xIsComplete && yIsComplete){
                    setDrivePowers(0, 0,0,0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                } else {
                    driveToPosOdo(currentDriveCommand.power, currentDriveCommand.finalVector);

                }
                break;
            case DRIVINGABOUTPOS:
                if (turnIsComplete && xIsComplete && yIsComplete){
                    setDrivePowers(0, 0,0,0);
                    currentDriveState = MecDrive.DriveState.STOPPED;
                } else {
                    driveAboutPosOdo(currentDriveCommand.power, currentDriveCommand.finalVector);

                }
                break;
            case DRIVINGTIME:
                if (driveTimer.milliseconds() > currentDriveCommand.distance){
                    setDrivePowers(0.0, 0.0, 0.0, 0.0);
                    currentDriveState = DriveState.STOPPED;

                }
                break;
            case STRAFINGTIME:
                if (driveTimer.milliseconds() > currentDriveCommand.distance) {
                    setDrivePowers(0.0, 0.0, 0.0, 0.0);
                    currentDriveState = DriveState.STOPPED;
                }
                break;
        }



    }




}
