package com.torhristis.astacopter;

public class DroneTelemetryDecoder {
    // ---------- systemStateFlags (16 бит) ----------
    public static final int SYS_STATE_FLAG_INITIALIZING         = 0x0000;
    public static final int SYS_STATE_FLAG_DISARMED             = 0x0001;
    public static final int SYS_STATE_FLAG_ARMED                = 0x0002;
    public static final int SYS_STATE_FLAG_FLYING               = 0x0004;
    public static final int SYS_STATE_FLAG_RADIO_LOSS_STEP1     = 0x0008;
    public static final int SYS_STATE_FLAG_RADIO_LOSS_STEP2     = 0x0010;
    public static final int SYS_STATE_FLAG_BATTERY_WARNING      = 0x0020;
    public static final int SYS_STATE_FLAG_BATTERY_ALERT        = 0x0040;
    public static final int SYS_STATE_FLAG_MAG_CALIBRATE        = 0x0080;
    public static final int SYS_STATE_FLAG_DATALINK_LOSS_STEP1  = 0x0100;
    public static final int SYS_STATE_FLAG_DATALINK_LOSS_STEP2  = 0x0200;
    public static final int SYS_STATE_FLAG_FOLLOW_ME_LOSS_STEP1 = 0x0400;
    public static final int SYS_STATE_FLAG_FOLLOW_ME_LOSS_STEP2 = 0x0800;
    public static final int SYS_STATE_FLAG_LPXX_GUARD_STATE     = 0x1000;
    public static final int SYS_STATE_FLAG_LPXX_FIRE            = 0x2000;


    // ---------- systemFlags (32 бит) ----------
    public static final long FLAG_SD_CARD_INSERTED     = 0x00000001;
    public static final long FLAG_HEATING_ON           = 0x00000002;
    public static final long FLAG_SD_CARD_WORKED       = 0x00000004;
    public static final long FLAG_NAV_ALT_HOLD_MODE    = 0x00000008;
    public static final long FLAG_TAKEOFF_ACTIVE       = 0x00000010;
    public static final long FLAG_TO_LAND_ACTIVE       = 0x00000020;
    public static final long FLAG_MISSION_CORRECT_MODE = 0x00000040;
    public static final long FLAG_MSC_ACTIVE           = 0x00000080;
    public static final long FLAG_GUARD_ON             = 0x00000100;
    public static final long FLAG_DOSIMETER_ACTIVE     = 0x00000200;
    public static final long FLAG_LIMIT_SW_STATE_1     = 0x00000400;
    public static final long FLAG_LIMIT_SW_STATE_2     = 0x00000800;
    public static final long FLAG_LIMIT_SW_STATE_3     = 0x00001000;
    public static final long FLAG_LIMIT_SW_STATE_4     = 0x00002000;
    public static final long FLAG_LIDAR_USE            = 0x00004000;
    public static final long FLAG_LIDAR_DATA_VALID     = 0x00008000;
    public static final long FLAG_LIDAR_DATA_WORK      = 0x00010000;
    public static final long FLAG_RADAR_USE            = 0x00020000;
    public static final long FLAG_RADAR_DATA_VALID     = 0x00040000;
    public static final long FLAG_RADAR_DATA_WORK      = 0x00080000;
    public static final long FLAG_LPS_VALID            = 0x00100000;
    public static final long FLAG_LPS_USE              = 0x00200000;
    public static final long FLAG_RANGE_VALID          = 0x00400000;
    public static final long FLAG_RANGE_USE            = 0x00800000;
    public static final long FLAG_GPS_USE              = 0x01000000;
    public static final long FLAG_USE_RC               = 0x02000000;
    public static final long FLAG_WFSENS_DETECTED      = 0x04000000;
    public static final long FLAG_SWEEP_MODE           = 0x08000000;
    public static final long FLAG_GOTO_HOME            = 0x10000000;
    public static final long FLAG_LIDAR2_DATA_VALID    = 0x20000000;
    public static final long FLAG_LIDAR2_DATA_WORK     = 0x40000000;
    public static final long FLAG_ACRO                 = 0x80000000;


    // ---------- Метод для systemStateFlags ----------
    public static String decodeSystemStateFlags(int flags) {
        StringBuilder sb = new StringBuilder();

        if ((flags & SYS_STATE_FLAG_DISARMED) != 0) sb.append(" - DISARMED\n");
        if ((flags & SYS_STATE_FLAG_ARMED) != 0) sb.append(" - ARMED\n");
        if ((flags & SYS_STATE_FLAG_FLYING) != 0) sb.append(" - FLYING\n");
        if ((flags & SYS_STATE_FLAG_RADIO_LOSS_STEP1) != 0) sb.append(" - RADIO_LOSS_STEP1\n");
        if ((flags & SYS_STATE_FLAG_RADIO_LOSS_STEP2) != 0) sb.append(" - RADIO_LOSS_STEP2\n");
        if ((flags & SYS_STATE_FLAG_BATTERY_WARNING) != 0) sb.append(" - BATTERY_WARNING\n");
        if ((flags & SYS_STATE_FLAG_BATTERY_ALERT) != 0) sb.append(" - BATTERY_ALERT\n");
        if ((flags & SYS_STATE_FLAG_MAG_CALIBRATE) != 0) sb.append(" - MAG_CALIBRATE\n");
        if ((flags & SYS_STATE_FLAG_DATALINK_LOSS_STEP1) != 0) sb.append(" - DATALINK_LOSS_STEP1\n");
        if ((flags & SYS_STATE_FLAG_DATALINK_LOSS_STEP2) != 0) sb.append(" - DATALINK_LOSS_STEP2\n");
        if ((flags & SYS_STATE_FLAG_FOLLOW_ME_LOSS_STEP1) != 0) sb.append(" - FOLLOW_ME_LOSS_STEP1\n");
        if ((flags & SYS_STATE_FLAG_FOLLOW_ME_LOSS_STEP2) != 0) sb.append(" - FOLLOW_ME_LOSS_STEP2\n");
        if ((flags & SYS_STATE_FLAG_LPXX_GUARD_STATE) != 0) sb.append(" - LPXX_GUARD_STATE\n");
        if ((flags & SYS_STATE_FLAG_LPXX_FIRE) != 0) sb.append(" - LPXX_FIRE\n");

        return sb.toString();
    }

