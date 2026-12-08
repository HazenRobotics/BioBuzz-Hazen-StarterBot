package org.firstinspires.ftc.teamcode.teleOP;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.AprilTagDetector;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Shovel;
import org.firstinspires.ftc.teamcode.subsystems.Windmill;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;

@TeleOp
public class MainTeleOP extends LinearOpMode {

    final String NORTH_RED_CLUSTER = "RED AUDIENCE";
    final String SOUTH_RED_CLUSTER = "RED SCORING";
    final String NORTH_BLUE_CLUSTER = "BLUE SCORING";
    final String SOUTH_BLUE_CLUSTER = "BLUE AUDIENCE";

    enum SystemState {
        IDLE,
        INTAKE,
        SHOOT,
        REVERSE
    }

    SystemState systemState;

     public enum ClusterToTrack {
        RED,
        BLUE,
        NONE
    }

    ClusterToTrack clusterToTrack;

    final String[] blueClusters = {NORTH_BLUE_CLUSTER, SOUTH_BLUE_CLUSTER};
    final String[] redClusters = {NORTH_RED_CLUSTER, SOUTH_RED_CLUSTER};

    Drive drive;
    Intake intake;
    Windmill windmill;
    Launcher launcher;
    Shovel shovel;
    AprilTagDetector aprilTagDetector = new AprilTagDetector();

    AprilTagPoseFtc pos;

    @Override
    public void runOpMode() throws InterruptedException {
        drive = new Drive(hardwareMap);
        intake = new Intake(hardwareMap);
        windmill = new Windmill(hardwareMap);
        launcher = new Launcher(hardwareMap);
        shovel = new Shovel(hardwareMap);

        aprilTagDetector.init(hardwareMap, telemetry);
        clusterToTrack = ClusterToTrack.NONE;
        systemState = SystemState.IDLE;

        double forward;
        double strafe;
        double rotate;

        waitForStart();
        shovel.fold();

        while (opModeIsActive()) {
            aprilTagDetector.update();

            forward = gamepad1.left_stick_y;
            strafe = -gamepad1.left_stick_x;
            rotate = -gamepad1.right_stick_x;
            drive.drive(forward, rotate, strafe);

//            if (aprilTagDetector.getClusterByName(NORTH_RED_CLUSTER) != null) {
//                pos = aprilTagDetector.getPos(NORTH_RED_CLUSTER);
//                checkShot();
//            } else if (aprilTagDetector.getClusterByName(SOUTH_RED_CLUSTER) != null) {
//                southRedPos = aprilTagDetector.getPos(SOUTH_RED_CLUSTER);
//                checkShot();
//            } else if (aprilTagDetector.getClusterByName(NORTH_BLUE_CLUSTER) != null) {
//                northBluePos = aprilTagDetector.getPos(NORTH_BLUE_CLUSTER);
//                checkShot();
//            } else if (aprilTagDetector.getClusterByName(SOUTH_BLUE_CLUSTER) != null) {
//                southBluePos = aprilTagDetector.getPos(SOUTH_BLUE_CLUSTER);
//                checkShot();
//            }

            if (clusterToTrack == ClusterToTrack.RED) {
                if (aprilTagDetector.getClusterByName(redClusters[0]) != null)
                    pos = aprilTagDetector.getPos(redClusters[0]);
            }

            updateActions();
            launcher.startLauncher();
            updateState();


            telemetry.addData("shooting position", launcher.velocityTable);
            telemetry.addData("right launcher current velocity", launcher.getRightVelocity());
            telemetry.addData("left launcher current velocity", launcher.getLeftVelocity());
            telemetry.addData("target Velocity", launcher.target_velocity);
            telemetry.addData("is target Velocity", launcher.isTargetVelocity());
            telemetry.addData("shovel Pos", shovel.getPosition());
            telemetry.addData("Cluster being tracked", clusterToTrack);
            telemetry.addData("current for left launcher", launcher.getLeftCurrent());
            telemetry.addData("current for right launcher", launcher.getRightCurrent());
            telemetry.addData("Did robot just shoot", launcher.justShot());
            telemetry.update();
        }

    }

    public void checkShot() {
        if (pos.y < 50 && pos.y > 43) { // TODO: These values need some tweaking
            launcher.changeVelocity(Launcher.VelocityTable.MID_FAR);
        } else if (pos.y > 41) {
            launcher.changeVelocity(Launcher.VelocityTable.MID_CLOSE);
        } else {
            launcher.changeVelocity(Launcher.VelocityTable.CANNOT_SHOOT);
        }
        launcher.updateTargetVelocity();
        telemetry.addData("the velocity of enum constant", launcher.velocityTable.getVelocity());
        telemetry.addData("y", pos.y);
        telemetry.addData("yaw", pos.yaw);
        telemetry.addData("bearing", pos.bearing);
    }

    public void updateState() {
        switch (systemState) {
            case IDLE:
                intake.stopIntake();
                intake.stopIntakeWheels();
               // launcher.stopLauncher();
                windmill.stopWindmill();
                break;
            case INTAKE:
                intake.startIntake();
                intake.startIntakeWheels();
                windmill.stopWindmill();
                //launcher.stopLauncher();
                break;
//            case SHOOT:
//                launcher.startLauncher();
//                if (launcher.isTargetVelocity()) {
//                    windmill.startWindmill();
//                }
//                else {
//                    windmill.stopWindmill();
//                }
//                break;
            case REVERSE:
                intake.intakeReverse();
                //launcher.stopLauncher();
                break;
        }
    }

    public void updateActions() {
        if (gamepad1.rightBumperWasPressed()) {
            systemState = SystemState.INTAKE;
        }
        if (gamepad1.left_trigger > 0.1) {
            windmill.startWindmill();
        } else {
            windmill.stopWindmill();
        }
        if (gamepad1.bWasPressed()) {
            systemState = SystemState.IDLE;
        }
        if (gamepad1.xWasPressed()) {
            systemState = SystemState.REVERSE;
        }

        if (gamepad1.rightTriggerWasPressed()) {
            shovel.toggle();
        }
        if (gamepad1.yWasPressed()) {
            windmill.toggleKicker();
        }

        if (gamepad2.xWasPressed()) {
            clusterToTrack = ClusterToTrack.BLUE;
        } else if (gamepad2.bWasPressed()) {
            clusterToTrack = ClusterToTrack.RED;
        }
    }
}
