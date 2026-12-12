package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

public class AutoUtils {


    public Windmill windmill;
    public Launcher launcher;
    public Intake intake;
    public Shovel shovel;

    ElapsedTime timer = new ElapsedTime();

    public int shot = 0;
    boolean didShoot;

    public AutoUtils(HardwareMap HW) {
        windmill = new Windmill(HW);
        launcher = new Launcher(HW);
        intake = new Intake(HW);
        shovel = new Shovel(HW);
    }

    public Command shootThree = Command.build() // TO DO: test to make sure robot actually shoots three balls
            .setStart(() -> {
                timer.reset();
                windmill.toDefault();
                shot = 0;
            })
            .setExecute(() -> {
                if (launcher.isTargetVelocity()) {
                    windmill.startWindmill();
                }


                if (!launcher.didJustShoot() && timer.seconds() >= 2) {
                    windmill.toPush();
                }

                if (launcher.didJustShoot()) {
                    windmill.stopWindmill();
                    didShoot = true;
                }
                else {
                    if (didShoot && timer.seconds() >= 1.5) {
                        shot++;
                        didShoot = false;
                    }
                }

            })
            .setDone(() -> shot >= 3 && timer.seconds() >= 6)
            .setEnd(endCondition -> {
                windmill.stopWindmill();
            });

    public Command lastShoot = Command.build() // TO DO: test to make sure robot actually shoots three balls
            .setStart(() -> {
                timer.reset();
                windmill.toDefault();
                shot = 0;
            })
            .setExecute(() -> {
                if (launcher.isTargetVelocity()) {
                    windmill.startWindmill();
                }


                if (!launcher.didJustShoot() && timer.seconds() >= 2) {
                    windmill.toPush();
                }

                if (launcher.didJustShoot()) {
                    windmill.stopWindmill();
                    didShoot = true;
                }
                else {
                    if (didShoot && timer.seconds() >= 1.5) {
                        shot++;
                        didShoot = false;
                    }
                }

            })
            .setDone(() -> shot >= 3 || timer.seconds() >= 4)
            .setEnd(endCondition -> {
                windmill.stopWindmill();
            });

    public Command intakeFlower = Command.build()
            .setStart(() -> {
                timer.reset();
                windmill.toDefault();
            })
            .setExecute(() -> {
                intake.startIntake();
                intake.startIntakeWheels();
            })
            .setDone(() -> timer.seconds() >= 2)
            .setEnd(endCondition -> {
                intake.stopIntake();
                intake.stopIntakeWheels();
            });


    public Command shovelDown = Command.build()
            .setStart(() -> shovel.toFloor())
            .setDone(() -> shovel.getStatus());

    public Command shovelUp = Command.build()
            .setStart(() -> shovel.fold())
            .setDone(() -> !shovel.getStatus());

    public Command powerUpLauncher = Command.build()
            .setStart(() -> {
                launcher.startLauncher();
                timer.reset();
            })
            .setDone(() -> launcher.isTargetVelocity() || timer.seconds() > 2);

    public Command powerDownLauncher = Command.build()
            .setStart(() -> launcher.stopLauncher())
            .setDone(() -> !launcher.isTargetVelocity());

}
