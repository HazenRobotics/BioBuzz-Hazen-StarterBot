package org.firstinspires.ftc.teamcode.auto.blue;

import static com.pedropathing.api.Paths.curve;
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

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.AutoUtils;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;


@Autonomous
public class FullBlue extends OpMode {

    Follower follower;
    PoseFactory poseFactory = PoseFactory.degrees();

    AutoUtils autoUtils;

    Pose startPose = poseFactory.of(81.5, 132.92, -90);
    Pose shootPose = poseFactory.of(81.5, 121.45,-90);
    Pose flowerPose = poseFactory.of(125, 90.16, 180);
    Pose backUpPose = poseFactory.of(118.5, 95.16, 180);
    Pose shoot2ControlPose = poseFactory.of(132.25, 38.27, 0);
    Pose shootPose2 = poseFactory.of(81.5, 20.12, 90);
    Pose parkPose = poseFactory.of(131.31, 42.46, 90);


    private Path startToShoot() {
        return line(startPose, shootPose).linear(startPose, shootPose);
    }

    private Path shootToFlower() {
        return line(shootPose, flowerPose).linear(shootPose, flowerPose);
    }

    private Path flowerToBackUp() {
        return line(flowerPose, backUpPose).linear(flowerPose, backUpPose);
    }

    private Path backUpToShoot2() {
        return curve(backUpPose, shoot2ControlPose, shootPose2).linear(backUpPose, shootPose2);
    }

    private Path shoot2ToPark() {
        return line(shootPose2, parkPose).linear(shootPose2, parkPose);
    }






    private Command routine() {
        return sequential(
                autoUtils.powerUpLauncher,
                autoUtils.shootThree,
                follow(follower, startToShoot()),
                autoUtils.shovelDown,
                follow(follower, shootToFlower()),
                autoUtils.intakeFlower,
                follow(follower, flowerToBackUp()),
                autoUtils.shovelUp,
                follow(follower, backUpToShoot2()),
                autoUtils.powerUpLauncher,
                autoUtils.lastShoot,
                follow(follower, shoot2ToPark()),
                autoUtils.powerDownLauncher
        );
    }


    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);

        autoUtils = new AutoUtils(hardwareMap);

        autoUtils.launcher.changeVelocity(Launcher.VelocityTable.MID_FAR);
        autoUtils.launcher.updateTargetVelocity();
    }

    public void start() {
        schedule(routine());
    }


    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        if (Scheduler.isScheduled(follow(follower,backUpToShoot2()))) {
            autoUtils.launcher.changeVelocity(Launcher.VelocityTable.MID_CLOSE);
            autoUtils.launcher.updateTargetVelocity();
        }

        telemetry.addData("right launcher current velocity", autoUtils.launcher.getRightVelocity());
        telemetry.addData("left launcher current velocity", autoUtils.launcher.getLeftVelocity());
        telemetry.addData("target Velocity", autoUtils.launcher.target_velocity);
        telemetry.addData("is target Velocity", autoUtils.launcher.isTargetVelocity());
        telemetry.addData("current for left launcher", autoUtils.launcher.getLeftCurrent());
        telemetry.addData("current for right launcher", autoUtils.launcher.getRightCurrent());
        telemetry.addData("balls shot", autoUtils.shot);
        telemetry.update();
    }
}
