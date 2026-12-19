package com.example.data

import com.example.model.ActivationTier
import com.example.model.BreathPattern
import com.example.model.Difficulty
import com.example.model.JointId
import com.example.model.JointLoad
import com.example.model.MovementBiomechanics
import com.example.model.MuscleActivation
import com.example.model.MuscleId
import com.example.model.PostureAngleCue
import com.example.model.StressLevel
import com.example.model.TempoSpec
import com.example.model.YogaFlow
import com.example.model.YogaPose

object YogaData {
    val poses: List<YogaPose> = listOf(
        YogaPose(
            id = "mountain_pose",
            name = "Mountain Pose",
            sanskritName = "Tadasana",
            intent = "Posture",
            holdSeconds = 30,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Resets upright spinal alignment", "Improves breath depth & body awareness", "Grounds nervous system"),
            alignmentTips = listOf("Root evenly through big toe, pinky toe, and heel.", "Lift sternum softly while relaxing shoulders down.", "Crown of head reaches straight toward the ceiling."),
            commonMistakes = listOf("Locking knees aggressively backward.", "Flaring lower ribs out and arching lumbar spine."),
            coachScript = "Stand tall in Mountain Pose. Ground through all four corners of your feet, soften your knees, stack ribs over hips, and breathe slowly down into your belly.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.ABS, ActivationTier.PRIMARY, 52, "Gentle upright core brace"),
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.SECONDARY, 46, "Levels pelvis vertically"),
                    MuscleActivation(MuscleId.QUADS, ActivationTier.SECONDARY, 48, "Lifts kneecaps softly"),
                    MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.STABILIZER, 42, "Opens collarbones wide")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.ANKLES, StressLevel.LOW, "Share weight evenly front to back."),
                    JointLoad(JointId.KNEES, StressLevel.LOW, "Keep a micro-softness behind the kneecap.")
                ),
                postureAngles = listOf(PostureAngleCue("Spine", "180°", "Ears over shoulders over hips")),
                tempo = TempoSpec(0, 30, 0),
                breath = BreathPattern(4, 1, 5, "Inhale lengthening spine · Exhale grounding"),
                saferAlternativeHint = "Widen feet to hip-width apart for extra balance stability."
            )
        ),
        YogaPose(
            id = "cat_cow",
            name = "Cat-Cow Stretch",
            sanskritName = "Marjaryasana",
            intent = "Spine",
            holdSeconds = 40,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Lubricates every spinal vertebra", "Releases desk-bound upper back tightness", "Connects motion with breath"),
            alignmentTips = listOf("Stack wrists beneath shoulders and knees beneath hips.", "Inhale: drop belly, lift heart and tailbone (Cow).", "Exhale: press mat away and round spine gently (Cat)."),
            commonMistakes = listOf("Cranking the neck sharply upward.", "Rushing reps without matching exhale."),
            coachScript = "Flow smoothly between Cow and Cat. Inhale as your heart glides forward and belly softens. Exhale fully as you press the floor away and dome your upper back.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.ABS, ActivationTier.PRIMARY, 66, "Actively rounds spine in Cat"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.PRIMARY, 62, "Gently mobilizes lumbar curve"),
                    MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.SECONDARY, 58, "Spreads & retracts shoulder blades"),
                    MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.STABILIZER, 44, "Supports wrist weight")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.WRISTS, StressLevel.LOW, "Grip mat softly with finger pads."),
                    JointLoad(JointId.KNEES, StressLevel.LOW, "Place a folded towel beneath knees if tender.")
                ),
                postureAngles = listOf(PostureAngleCue("Arm Stack", "90°", "Vertical wrists under shoulders")),
                tempo = TempoSpec(4, 1, 4),
                breath = BreathPattern(4, 1, 4, "Inhale Cow · Exhale Cat"),
                saferAlternativeHint = "Perform seated on a chair with hands on thighs if wrists feel stiff."
            )
        ),
        YogaPose(
            id = "downward_dog",
            name = "Downward Dog",
            sanskritName = "Adho Mukha Svanasana",
            intent = "Mobility",
            holdSeconds = 40,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Decompresses spine after pressing & pulling", "Stretches hamstrings, calves, and lats", "Builds shoulder stability"),
            alignmentTips = listOf("Press index knuckle firmly into the floor.", "Bend knees generously to prioritize a long flat spine.", "Melt heels toward the floor without forcing them down."),
            commonMistakes = listOf("Rounding lower back to force heels flat.", "Shrugging shoulders tightly into the neck."),
            coachScript = "Lift your hips high and back in Downward Dog. Keep your spine long, bend your knees slightly if hamstrings feel tight, and send your breath wide into your ribs.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.PRIMARY, 84, "Deep posterior leg lengthening"),
                    MuscleActivation(MuscleId.CALVES, ActivationTier.PRIMARY, 78, "Stretches soleus & Achilles"),
                    MuscleActivation(MuscleId.LATS, ActivationTier.SECONDARY, 72, "Long overhead V-taper stretch"),
                    MuscleActivation(MuscleId.FRONT_DELTS, ActivationTier.STABILIZER, 66, "Presses torso smoothly back"),
                    MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 48, "Draws ribs softly inward")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.WRISTS, StressLevel.MODERATE, "Shift more weight backward into hips and legs."),
                    JointLoad(JointId.SHOULDERS, StressLevel.MODERATE, "Rotate outer arms gently downward away from ears.")
                ),
                postureAngles = listOf(
                    PostureAngleCue("Hip Peak", "90°", "Inverted V-shape spine line"),
                    PostureAngleCue("Knee Ease", "15°", "Soft bend if hamstrings pull")
                ),
                tempo = TempoSpec(0, 40, 0),
                breath = BreathPattern(4, 1, 5, "Slow nasal breath · Lengthen spine each exhale"),
                saferAlternativeHint = "Try Puppy Pose or Dolphin Pose to spare sensitive wrists."
            )
        ),
        YogaPose(
            id = "cobra_pose",
            name = "Cobra Pose",
            sanskritName = "Bhujangasana",
            intent = "Spine",
            holdSeconds = 30,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Opens tight chest from desk posture", "Strengthens spinal erectors gently", "Counters heavy pushing workouts"),
            alignmentTips = listOf("Press tops of feet firmly onto the mat.", "Keep elbows hugging tightly beside ribs.", "Lift chest using back muscles rather than pushing hard with hands."),
            commonMistakes = listOf("Locking elbows straight and jamming lower back.", "Hunching shoulders up toward ears."),
            coachScript = "Glide your chest forward into Cobra. Keep elbows tucked to your ribs, slide shoulder blades down your back, and keep breathing gently into your chest.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.PRIMARY, 78, "Gently strengthens lumbar spine"),
                    MuscleActivation(MuscleId.UPPER_BACK, ActivationTier.SECONDARY, 68, "Draws shoulder blades together"),
                    MuscleActivation(MuscleId.CHEST, ActivationTier.SECONDARY, 64, "Expands pectoral stretch"),
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.STABILIZER, 44, "Supports pelvic grounding")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.LOWER_BACK, StressLevel.MODERATE, "Stay low if any pinching appears in your waist."),
                    JointLoad(JointId.NECK, StressLevel.LOW, "Gaze slightly ahead of the mat edge.")
                ),
                postureAngles = listOf(PostureAngleCue("Chest Lift", "25°", "Gentle curve through upper back")),
                tempo = TempoSpec(0, 30, 0),
                breath = BreathPattern(4, 1, 4, "Inhale lifting softly · Exhale broadening collarbones"),
                saferAlternativeHint = "Switch to Sphinx Pose on forearms for zero wrist and gentler back load."
            )
        ),
        YogaPose(
            id = "childs_pose",
            name = "Child's Pose",
            sanskritName = "Balasana",
            intent = "Recovery",
            holdSeconds = 45,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Restores heart rate and lowers stress", "Decompresses lumbar spine & hips", "Stretches lats gently"),
            alignmentTips = listOf("Bring big toes together and widen knees comfortably.", "Let forehead rest softly on the mat or stacked palms.", "Walk fingertips slightly forward to lengthen your lats."),
            commonMistakes = listOf("Tensing neck or jaw instead of releasing.", "Forcing hips back if knees feel pinched."),
            coachScript = "Settle into Child's Pose. Soften your jaw, let your belly expand between your thighs, and allow every exhale to melt tension out of your lower back.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.LATS, ActivationTier.PRIMARY, 62, "Passive overhead stretch"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.PRIMARY, 66, "Gentle flexion release"),
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.SECONDARY, 58, "Relaxed deep hip crease")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.KNEES, StressLevel.LOW, "Place a rolled blanket behind knees if tight."),
                    JointLoad(JointId.HIPS, StressLevel.LOW, "Widen knees for extra comfort.")
                ),
                postureAngles = listOf(PostureAngleCue("Breathing", "360°", "Expand back ribs on inhale")),
                tempo = TempoSpec(0, 45, 0),
                breath = BreathPattern(4, 2, 6, "Long calming exhales"),
                saferAlternativeHint = "Rest torso forward on a firm pillow or bolster."
            )
        ),
        YogaPose(
            id = "warrior_two",
            name = "Warrior II",
            sanskritName = "Virabhadrasana II",
            intent = "Strength",
            holdSeconds = 35,
            isBilateral = true,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Builds lower-body endurance & hip opening", "Strengthens shoulders isometrically", "Sharpens focus and stability"),
            alignmentTips = listOf("Stack front knee directly above ankle.", "Point front knee straight ahead—never cave inward.", "Gaze smoothly over your front middle fingertip."),
            commonMistakes = listOf("Leaning torso way forward toward front knee.", "Lifting shoulders up while extending arms."),
            coachScript = "Ground deep into Warrior Two. Sink your hips low, open your front knee gently toward your pinky toe, reach long through both fingertips, and breathe steady.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.QUADS, ActivationTier.PRIMARY, 88, "Deep isometric leg hold"),
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.PRIMARY, 76, "Keeps front knee tracked out"),
                    MuscleActivation(MuscleId.ADDUCTORS, ActivationTier.SECONDARY, 68, "Opens inner thigh line"),
                    MuscleActivation(MuscleId.SIDE_DELTS, ActivationTier.SECONDARY, 62, "Holds arms parallel"),
                    MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 54, "Centers upright torso")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.KNEES, StressLevel.MODERATE, "Never let front knee travel past toes or cave inward."),
                    JointLoad(JointId.HIPS, StressLevel.LOW, "Keep torso vertical over pelvis.")
                ),
                postureAngles = listOf(
                    PostureAngleCue("Front Knee", "90°", "Stacked right above ankle"),
                    PostureAngleCue("Back Foot", "90°", "Grounded outer edge")
                ),
                tempo = TempoSpec(0, 35, 0),
                breath = BreathPattern(4, 1, 4, "Inhale reaching wide · Exhale sinking steady"),
                saferAlternativeHint = "Shorten your stance to reduce knee load while building stamina."
            )
        ),
        YogaPose(
            id = "bridge_pose",
            name = "Bridge Pose",
            sanskritName = "Setu Bandhasana",
            intent = "Posterior",
            holdSeconds = 35,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Activates glutes after long sitting", "Opens tight hip flexors & chest", "Supports lower-back resilience"),
            alignmentTips = listOf("Plant feet hip-width apart under knees.", "Press through heels and squeeze glutes to lift hips.", "Keep gaze straight up to protect your neck."),
            commonMistakes = listOf("Turning head side to side while hips are lifted.", "Flaring knees wide apart."),
            coachScript = "Drive your heels evenly down and rise into Bridge Pose. Keep your inner thighs gently engaged, lift your sternum softly, and breathe deep into your chest.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.PRIMARY, 86, "Primary hip lift driver"),
                    MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.SECONDARY, 72, "Anchors heels to mat"),
                    MuscleActivation(MuscleId.HIP_FLEXORS, ActivationTier.SECONDARY, 68, "Elongates tight front hips"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.STABILIZER, 56, "Supports gentle arch")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.NECK, StressLevel.LOW, "Keep chin lightly away from chest; never turn head."),
                    JointLoad(JointId.KNEES, StressLevel.LOW, "Keep toes pointing forward.")
                ),
                postureAngles = listOf(PostureAngleCue("Hip Lift", "170°", "Smooth knee-to-shoulder ramp")),
                tempo = TempoSpec(0, 35, 0),
                breath = BreathPattern(4, 2, 4, "Inhale expanding ribs · Exhale squeezing glutes"),
                saferAlternativeHint = "Slide a yoga block under your sacrum for a gentle restorative hold."
            )
        ),
        YogaPose(
            id = "low_lunge",
            name = "Low Lunge",
            sanskritName = "Anjaneyasana",
            intent = "Hips",
            holdSeconds = 35,
            isBilateral = true,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Unlocks tight hip flexors for better squats", "Stretches quads & groin", "Improves pelvic alignment"),
            alignmentTips = listOf("Keep front knee stacked cleanly over ankle.", "Scissor inner thighs softly together for stability.", "Lift arms overhead or rest palms on front thigh."),
            commonMistakes = listOf("Sinking deeply with a heavily arched lower back.", "Forgetting padding under back knee."),
            coachScript = "Melt softly into Low Lunge. Tuck your tailbone just a touch so you feel the stretch across the front of your hip rather than your lower back.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.HIP_FLEXORS, ActivationTier.PRIMARY, 92, "Deep psoas lengthening"),
                    MuscleActivation(MuscleId.QUADS, ActivationTier.PRIMARY, 74, "Front stabilization & back stretch"),
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.SECONDARY, 64, "Squeezing back glute deepens stretch"),
                    MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 52, "Prevents lumbar dumping")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.KNEES, StressLevel.MODERATE, "Cushion back knee with folded mat."),
                    JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Engage abs softly to stay tall.")
                ),
                postureAngles = listOf(PostureAngleCue("Front Knee", "90°", "Aligned over heel")),
                tempo = TempoSpec(0, 35, 0),
                breath = BreathPattern(4, 1, 5, "Exhale letting front hip soften"),
                saferAlternativeHint = "Keep hands on blocks or front knee if balance feels shaky."
            )
        ),
        YogaPose(
            id = "pigeon_pose",
            name = "Pigeon Pose",
            sanskritName = "Eka Pada Rajakapotasana",
            intent = "Hips",
            holdSeconds = 45,
            isBilateral = true,
            difficulty = Difficulty.INTERMEDIATE,
            benefits = listOf("Deeply releases outer glutes & piriformis", "Relieves hip tightness after leg day", "Improves squat depth & comfort"),
            alignmentTips = listOf("Keep hips level—slide a cushion under front hip if floating.", "Flex front foot gently to shield the knee.", "Walk hands forward only as far as breathing stays calm."),
            commonMistakes = listOf("Collapsing onto the front hip sideways.", "Ignoring any sharp knee discomfort."),
            coachScript = "Ease into Pigeon Pose. Square your hips softly toward the front edge, flex your front toes, and take long slow exhales to unlock the outer hip.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.GLUTES, ActivationTier.PRIMARY, 94, "Intense outer-hip release"),
                    MuscleActivation(MuscleId.HIP_FLEXORS, ActivationTier.SECONDARY, 76, "Long rear-leg stretch"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.STABILIZER, 42, "Soft forward fold support")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.KNEES, StressLevel.HIGH, "Stop immediately if knee feels torque—switch to Figure-4."),
                    JointLoad(JointId.HIPS, StressLevel.MODERATE, "Support floating hip with a folded blanket.")
                ),
                postureAngles = listOf(PostureAngleCue("Shin Angle", "45°", "Easier on knees than 90°")),
                tempo = TempoSpec(0, 45, 0),
                breath = BreathPattern(4, 2, 6, "Slow deep exhales release hip tension"),
                saferAlternativeHint = "Try Supine Figure-4 stretch on your back for 100% knee-safe hip relief."
            )
        ),
        YogaPose(
            id = "forward_fold",
            name = "Seated Forward Fold",
            sanskritName = "Paschimottanasana",
            intent = "Recovery",
            holdSeconds = 40,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Calms evening nervous system", "Lengthens hamstrings, calves, and spine", "Helps recovery after deadlifts"),
            alignmentTips = listOf("Sit on a folded blanket to tilt pelvis forward.", "Hinge from hips with a long spine before softening.", "Keep a tiny bend in knees if hamstrings resist."),
            commonMistakes = listOf("Yanking aggressively on toes with rounded back.", "Holding breath during deep stretch."),
            coachScript = "Inhale to lengthen tall, then hinge from your hips into Seated Forward Fold. Hold where you feel a gentle stretch along the backs of your legs and keep exhaling slowly.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.PRIMARY, 88, "Sustained posterior stretch"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.SECONDARY, 68, "Decompresses spinal fascia"),
                    MuscleActivation(MuscleId.CALVES, ActivationTier.SECONDARY, 58, "Flexed ankles extend stretch")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.LOWER_BACK, StressLevel.MODERATE, "Hinge from hip crease rather than curling waist.")
                ),
                postureAngles = listOf(PostureAngleCue("Hip Hinge", "60°", "Belly toward thighs first")),
                tempo = TempoSpec(0, 40, 0),
                breath = BreathPattern(4, 1, 6, "Exhale sinking 1cm deeper naturally"),
                saferAlternativeHint = "Loop a towel around feet and bend knees slightly."
            )
        ),
        YogaPose(
            id = "triangle_pose",
            name = "Triangle Pose",
            sanskritName = "Trikonasana",
            intent = "Mobility",
            holdSeconds = 35,
            isBilateral = true,
            difficulty = Difficulty.INTERMEDIATE,
            benefits = listOf("Lengthens obliques, lats & inner thighs", "Builds lateral core control", "Improves balance & hip awareness"),
            alignmentTips = listOf("Rest bottom hand lightly on shin—never press onto knee.", "Stack top shoulder directly above bottom shoulder.", "Rotate chest open gently toward the sky."),
            commonMistakes = listOf("Collapsing upper torso forward toward the ground.", "Locking front knee sharply."),
            coachScript = "Open wide into Triangle Pose. Press both feet into the floor, stack your shoulders cleanly, reach long through your top fingertips, and breathe into your side waist.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.OBLIQUES, ActivationTier.PRIMARY, 84, "Lateral stretch and brace"),
                    MuscleActivation(MuscleId.ADDUCTORS, ActivationTier.SECONDARY, 72, "Inner thigh lengthening"),
                    MuscleActivation(MuscleId.HAMSTRINGS, ActivationTier.SECONDARY, 68, "Front-leg support"),
                    MuscleActivation(MuscleId.SIDE_DELTS, ActivationTier.STABILIZER, 44, "Keeps arms extended")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.KNEES, StressLevel.LOW, "Keep micro-bend in front knee."),
                    JointLoad(JointId.NECK, StressLevel.LOW, "Look forward if gazing up feels tight.")
                ),
                postureAngles = listOf(PostureAngleCue("Shoulders", "180°", "Stacked in one clean plane")),
                tempo = TempoSpec(0, 35, 0),
                breath = BreathPattern(4, 1, 4, "Inhale expanding side ribs"),
                saferAlternativeHint = "Place bottom hand on a high block or chair seat."
            )
        ),
        YogaPose(
            id = "savasana",
            name = "Corpse Pose",
            sanskritName = "Savasana",
            intent = "Recovery",
            holdSeconds = 60,
            isBilateral = false,
            difficulty = Difficulty.BEGINNER,
            benefits = listOf("Lowers cortisol & speeds workout recovery", "Releases full-body muscle tension", "Anchors calm breath rhythm"),
            alignmentTips = listOf("Let feet fall open naturally.", "Turn palms upward beside hips.", "Scan from toes to forehead, releasing tension on each exhale."),
            commonMistakes = listOf("Skipping cooldown altogether.", "Checking notifications during the hold."),
            coachScript = "Close your eyes in Savasana. Let every muscle grow heavy into the floor. Breathe effortlessly and give your body a quiet minute to absorb your practice.",
            biomechanics = MovementBiomechanics(
                activations = listOf(
                    MuscleActivation(MuscleId.ABS, ActivationTier.STABILIZER, 18, "Soft belly breathing"),
                    MuscleActivation(MuscleId.LOWER_BACK, ActivationTier.STABILIZER, 16, "Neutral relaxed spine")
                ),
                jointLoads = listOf(
                    JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Place a pillow under knees for pure lumbar ease.")
                ),
                postureAngles = listOf(PostureAngleCue("Jaw & Hands", "Soft", "Unclench completely")),
                tempo = TempoSpec(0, 60, 0),
                breath = BreathPattern(4, 2, 6, "Slow belly inhale · Effortless exhale"),
                saferAlternativeHint = "Bend knees with feet wide and knees resting together if preferred."
            )
        )
    )

    val flows: List<YogaFlow> = listOf(
        YogaFlow(
            id = "morning_mobility",
            name = "Morning Mobility",
            intent = "Wake Up",
            description = "Open spine, shoulders, hips, and hamstrings before your day or lifting session.",
            durationMinutes = 6,
            difficulty = Difficulty.BEGINNER,
            poseIds = listOf("mountain_pose", "cat_cow", "downward_dog", "low_lunge", "warrior_two", "triangle_pose")
        ),
        YogaFlow(
            id = "spine_posture",
            name = "Spine & Posture Reset",
            intent = "Posture",
            description = "Undo desk slouch and complement heavy V-taper training with thoracic opening.",
            durationMinutes = 5,
            difficulty = Difficulty.BEGINNER,
            poseIds = listOf("cat_cow", "cobra_pose", "downward_dog", "bridge_pose", "childs_pose")
        ),
        YogaFlow(
            id = "hip_hamstring",
            name = "Hip & Hamstring Release",
            intent = "Lower Body",
            description = "Deep post-leg-day decompression targeting glutes, hip flexors, and hamstrings.",
            durationMinutes = 7,
            difficulty = Difficulty.INTERMEDIATE,
            poseIds = listOf("downward_dog", "low_lunge", "pigeon_pose", "forward_fold", "bridge_pose", "savasana")
        ),
        YogaFlow(
            id = "evening_wind_down",
            name = "Evening Wind-Down",
            intent = "Recovery",
            description = "Slow breath-paced sequence designed to calm your nervous system before sleep.",
            durationMinutes = 6,
            difficulty = Difficulty.BEGINNER,
            poseIds = listOf("cat_cow", "childs_pose", "forward_fold", "bridge_pose", "savasana")
        )
    )

    fun findPose(id: String): YogaPose? = poses.find { it.id == id }
    fun findFlow(id: String): YogaFlow? = flows.find { it.id == id }
    fun posesForFlow(flow: YogaFlow): List<YogaPose> = flow.poseIds.mapNotNull { findPose(it) }
}
