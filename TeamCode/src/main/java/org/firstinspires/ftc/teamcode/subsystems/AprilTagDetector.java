package org.firstinspires.ftc.teamcode.subsystems;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

public class AprilTagDetector {

    private static final double TAG_SIZE_INCHES = 3.25;
    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;
    private List<AprilTagDetection> detectedTags;

    private Telemetry telemetry;

    public void init(HardwareMap HW, Telemetry telemetry) {
        this.telemetry = telemetry;

        //AprilTagLibrary.Builder lib = new AprilTagLibrary.Builder();
        //for (int id = 30; id <= 45; id++) {
        //    lib.addTag(id, "BioBuzz" + id, TAG_SIZE_INCHES, DistanceUnit.INCH);
        //}

        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                //.setTagLibrary(lib.build())
                .build();

        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(HW.get(WebcamName.class, "camera"));
        builder.setCameraResolution(new Size(640, 480));
        builder.addProcessor(aprilTagProcessor);

        visionPortal = builder.build();
    }

    public void update() {
        detectedTags = aprilTagProcessor.getDetections();
        telemetry.addData("tags", detectedTags.size());
        for (AprilTagDetection tag: detectedTags) {
            if (tag instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) tag;
                telemetry.addData("cluster", cluster.metadata.name);
                telemetry.addData("percent", cluster.percentClusterFound);
            } else if (tag instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection single = (AprilTagSingleDetection) tag;
                telemetry.addData("tag", single.id);
            }
            telemetry.addLine("==============");
        }
    }

    public List<AprilTagDetection> getDetectedTags() {
        return detectedTags;
    }

    public AprilTagClusterDetection getClusterByName(String name) {
        if (detectedTags == null) {
            return null;
        }
        for (AprilTagDetection detection : detectedTags) {
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                if (cluster.metadata.name.equals(name)) {
                    return cluster;
                }
            }
        }

        return null;
    }


    public AprilTagPoseFtc getPos(String name) {return getClusterByName(name).ftcPose;}

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
        }
    }
}