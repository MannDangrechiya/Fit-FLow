package com.example.data

import com.example.model.PlanDay
import com.example.model.TrainingGoal
import com.example.model.TrainingPlan

object TrainingPlansData {
    val plans: List<TrainingPlan> = listOf(
        TrainingPlan(
            id = "v_taper_recomp",
            name = "V-Taper Recomp",
            goal = TrainingGoal.V_TAPER,
            daysPerWeek = 5,
            durationWeeks = 8,
            description = "Prioritizes side delts, lats, upper chest, and core tightness for wider shoulders and a sharper waist.",
            equipmentNote = "Gym / Dumbbells",
            days = listOf(
                PlanDay(1, "Upper Body A", "Lats, Side Delts & Chest", exerciseIds = listOf("pull_ups", "overhead_press", "lateral_raise", "seated_row", "push_ups")),
                PlanDay(2, "Lower Body A", "Quads, Glutes & Core", exerciseIds = listOf("squat", "romanian_deadlift", "bulgarian_split_squat", "calf_raise", "plank")),
                PlanDay(3, "Yoga Mobility", "Posture & Thoracic Open", isYogaDay = true, yogaFlowId = "spine_posture"),
                PlanDay(4, "Upper Body B", "Width, Upper Chest & Arms", exerciseIds = listOf("lat_pulldown", "incline_db_press", "cable_lateral_raise", "single_arm_db_row", "face_pull", "hammer_curl")),
                PlanDay(5, "Full Body & Waist", "Conditioning & Abs", exerciseIds = listOf("barbell_row", "goblet_squat", "hip_thrust", "hanging_knee_raise", "side_plank"))
            )
        ),
        TrainingPlan(
            id = "full_body_foundation",
            name = "Full-Body Foundation",
            goal = TrainingGoal.FULL_BODY,
            daysPerWeek = 3,
            durationWeeks = 6,
            description = "Three balanced full-body strength sessions ideal for building consistency and lean muscle.",
            equipmentNote = "Minimal / Gym",
            days = listOf(
                PlanDay(1, "Full Body A", "Push, Pull & Squat", exerciseIds = listOf("squat", "push_ups", "seated_row", "lateral_raise", "plank")),
                PlanDay(2, "Yoga Recovery", "Morning Mobility Flow", isYogaDay = true, yogaFlowId = "morning_mobility"),
                PlanDay(3, "Full Body B", "Hinge, Vertical Pull & Press", exerciseIds = listOf("romanian_deadlift", "lat_pulldown", "overhead_press", "hammer_curl", "dead_bug")),
                PlanDay(4, "Full Body C", "Unilateral, Chest & Arms", exerciseIds = listOf("goblet_squat", "incline_db_press", "single_arm_db_row", "tricep_pushdown", "calf_raise"))
            )
        ),
        TrainingPlan(
            id = "push_pull_legs",
            name = "Push / Pull / Legs",
            goal = TrainingGoal.STRENGTH,
            daysPerWeek = 6,
            durationWeeks = 8,
            description = "Classic high-volume hypertrophy split giving every muscle group focused intensity and recovery.",
            equipmentNote = "Full Gym",
            days = listOf(
                PlanDay(1, "Push Day", "Chest, Shoulders & Triceps", exerciseIds = listOf("bench_press", "incline_db_press", "overhead_press", "lateral_raise", "tricep_pushdown", "overhead_tricep_ext")),
                PlanDay(2, "Pull Day", "Lats, Mid-Back & Biceps", exerciseIds = listOf("pull_ups", "barbell_row", "lat_pulldown", "face_pull", "barbell_curl", "hammer_curl")),
                PlanDay(3, "Leg Day", "Quads, Hamstrings & Calves", exerciseIds = listOf("squat", "romanian_deadlift", "leg_press", "leg_curl", "leg_extension", "calf_raise")),
                PlanDay(4, "Hip & Hamstring Yoga", "Active Recovery", isYogaDay = true, yogaFlowId = "hip_hamstring")
            )
        ),
        TrainingPlan(
            id = "home_bodyweight",
            name = "Home Bodyweight",
            goal = TrainingGoal.FAT_LOSS,
            daysPerWeek = 4,
            durationWeeks = 6,
            description = "Train anywhere with zero equipment—progressive calisthenics, core control, and fat-burning flow.",
            equipmentNote = "No Equipment",
            days = listOf(
                PlanDay(1, "Upper Calisthenics", "Push, Pull & Delts", exerciseIds = listOf("push_ups", "inverted_row", "pike_push_up", "diamond_push_up", "plank")),
                PlanDay(2, "Lower Burn", "Legs & Conditioning", exerciseIds = listOf("walking_lunges", "sumo_squat", "glute_bridge", "step_ups", "wall_sit")),
                PlanDay(3, "Core & Breath", "Tight Waist & Recovery", exerciseIds = listOf("mountain_climbers", "dead_bug", "russian_twist", "side_plank", "hollow_body_hold")),
                PlanDay(4, "Evening Wind-Down", "Mobility & Sleep", isYogaDay = true, yogaFlowId = "evening_wind_down")
            )
        ),
        TrainingPlan(
            id = "strength_flex_hybrid",
            name = "Strength + Yoga Hybrid",
            goal = TrainingGoal.FLEXIBILITY,
            daysPerWeek = 5,
            durationWeeks = 8,
            description = "Blend heavy compound lifts with breath-led yoga mobility so you stay strong, lean, and pain-free.",
            equipmentNote = "Gym + Mat",
            days = listOf(
                PlanDay(1, "Upper Strength", "V-Taper Focus", exerciseIds = listOf("pull_ups", "bench_press", "lateral_raise", "seated_row", "face_pull")),
                PlanDay(2, "Morning Mobility Yoga", "Full-Body Flow", isYogaDay = true, yogaFlowId = "morning_mobility"),
                PlanDay(3, "Lower Strength", "Power & Posterior Chain", exerciseIds = listOf("squat", "hip_thrust", "romanian_deadlift", "calf_raise", "dead_bug")),
                PlanDay(4, "Hip & Spine Release", "Deep Recovery Yoga", isYogaDay = true, yogaFlowId = "hip_hamstring")
            )
        )
    )

    fun findById(id: String): TrainingPlan = plans.find { it.id == id } ?: plans.first()
}
