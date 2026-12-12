package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;


public class Launcher {

    DcMotorEx rightLauncher;
    DcMotorEx leftLauncher;
    public static final int IDLE_VELOCITY = 900;
    public enum VelocityTable {
        MID_CLOSE(1250),
        MID_FAR(1250),
        CANNOT_SHOOT(IDLE_VELOCITY);

        private int velocity;

        public int getVelocity() {
            return this.velocity;
        }

        private VelocityTable(int velocity) {
            this.velocity = velocity;
        }
    }

    public VelocityTable velocityTable;

    public int target_velocity = 1250;

    private final int TOLERANCE = 20;

    private final double F = 13.6070;
    private final double P = 4.0963;

    private boolean justShot;
    public int shots;

    public Launcher(HardwareMap HW) {
        rightLauncher = HW.get(DcMotorEx.class, "rightLauncher");
        rightLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
        rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, 0, 0, F));

        leftLauncher = HW.get(DcMotorEx.class, "leftLauncher");
        leftLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftLauncher.setDirection(DcMotorSimple.Direction.REVERSE);
        leftLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, 0, 0, F));

        justShot = false;
        shots = 0;
    }

    public void changeVelocity(VelocityTable newVelocity) {
        velocityTable = newVelocity;
    }

    public void updateTargetVelocity() {
        target_velocity = velocityTable.getVelocity();
    }

    public void idleLauncher() {
        rightLauncher.setVelocity(IDLE_VELOCITY);
        leftLauncher.setVelocity(IDLE_VELOCITY);
    }

    public void startLauncher() {
        rightLauncher.setVelocity(target_velocity);
        leftLauncher.setVelocity(target_velocity);
    }

    public void stopLauncher() {
        rightLauncher.setVelocity(0);
        leftLauncher.setVelocity(0);
    }

    public boolean isTargetVelocity() {
        return rightLauncher.getVelocity() >= target_velocity - TOLERANCE || leftLauncher.getVelocity() >= target_velocity - TOLERANCE;
    }

    public double getRightVelocity() {
        return rightLauncher.getVelocity();
    }

    public double getLeftVelocity() {
        return leftLauncher.getVelocity();
    }

    public double getLeftCurrent() {
        return leftLauncher.getCurrent(CurrentUnit.AMPS);
    }

    public double getRightCurrent() {
        return rightLauncher.getCurrent(CurrentUnit.AMPS);
    }


    // fix this
    public void updateShot() {

        if (getLeftCurrent() >= 0.85 || getRightCurrent() >= 0.85) {
            justShot = true;
        }

        if (justShot) {
            shots++;
            justShot = false;
        }
    }

    public boolean didJustShoot() {
        return getLeftCurrent() >= 1.1;
    }
}
