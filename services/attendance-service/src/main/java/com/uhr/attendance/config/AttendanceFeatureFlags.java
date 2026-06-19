package com.uhr.attendance.config;

public final class AttendanceFeatureFlags {
    public static final String REGULARIZATION = "feature.attendance.regularization";
    public static final String LATE_CALC = "feature.attendance.late_calc";
    public static final String APPROVAL_INTEGRATION = "feature.approval.integration";
    public static final String SHIFTS = "feature.attendance.shifts";
    public static final String OVERTIME = "feature.attendance.overtime";
    public static final String GEO_FENCE = "feature.attendance.geo_fence";

    private AttendanceFeatureFlags() {}
}
