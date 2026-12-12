//package org.firstinspires.ftc.teamcode.drive.opmode;
//
//import com.acmerobotics.dashboard.FtcDashboard;
//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.IMU;
//import com.qualcomm.robotcore.hardware.Servo;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.robotcore.external.Telemetry;
//import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
//
//@TeleOp(name="Robot: opmode_red", group="Robot")
//
//public class opmode_red extends LinearOpMode {
//
//    // Declare OpMode members for each of the motors.
//    private ElapsedTime runtime = new ElapsedTime();
//
//    @Override
//    public void runOpMode() {
//
//        // Initialize the hardware variables. Note that the strings used here must correspond
//        // to the names assigned during the robot configuration step on the DS or RC devices.
//        DcMotor frontL = hardwareMap.get(DcMotor.class, "flm");
//        DcMotor backL = hardwareMap.get(DcMotor.class, "blm");
//        DcMotor frontR = hardwareMap.get(DcMotor.class, "frm");
//        DcMotor backR = hardwareMap.get(DcMotor.class, "brm");
//
//        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
//        DcMotorEx pass = hardwareMap.get(DcMotorEx.class, "passthru");
//        DcMotorEx launch = hardwareMap.get(DcMotorEx.class, "launch");
//
//        Servo DTI = hardwareMap.get(Servo.class, "dti");
//        Servo STP = hardwareMap.get(Servo.class, "stp");
//
//        IMU imu = hardwareMap.get(IMU.class, "imu");
//
//        for (DcMotor motor: new DcMotor[] {frontL, backL, frontR, backR, intake, pass, launch}) {
//            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        }
//
//        DTI.setPosition(0.45);
//        STP.setPosition(0.00);
//
//        frontL.setDirection(DcMotor.Direction.REVERSE);
//        backL.setDirection(DcMotor.Direction.REVERSE);
//        frontR.setDirection(DcMotor.Direction.FORWARD);
//        backR.setDirection(DcMotor.Direction.FORWARD);
//
//        intake.setDirection(DcMotor.Direction.REVERSE);
//        pass.setDirection(DcMotor.Direction.FORWARD);
//
//        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
//                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
//                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));
//        imu.initialize(parameters);
//
//        // Wait for the game to start (driver presses PLAY)
//
//
//        FtcDashboard dashboard = FtcDashboard.getInstance();
//        Telemetry dashboardTelemetry = dashboard.getTelemetry();
//
//        telemetry.addData("Status", "Initialized");
//        telemetry.update();
//
//        waitForStart();
//        runtime.reset();
//
//        double speeddiv = 2;
//        double Launch = 0;
//        double Pass = 0;
//        double Stp = 0;
//
//
//        final int CLUSTER_PIPELINE = 1;
//        final double CAMERA_PITCH_DEG = 45.0;
//        final double  RED = 2;
//        final int CLUSTER_ID = 0, NUM_TAGS = 1, RANGE = 2, BEARING = 3,
//                HEIGHT = 4, ELEVATION = 5, STICKER_PITCH = 6, ROLL = 7;
//        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        limelight.pipelineSwitch(CLUSTER_PIPELINE);
//        limelight.start();
//        limelight.updatePythonInputs(new double[] {1, RED, CAMERA_PITCH_DEG, 0, 0, 0, 0, 0});
//
//
//
//        // run until the end of the match (driver presses STOP)
//        while (opModeIsActive()) {
//
//            double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
//            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
//            double axial    = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
//            double lateral  =  gamepad1.left_stick_x;
//            double yaw      =  gamepad1.right_stick_x * 1.1;
//            double lateralx = lateral * Math.cos(-botHeading) - axial * Math.sin(-botHeading);
//            double axialy   = lateral * Math.sin(-botHeading) + axial * Math.cos(-botHeading);
//            double denominator = Math.max(Math.abs(axialy) + Math.abs(lateralx) + Math.abs(yaw), 1);
//
//            double leftFrontPower = (axialy + lateralx + yaw) / denominator;
//            double leftBackPower = (axialy - lateralx + yaw) / denominator;
//            double rightFrontPower = (axialy - lateralx - yaw) / denominator;
//            double rightBackPower = (axialy + lateralx - yaw) / denominator;
//
//            lateralx = lateralx * 1.1;
//
//            if (gamepad1.options) {
//                imu.resetYaw();
//            }
//
//            if (gamepad1.y && speeddiv == 4) {
//                speeddiv = 2;
//                sleep(100);
//            }
//
//            if (gamepad1.y && speeddiv == 2) {
//                speeddiv = 4;
//                sleep(100);
//            }
//
//            if (gamepad2.dpad_up) {
//                intake.setPower(1);
//                pass.setVelocity(200);
//            }
//
//            if (gamepad2.dpad_right) {
//                intake.setPower(-1);
//                pass.setVelocity(-300);
//            }
//
//            if (gamepad2.dpad_down) {
//                intake.setPower(0);
//            }
//
//            if (gamepad2.left_trigger >= 0.5 && Pass == 0) {
//                Pass = 200;
//                sleep(300);
//            } else if (gamepad2.left_trigger >= 0.5 && Pass == 200) {
//                Pass = 0;
//                sleep(300);
//            }
//
//            if (gamepad2.a && Launch == 0) {
//                Launch = 1200;
//                sleep(300);
//            } else if (gamepad2.a && Launch == 1200) {
//                Launch = 0;
//                sleep(300);
//            }
//
//            if (gamepad2.left_bumper && Stp == 0.2) {
//                Stp = 0;
//                Pass = 200;
//                sleep(300);
//            } else if (gamepad2.left_bumper && Stp == 0) {
//                Stp = 0.2;
//                Pass = 300;
//                sleep(300);
//            }
//
//            if (gamepad1.x) {
//                DTI.setPosition(0);
//                sleep(1500);
//                DTI.setPosition(0.45);
//            }
//
//            LLResult result = limelight.getLatestResult();
//            double[] py = (result != null) ? result.getPythonOutput() : null;
//
//            if (py != null && py.length >= 8 && py[CLUSTER_ID] >= 0) {
//                telemetry.addData("Cluster", "%d  (%d/4 tags)", (int) py[CLUSTER_ID], (int) py[NUM_TAGS]);
//                telemetry.addData("Range (in)", "%.1f", py[RANGE]);
//                telemetry.addData("Bearing (+ left)", "%.2f°", py[BEARING]);
//                telemetry.addData("Height (in)", "%.1f", py[HEIGHT]);
//                telemetry.addData("Elevation", "%.2f°", py[ELEVATION]);
//                telemetry.addData("Sticker pitch", "%.1f°", py[STICKER_PITCH]);
//                telemetry.addData("Roll", "%.1f°  %s", py[ROLL],
//                        Math.abs(py[ROLL]) < 90 ? "right-side up" : "upside down");
//            } else {
//                telemetry.addLine("No cluster");
//            }
//            telemetry.update();
//
//            if (gamepad1.a) {
//                if () {
//                }
//            }
//
//
//            // Send calculated power to wheels
//            frontL.setPower(leftFrontPower / speeddiv);
//            frontR.setPower(rightFrontPower / speeddiv);
//            backL.setPower(leftBackPower / speeddiv);
//            backR.setPower(rightBackPower / speeddiv);
//            launch.setVelocity(Launch);
//            pass.setVelocity(Pass);
//            STP.setPosition(Stp);
//
//            // Show the elapsed game time and wheel power.
//            /*
//            telemetry.addData("Status", "Run Time: " + runtime.toString());
//            telemetry.addData("Front left/Right", "%4.2f, %4.2f", leftFrontPower, rightFrontPower);
//            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", leftBackPower, rightBackPower);
//            telemetry.addData("Axial  ", "%4.2f", axial);
//            telemetry.addData("lateral  ", "%4.2f", lateral);
//            telemetry.addData("yaw  ", "%4.2f", yaw);
//            telemetry.addData("launch speed", launch.getVelocity());
//            telemetry.addData("speed", speeddiv);
//            telemetry.update();
//             */
//
//            dashboardTelemetry.addData("Front left", "%4.2f", leftFrontPower);
//            dashboardTelemetry.addData("Front Right", "%4.2f", rightFrontPower);
//            dashboardTelemetry.addData("Back  left", "%4.2f", leftBackPower);
//            dashboardTelemetry.addData("Back  Right", "%4.2f", rightBackPower);
//            dashboardTelemetry.addData("Axial  ", "%4.2f", axial);
//            dashboardTelemetry.addData("lateral  ", "%4.2f", lateral);
//            dashboardTelemetry.addData("yaw  ", "%4.2f", yaw);
//            dashboardTelemetry.addData("launch speed", Launch);
//            dashboardTelemetry.addData("speed", speeddiv);
//            dashboardTelemetry.addData("space", 0);
//            dashboardTelemetry.addData("in", intake.getPower());
//            dashboardTelemetry.addData("passthru", Pass);
//            dashboardTelemetry.update();
//
//        }
//    }}