package org.firstinspires.ftc.teamcode.subsystems;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.matrices.MatrixF;
import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.Quaternion;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.teleOP.MainTeleOP;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMemberMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseRaw;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;
import org.openftc.apriltag.AprilTagPose;

import java.util.ArrayList;
import java.util.List;

public class AprilTagDetector {

    private static final double TAG_SIZE_INCHES = 3.25;
    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;
    private List<AprilTagDetection> detectedTags;

    private final ArrayList<AprilTagClusterMemberMetadata> failedMemberData = new ArrayList<>();

    private AprilTagClusterDetection failedDetection;


    private Telemetry telemetry;

    public void init(HardwareMap HW, Telemetry telemetry) {
        this.telemetry = telemetry;

        failedMemberData.add(new AprilTagClusterMemberMetadata(1, new VectorF(4f, 3f, 4f), 2));
        failedMemberData.add(new AprilTagClusterMemberMetadata(2, new VectorF(5f, 5f, 2f), 2));
        failedMemberData.add(new AprilTagClusterMemberMetadata(3, new VectorF(7f, 4f, 2f), 2));


        failedDetection = new AprilTagClusterDetection(100,
                new AprilTagClusterMetadata(failedMemberData, "fail", "fail", new VectorF(1f, 3f, 2f), DistanceUnit.INCH, new Quaternion()),
                DistanceUnit.INCH,
                new AprilTagPoseFtc(1, 1, 2, 1, 1, 1, 1, 1, 1),
                new AprilTagPoseRaw(1, 1, 1, new MatrixF(1,1) {
                    @Override
                    public MatrixF emptyMatrix(int numRows, int numCols) {
                        return null;
                    }

                    @Override
                    public float get(int row, int col) {
                        return 0;
                    }

                    @Override
                    public void put(int row, int col, float value) {

                    }
                }),
                new Pose3D(new Position(), new YawPitchRollAngles(AngleUnit.DEGREES, 1, 1, 1, 1)),
                100
        );




        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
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

    public List<AprilTagClusterDetection> getDetectedClusters() {
        List<AprilTagClusterDetection> clusters = new ArrayList<AprilTagClusterDetection>();
        for (AprilTagDetection detection : detectedTags) {
            clusters.add((AprilTagClusterDetection) detection);
        }
        return clusters;
    }

    public AprilTagClusterDetection getClusterByName(String name) {
        if (detectedTags == null) {
            return failedDetection;
        }
        for (AprilTagDetection detection : detectedTags) {
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                if (cluster.metadata.name.equals(name)) {
                    return cluster;
                }
            }
        }

        return failedDetection;
    }


    public AprilTagPoseFtc getPos(String name) {return getClusterByName(name).ftcPose;}

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
        }
    }
}