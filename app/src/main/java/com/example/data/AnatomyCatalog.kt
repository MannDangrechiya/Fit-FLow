package com.example.data

import com.example.model.ActivationTier
import com.example.model.BreathPattern
import com.example.model.JointId
import com.example.model.JointLoad
import com.example.model.MovementBiomechanics
import com.example.model.MuscleActivation
import com.example.model.MuscleId
import com.example.model.PostureAngleCue
import com.example.model.StressLevel
import com.example.model.TempoSpec

object AnatomyCatalog {

    val byExerciseId: Map<String, MovementBiomechanics> = mapOf(
        "pull_ups" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.LATS, ActivationTier.PRIMARY, 96, "Drives shoulders down for V-taper width"),
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.SECONDARY, 74, "Retracts scapulae at peak contraction"),
                MuscleActivation(MuscleId.BICEPS, ActivationTier.SECONDARY, 72, "Assists elbow flexion during pull"),
                MuscleActivation(MuscleId.REAR_DELTS, ActivationTier.SECONDARY, 58, "Supports shoulder extension"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 65, "Sustains grip on the bar"),
                MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 54, "Stops hip swing and rib flare")
            ),
            jointLoads = listOf(
                JointLoad(JointId.SHOULDERS, StressLevel.MODERATE, "Avoid shrugging into ears at the top; pack shoulder blades down."),
                JointLoad(JointId.ELBOWS, StressLevel.MODERATE, "Control the bottom extension without snapping straight."),
                JointLoad(JointId.WRISTS, StressLevel.LOW, "Keep knuckles rolled evenly over the bar.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Grip Width", "1.3×", "Slightly outside shoulder width"),
                PostureAngleCue("Elbow Drive", "45°", "Pull elbows down and slightly forward")
            ),
            tempo = TempoSpec(eccentricSec = 3, pauseSec = 1, concentricSec = 1),
            breath = BreathPattern(2, 1, 2, "Inhale at bottom · Exhale pulling up"),
            saferAlternativeHint = "Try Lat Pulldown or Assisted Band Pull-ups to reduce shoulder strain."
        ),
        "push_ups" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.CHEST, ActivationTier.PRIMARY, 92, "Primary horizontal adduction force"),
                MuscleActivation(MuscleId.TRICEPS, ActivationTier.SECONDARY, 76, "Locks out elbows smoothly"),
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.SECONDARY, 68, "Presses torso away from floor"),
                MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 62, "Prevents lumbar sag"),
                MuscleActivation(MuscleId.GLUTES, ActivationTier.STABILIZER, 48, "Locks hips into rigid plank")
            ),
            jointLoads = listOf(
                JointLoad(JointId.WRISTS, StressLevel.MODERATE, "Spread fingers wide or use push-up handles if wrists ache."),
                JointLoad(JointId.SHOULDERS, StressLevel.LOW, "Keep elbows tucked ~45° to protect front capsule."),
                JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Squeeze glutes so hips never dip.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Elbow Tuck", "45°", "Arrow shape, not a T-shape"),
                PostureAngleCue("Spine Line", "180°", "Head, hips, heels aligned")
            ),
            tempo = TempoSpec(2, 1, 1),
            breath = BreathPattern(2, 1, 2, "Inhale lowering · Exhale pressing up"),
            saferAlternativeHint = "Elevate hands on a bench to offload wrists and shoulders."
        ),
        "lateral_raise" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.SIDE_DELTS, ActivationTier.PRIMARY, 98, "Key isolator for broad shoulder caps"),
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.SECONDARY, 46, "Assists slight forward plane lift"),
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.STABILIZER, 52, "Stabilizes shoulder girdle"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 45, "Holds dumbbells steady")
            ),
            jointLoads = listOf(
                JointLoad(JointId.SHOULDERS, StressLevel.MODERATE, "Stop at shoulder height in the scapular plane (20–30° forward)."),
                JointLoad(JointId.ELBOWS, StressLevel.LOW, "Maintain a soft 15° elbow bend throughout.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Arm Plane", "30°", "Slightly forward of torso"),
                PostureAngleCue("Lift Height", "90°", "Pause parallel to the floor")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(2, 1, 3, "Exhale lifting · Slow inhale down"),
            saferAlternativeHint = "Use lighter weight or cables to eliminate momentum and shoulder pinching."
        ),
        "overhead_press" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.PRIMARY, 94, "Primary overhead pressing driver"),
                MuscleActivation(MuscleId.SIDE_DELTS, ActivationTier.SECONDARY, 76, "Stabilizes and rounds shoulder cap"),
                MuscleActivation(MuscleId.TRICEPS, ActivationTier.SECONDARY, 79, "Completes overhead lockout"),
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.STABILIZER, 58, "Rotates scapulae smoothly"),
                MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 66, "Prevents lower back hyperextension"),
                MuscleActivation(MuscleId.GLUTES, ActivationTier.STABILIZER, 52, "Anchors pelvis under load")
            ),
            jointLoads = listOf(
                JointLoad(JointId.SHOULDERS, StressLevel.HIGH, "Keep ribs tucked down; avoid flaring elbows straight back."),
                JointLoad(JointId.LOWER_BACK, StressLevel.MODERATE, "Brace abs hard so spine stays neutral."),
                JointLoad(JointId.WRISTS, StressLevel.MODERATE, "Stack wrists vertically over forearms.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Elbow Stack", "90°", "Directly beneath wrists"),
                PostureAngleCue("Torso Angle", "0°", "Vertical, no lean-back")
            ),
            tempo = TempoSpec(2, 1, 1),
            breath = BreathPattern(2, 1, 2, "Brace inhale · Exhale locking overhead"),
            saferAlternativeHint = "Switch to neutral-grip seated dumbbell press for happier shoulders & back."
        ),
        "seated_row" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.PRIMARY, 92, "Builds mid-back thickness & posture"),
                MuscleActivation(MuscleId.LATS, ActivationTier.PRIMARY, 85, "Drives elbows tight to ribs"),
                MuscleActivation(MuscleId.REAR_DELTS, ActivationTier.SECONDARY, 68, "Pulls shoulders back evenly"),
                MuscleActivation(MuscleId.BICEPS, ActivationTier.SECONDARY, 60, "Assists pulling handle"),
                MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.STABILIZER, 50, "Maintains upright torso"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 55, "Grip anchor")
            ),
            jointLoads = listOf(
                JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Keep chest proud instead of rounding forward."),
                JointLoad(JointId.ELBOWS, StressLevel.LOW, "Smoothly graze sides without flaring.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Torso Lean", "10°", "Minimal sway, tall spine"),
                PostureAngleCue("Pull Target", "Ribs", "Drive toward lower sternum")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(2, 1, 2, "Exhale pulling · Inhale stretching forward"),
            saferAlternativeHint = "Use a chest-supported row to completely remove lower-back load."
        ),
        "lat_pulldown" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.LATS, ActivationTier.PRIMARY, 95, "Primary width-building pull"),
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.SECONDARY, 68, "Stabilizes shoulder blades"),
                MuscleActivation(MuscleId.BICEPS, ActivationTier.SECONDARY, 64, "Assists flexion"),
                MuscleActivation(MuscleId.REAR_DELTS, ActivationTier.STABILIZER, 48, "Balances shoulder pull"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 52, "Secure grip")
            ),
            jointLoads = listOf(
                JointLoad(JointId.SHOULDERS, StressLevel.LOW, "Always pull in front to collarbone, never behind neck."),
                JointLoad(JointId.ELBOWS, StressLevel.LOW, "Keep wrists neutral and straight.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Torso Tilt", "15°", "Slight proud-chest lean back"),
                PostureAngleCue("Bar Path", "Clavicle", "Touch upper chest smoothly")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(2, 1, 2, "Exhale pulling down · Inhale lifting"),
            saferAlternativeHint = "Try a neutral narrow grip handle for even easier shoulder comfort."
        ),
        "bench_press" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.CHEST, ActivationTier.PRIMARY, 97, "Maximizes pectoral drive"),
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.SECONDARY, 76, "Stabilizes and presses bar"),
                MuscleActivation(MuscleId.TRICEPS, ActivationTier.SECONDARY, 74, "Finishes upper lockout"),
                MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.STABILIZER, 54, "Pinned scapular shelf"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 48, "Rigid bar control")
            ),
            jointLoads = listOf(
                JointLoad(JointId.SHOULDERS, StressLevel.HIGH, "Pin shoulder blades together & down; tuck elbows ~45°."),
                JointLoad(JointId.WRISTS, StressLevel.MODERATE, "Seat bar low in palm to prevent wrist bend."),
                JointLoad(JointId.ELBOWS, StressLevel.MODERATE, "Avoid bouncing at the chest.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Elbow Tuck", "45°", "Protects rotator cuff"),
                PostureAngleCue("Touch Point", "Sternum", "Lower chest line")
            ),
            tempo = TempoSpec(2, 1, 1),
            breath = BreathPattern(2, 1, 2, "Inhale down · Exhale pressing up"),
            saferAlternativeHint = "Switch to Dumbbell Bench Press or Push-ups for friendlier shoulder arcs."
        ),
        "plank" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.ABS, ActivationTier.PRIMARY, 92, "Deep anti-extension waist brace"),
                MuscleActivation(MuscleId.OBLIQUES, ActivationTier.SECONDARY, 72, "Controls lateral spine stability"),
                MuscleActivation(MuscleId.GLUTES, ActivationTier.SECONDARY, 65, "Tucks pelvis flat"),
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.STABILIZER, 58, "Pushes floor away via forearms"),
                MuscleActivation(MuscleId.QUADS, ActivationTier.STABILIZER, 48, "Locks knees firm")
            ),
            jointLoads = listOf(
                JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Tuck tailbone under so back never arches."),
                JointLoad(JointId.SHOULDERS, StressLevel.LOW, "Stack elbows strictly below shoulders.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Shoulder Stack", "90°", "Vertical upper arms"),
                PostureAngleCue("Pelvis Tilt", "Tucked", "Neutral flat lumbar")
            ),
            tempo = TempoSpec(0, 45, 0),
            breath = BreathPattern(4, 2, 4, "Steady nasal breath · Keep abs braced"),
            saferAlternativeHint = "Drop knees softly to the mat to build core strength safely."
        ),
        "dead_bug" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.ABS, ActivationTier.PRIMARY, 90, "Glues lower spine against floor"),
                MuscleActivation(MuscleId.OBLIQUES, ActivationTier.SECONDARY, 66, "Prevents torso twist"),
                MuscleActivation(MuscleId.HIP_FLEXORS, ActivationTier.SECONDARY, 58, "Controls lowering leg"),
                MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.STABILIZER, 38, "Controls overhead arm reach")
            ),
            jointLoads = listOf(
                JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Keep lumbar lightly pressed into mat; shorten leg reach if arching."),
                JointLoad(JointId.HIPS, StressLevel.LOW, "Move smoothly without snapping.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Knee Start", "90°", "Shins parallel to ground"),
                PostureAngleCue("Lumbar Gap", "0°", "Flat contact on mat")
            ),
            tempo = TempoSpec(3, 1, 2),
            breath = BreathPattern(2, 1, 4, "Long exhale while extending opposite limbs"),
            saferAlternativeHint = "Tap heel closer to hips instead of extending leg straight."
        ),
        "squat" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.QUADS, ActivationTier.PRIMARY, 94, "Primary knee-extension drive"),
                MuscleActivation(MuscleId.GLUTES, ActivationTier.PRIMARY, 88, "Powers ascent out of depth"),
                MuscleActivation(MuscleId.ADDUCTORS, ActivationTier.SECONDARY, 62, "Stabilizes stance at depth"),
                MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.SECONDARY, 54, "Dynamic hip balance"),
                MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.STABILIZER, 68, "Keeps spine rigid"),
                MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 72, "360° trunk brace")
            ),
            jointLoads = listOf(
                JointLoad(JointId.KNEES, StressLevel.MODERATE, "Track knees outward over middle toes; never cave inward."),
                JointLoad(JointId.LOWER_BACK, StressLevel.MODERATE, "Keep chest tall and brace breath before descending."),
                JointLoad(JointId.ANKLES, StressLevel.LOW, "Keep heels firmly grounded.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Toe Flare", "20°", "Opens hips for smooth depth"),
                PostureAngleCue("Depth Goal", "90°", "Thighs parallel or lower")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(3, 1, 2, "Big inhale down · Exhale standing up"),
            saferAlternativeHint = "Try Box Squats or Goblet Squats to unload spine and guide knee tracking."
        ),
        "romanian_deadlift" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.PRIMARY, 96, "Deep eccentric stretch & pull"),
                MuscleActivation(MuscleId.GLUTES, ActivationTier.PRIMARY, 90, "Drives hips through to lockout"),
                MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.SECONDARY, 76, "Isometric neutral-spine guard"),
                MuscleActivation(MuscleId.LATS, ActivationTier.STABILIZER, 58, "Pulls bar tight to thighs"),
                MuscleActivation(MuscleId.FOREARMS, ActivationTier.STABILIZER, 60, "Grip hold under tension")
            ),
            jointLoads = listOf(
                JointLoad(JointId.LOWER_BACK, StressLevel.HIGH, "Stop descending once hips stop shifting back—never round spine."),
                JointLoad(JointId.HIPS, StressLevel.MODERATE, "Keep weight skimming thighs."),
                JointLoad(JointId.KNEES, StressLevel.LOW, "Soft 15° micro-bend locked throughout.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Knee Bend", "15°", "Soft unlock, fixed angle"),
                PostureAngleCue("Hip Hinge", "70°", "Push glutes straight back")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(3, 1, 2, "Inhale hinging back · Exhale driving hips"),
            saferAlternativeHint = "Try Glute Bridges or lighter Dumbbell RDLs if lower back feels sensitive."
        ),
        "calf_raise" to MovementBiomechanics(
            activations = listOf(
                MuscleActivation(MuscleId.CALVES, ActivationTier.PRIMARY, 98, "Full plantarflexion peak squeeze"),
                MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 32, "Prevents swaying at top"),
                MuscleActivation(MuscleId.QUADS, ActivationTier.STABILIZER, 28, "Keeps knee straight")
            ),
            jointLoads = listOf(
                JointLoad(JointId.ANKLES, StressLevel.MODERATE, "Press through big toe joint; pause at bottom instead of bouncing.")
            ),
            postureAngles = listOf(
                PostureAngleCue("Bottom Pause", "1s", "Kills tendon bounce"),
                PostureAngleCue("Foot Line", "Straight", "Load inner forefoot evenly")
            ),
            tempo = TempoSpec(3, 2, 1),
            breath = BreathPattern(2, 1, 2, "Exhale rising tall · Inhale stretching down"),
            saferAlternativeHint = "Perform seated on a flat floor without a drop step if Achilles feels tight."
        )
    )

    fun forExercise(id: String): MovementBiomechanics {
        return byExerciseId[id] ?: byExerciseId.getValue("pull_ups")
    }
}
