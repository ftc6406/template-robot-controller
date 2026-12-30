package org.firstinspires.ftc.teamcode;

import android.os.Environment;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Set the robot's initial state and actions before running {@link Auto}.
 */
@TeleOp(name = "AutoConfigurator")
public class AutoConfigurator extends OpMode {
    /**
     * Represent the data in {@link #CONFIG_FILE} as enums.
     */
    public static class AutoConfig {
        private AllianceColor allianceColor;
        private AllianceSide allianceSide;

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide
        ) {
            this.allianceColor = allianceColor;
            this.allianceSide = allianceSide;
        }

        /**
         * {@return the alliance color stored in {@link #CONFIG_FILE}}
         */
        public AllianceColor getAllianceColor() {
            return allianceColor;
        }

        /**
         * {@return the alliance side stored in {@link #CONFIG_FILE}}
         */
        public AllianceSide getAllianceSide() {
            return allianceSide;
        }
    }

    /**
     * Store whether the robot is on the red or blue alliance.
     */
    public enum AllianceColor {
        RED,
        BLUE
    }

    /**
     * Store whether the robot is on the far or near side.
     */
    public enum AllianceSide {
        FAR,
        NEAR
    }

    /**
     * The directory that all the files are saved to.
     */
    private static final String DIRECTORY =
        Environment.getExternalStorageDirectory().getAbsolutePath() + "/ftc/";
    /**
     * Name of the config file, which is inside the directory specified by
     * {@link #DIRECTORY}.
     */
    private static final String CONFIG_FILE = DIRECTORY + "config.csv";
    /**
     * The separator used in {@link #CONFIG_FILE}.
     */
    private static final String SEPARATOR = ",";

    /**
     * Track the state that the robot is currently set to.
     */
    private static AutoConfig currentConfig;

    /**
     * {@return the file path stored in {@link #CONFIG_FILE}}
     */
    public static String getConfigFile() {
        return CONFIG_FILE;
    }

    /**
     * Read the data stored in {@link #CONFIG_FILE} and instantiate an
     * {@link AutoConfig} object to store the information.
     *
     * @return An {@link AutoConfig} instance representing the data in
     * {@link #CONFIG_FILE}.
     */
    public static AutoConfig readConfigFile() {
        /*
         * Try to split the file to extract the values.
         *
         * If the file has been corrupted or improperly formatted,
         * default to red near.
         */
        try (
            Scanner scanner = new Scanner(new FileReader(CONFIG_FILE))
        ) {
            AllianceColor allianceColor = null;
            AllianceSide allianceSide = null;
            if (scanner.hasNextLine()) {
                String[] values = scanner.nextLine().split(SEPARATOR);
                allianceColor = AllianceColor.valueOf(values[0]);
                allianceSide = AllianceSide.valueOf(values[1]);
            }


            return new AutoConfig(
                allianceColor,
                allianceSide
            );

        } catch (IndexOutOfBoundsException | FileNotFoundException exception) {
            // Defaults `mode` to `MATCH`.
            return new AutoConfig(AllianceColor.RED, AllianceSide.NEAR);
        }
    }

    /**
     * Listen to user input and update {@link #currentConfig} to match.
     */
    public void updateCurrentConfig() {
        // Set team color and side.
        String positionString = "";
        if (gamepad1.y || gamepad2.y) {
            // Orange button
            currentConfig.allianceColor = AllianceColor.RED;
            currentConfig.allianceSide = AllianceSide.NEAR;

        } else if (gamepad1.b || gamepad2.b) {
            // Red button
            currentConfig.allianceColor = AllianceColor.RED;
            currentConfig.allianceSide = AllianceSide.FAR;

        } else if (gamepad1.a || gamepad2.a) {
            // Green button
            currentConfig.allianceColor = AllianceColor.BLUE;
            currentConfig.allianceSide = AllianceSide.NEAR;

        } else if (gamepad1.x || gamepad2.x) {
            // Blue button
            currentConfig.allianceColor = AllianceColor.BLUE;
            currentConfig.allianceSide = AllianceSide.FAR;
        }
    }

    @Override
    public void init() {
        telemetry.addLine("Orange button for near red");
        telemetry.addLine("Red button button for far red");
        telemetry.addLine("Green button for near blue");
        telemetry.addLine("Blue button for far blue");
        telemetry.update();

        // If the directory and file do not exist, create them.
        try {
            File directory = new File(DIRECTORY);
            if (directory.mkdirs()) {
                telemetry.addLine("Directory `" + DIRECTORY + "` created.");
            }

            File file = new File(CONFIG_FILE);
            if (file.createNewFile()) {
                telemetry.addLine("File `" + CONFIG_FILE + "` created.");
            }

        } catch (IOException e) {
            telemetry.addLine(e.getMessage());
        }

        currentConfig = readConfigFile();
    }

    @Override
    public void loop() {
        telemetry.update();
        telemetry.addLine("Current config:");
        telemetry.addData(
            "Starting position",
            "%s, %s",
            currentConfig.allianceColor,
            currentConfig.allianceSide
        );

        updateCurrentConfig();
    }

    @Override
    public void stop() {
        // Write the string to the file.
        try (
            BufferedWriter writer =
                new BufferedWriter(new FileWriter(CONFIG_FILE,
                false
            ))
        ) {
            writer.write(
                currentConfig.allianceSide + "," + currentConfig.allianceColor);
            writer.newLine();

        } catch (IOException e) {
            telemetry.addLine(
                "ERROR: FAILED TO WRITE AUTO CONFIG TO " + CONFIG_FILE + "!");
            telemetry.addLine(e.toString());
        }
    }
}