    // ---------- Метод для systemFlags ----------
    public static String decodeSystemFlags(int flags) {
        StringBuilder sb = new StringBuilder();

        if ((flags & FLAG_SD_CARD_INSERTED) != 0) sb.append(" - SD_CARD_INSERTED\n");
        if ((flags & FLAG_HEATING_ON) != 0) sb.append(" - HEATING_ON\n");
        if ((flags & FLAG_SD_CARD_WORKED) != 0) sb.append(" - SD_CARD_WORKED\n");
        if ((flags & FLAG_NAV_ALT_HOLD_MODE) != 0) sb.append(" - NAV_ALT_HOLD_MODE\n");
        if ((flags & FLAG_TAKEOFF_ACTIVE) != 0) sb.append(" - TAKEOFF_ACTIVE\n");
        if ((flags & FLAG_TO_LAND_ACTIVE) != 0) sb.append(" - TO_LAND_ACTIVE\n");
        if ((flags & FLAG_MISSION_CORRECT_MODE) != 0) sb.append(" - MISSION_CORRECT_MODE\n");
        if ((flags & FLAG_MSC_ACTIVE) != 0) sb.append(" - MSC_ACTIVE\n");
        if ((flags & FLAG_GUARD_ON) != 0) sb.append(" - GUARD_ON\n");
        if ((flags & FLAG_DOSIMETER_ACTIVE) != 0) sb.append(" - DOSIMETER_ACTIVE\n");
        if ((flags & FLAG_LIMIT_SW_STATE_1) != 0) sb.append(" - LIMIT_SW_STATE_1\n");
        if ((flags & FLAG_LIMIT_SW_STATE_2) != 0) sb.append(" - LIMIT_SW_STATE_2\n");
        if ((flags & FLAG_LIMIT_SW_STATE_3) != 0) sb.append(" - LIMIT_SW_STATE_3\n");
        if ((flags & FLAG_LIMIT_SW_STATE_4) != 0) sb.append(" - LIMIT_SW_STATE_4\n");
        if ((flags & FLAG_LIDAR_USE) != 0) sb.append(" - LIDAR_USE\n");
        if ((flags & FLAG_LIDAR_DATA_VALID) != 0) sb.append(" - LIDAR_DATA_VALID\n");
        if ((flags & FLAG_LIDAR_DATA_WORK) != 0) sb.append(" - LIDAR_DATA_WORK\n");
        if ((flags & FLAG_RADAR_USE) != 0) sb.append(" - RADAR_USE\n");
        if ((flags & FLAG_RADAR_DATA_VALID) != 0) sb.append(" - RADAR_DATA_VALID\n");
        if ((flags & FLAG_RADAR_DATA_WORK) != 0) sb.append(" - RADAR_DATA_WORK\n");
        if ((flags & FLAG_LPS_VALID) != 0) sb.append(" - LPS_VALID\n");
        if ((flags & FLAG_LPS_USE) != 0) sb.append(" - LPS_USE\n");
        if ((flags & FLAG_RANGE_VALID) != 0) sb.append(" - RANGE_VALID\n");
        if ((flags & FLAG_RANGE_USE) != 0) sb.append(" - RANGE_USE\n");
        if ((flags & FLAG_GPS_USE) != 0) sb.append(" - GPS_USE\n");
        if ((flags & FLAG_USE_RC) != 0) sb.append(" - USE_RC\n");
        if ((flags & FLAG_WFSENS_DETECTED) != 0) sb.append(" - WFSENS_DETECTED\n");
        if ((flags & FLAG_SWEEP_MODE) != 0) sb.append(" - SWEEP_MODE\n");
        if ((flags & FLAG_GOTO_HOME) != 0) sb.append(" - GOTO_HOME\n");
        if ((flags & FLAG_LIDAR2_DATA_VALID) != 0) sb.append(" - LIDAR2_DATA_VALID\n");
        if ((flags & FLAG_LIDAR2_DATA_WORK) != 0) sb.append(" - LIDAR2_DATA_WORK\n");
        if ((flags & FLAG_ACRO) != 0) sb.append(" - ACRO\n");

        return sb.toString();
    }
}


