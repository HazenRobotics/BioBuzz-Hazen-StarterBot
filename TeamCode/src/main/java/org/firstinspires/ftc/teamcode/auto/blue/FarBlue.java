package org.firstinspires.ftc.teamcode.auto.blue;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.AprilTagDetector;
import org.firstinspires.ftc.teamcode.subsystems.AutoUtils;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;


@Autonomous
public class FarBlue extends OpMode {

    Follower follower;
    PoseFactory poseFactory = PoseFactory.degrees();

    enum State {
        IDLE,
        START,
        RUNNING
    }

    State state;

    AprilTagDetector aprilTagDetector = new AprilTagDetector();

    AutoUtils autoUtils;

    AprilTagClusterDetection cluster;

    ElapsedTime autoTime = new ElapsedTime();


    private final String clusterName = "BLUE AUDIENCE";

    private boolean hasStarted;

    Pose startPose = poseFactory.of(80.9, 9.23, 90);
    Pose forwardPose = poseFactory.of(80.9, 27.69, 90);
    Pose flowerAlignPose = poseFactory.of(94.54, 27.69, 90);
    Pose flowerPose = poseFactory.of(92.5, 13, 90);
    Pose parkPose = poseFactory.of(130.6, 25.04, 90);

    Path startToForward() {
        return line(startPose, forwardPose).linear(startPose, forwardPose);
    }

    Path forwardToAlign() {
        return line(forwardPose, flowerAlignPose).linear(forwardPose, flowerAlignPose);
    }

    Path alignToFlower() {
        return line(flowerAlignPose, flowerPose).linear(flowerAlignPose, flowerPose);
    }

    Path flowerToAlign() {
        return line(flowerPose, flowerAlignPose).linear(flowerPose, flowerAlignPose);
    }

    Path alignToStart() {
        return line(flowerAlignPose, startPose).linear(flowerAlignPose, startPose);
    }

    Path forwardToPark() {
        return line(forwardPose, parkPose).linear(forwardPose, parkPose);
    }

    private Command routine() {
        return sequential(
                autoUtils.powerUpLauncher,
                autoUtils.lastShoot,
                autoUtils.powerDownLauncher,
                follow(follower, startToForward()),
                follow(follower, forwardToAlign()),
                autoUtils.shovelDown,
                follow(follower, alignToFlower()),
                autoUtils.intakeFlower,
                follow(follower, flowerToAlign()),
                autoUtils.shovelUp,
                follow(follower, alignToStart()),
                autoUtils.powerUpLauncher,
                autoUtils.lastShoot,
                autoUtils.powerDownLauncher,
                follow(follower, startToForward()),
                follow(follower, forwardToPark())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        hasStarted = false;
        state = State.IDLE;

        autoUtils = new AutoUtils(hardwareMap);
        aprilTagDetector.init(hardwareMap, telemetry);

        autoUtils.launcher.changeVelocity(Launcher.VelocityTable.MID_FAR);
        autoUtils.launcher.updateTargetVelocity();
    }

    public void start() {
        autoTime.reset();
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        aprilTagDetector.update();

        cluster = aprilTagDetector.getClusterByName(clusterName);

        if (autoTime.seconds() >= 25) {
            // TODO: add code to stop whatever is happening and go park
        }

        if (cluster.metadata != null) {
            if (cluster.metadata.name.equals(clusterName) && !hasStarted) {
                state = State.START;
                hasStarted = true;
            }
        }

        switch (state) {
            case IDLE:
            case RUNNING:
                break;
            case START:
                schedule(routine());
                state = State.RUNNING;
                break;
        }

        telemetry.addData("right launcher current velocity", autoUtils.launcher.getRightVelocity());
        telemetry.addData("left launcher current velocity", autoUtils.launcher.getLeftVelocity());
        telemetry.addData("target Velocity", autoUtils.launcher.target_velocity);
        telemetry.addData("is target Velocity", autoUtils.launcher.isTargetVelocity());
        telemetry.addData("balls shot", autoUtils.shot);
        telemetry.addData("time", autoTime.seconds());
        telemetry.update();

    }
}
