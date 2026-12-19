package com.example.data

import com.example.model.ActivationTier
import com.example.model.BreathPattern
import com.example.model.Difficulty
import com.example.model.Equipment
import com.example.model.Exercise
import com.example.model.ExerciseCategory
import com.example.model.JointId
import com.example.model.JointLoad
import com.example.model.MovementBiomechanics
import com.example.model.MuscleActivation
import com.example.model.MuscleId
import com.example.model.PostureAngleCue
import com.example.model.StressLevel
import com.example.model.TempoSpec
import com.example.model.VisualGuideType

object FullExerciseCatalog {

    private fun ex(
        id: String,
        name: String,
        muscleGroup: String,
        category: ExerciseCategory,
        sets: Int,
        reps: String,
        rest: Int,
        difficulty: Difficulty,
        targetMuscles: List<String>,
        guide: VisualGuideType,
        upper: Boolean,
        tip1: String,
        tip2: String,
        tip3: String,
        mistake1: String,
        mistake2: String
    ): Exercise = Exercise(
        id = id,
        name = name,
        muscleGroup = muscleGroup,
        category = category,
        sets = sets,
        reps = reps,
        restSeconds = rest,
        formTips = listOf(tip1, tip2, tip3),
        commonMistakes = listOf(mistake1, mistake2, "Rushing through the eccentric lowering phase."),
        coachScript = "$name trains $muscleGroup. $tip1 $tip2 Maintain smooth breathing and control every rep.",
        difficulty = difficulty,
        targetMuscles = targetMuscles,
        visualGuide = guide,
        isUpperRender = upper
    )

    val extendedExercises: List<Exercise> = ExerciseData.exercises + listOf(
        // CHEST (+6)
        ex("incline_db_press", "Incline DB Press", "Upper Chest / Delts", ExerciseCategory.UPPER, 4, "8–12", 90, Difficulty.INTERMEDIATE, listOf("upper chest", "front delts", "triceps"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Set bench angle to 30 degrees for upper-chest bias.", "Lower dumbbells smoothly beside outer upper pecs.", "Press up and slightly inward without clanging weights.",
            "Setting the bench too steep (45°+ turns into shoulders).", "Flaring elbows straight outward."),
        ex("dumbbell_fly", "Dumbbell Flyes", "Chest", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.INTERMEDIATE, listOf("chest", "front delts"), VisualGuideType.RAISE_LATERAL, true,
            "Maintain a soft 15° elbow bend throughout the arc.", "Open arms wide until you feel a deep pectoral stretch.", "Squeeze inner chest bringing elbows together overhead.",
            "Dropping too deep and straining the front shoulder capsule.", "Turning the fly into a press."),
        ex("cable_crossover", "Cable Crossover", "Chest", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("chest", "front delts"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Step slightly ahead with staggered stance for stability.", "Sweep hands down and across centerline at sternum height.", "Pause 1 second squeezing inner pecs at peak.",
            "Leaning excessively forward using momentum.", "Shrugging traps upward."),
        ex("chest_dips", "Chest Dips", "Lower Chest / Triceps", ExerciseCategory.UPPER, 3, "8–12", 90, Difficulty.ADVANCED, listOf("chest", "triceps", "front delts"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Lean torso forward 20–30° to emphasize lower chest.", "Lower smoothly until shoulders sit slightly below elbows.", "Drive upward while keeping shoulders packed down.",
            "Dropping uncontrollably into deep shoulder stretch.", "Swinging legs forward for bounce."),
        ex("decline_push_up", "Decline Push-ups", "Upper Chest", ExerciseCategory.UPPER, 3, "10–15", 60, Difficulty.INTERMEDIATE, listOf("upper chest", "front delts", "core"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Elevate feet securely on a bench or sturdy step.", "Keep abs tight so lower back stays flat.", "Lower upper chest toward the floor with elbows tucked 45°.",
            "Letting hips sag downward under gravity.", "Shortening range of motion."),
        ex("diamond_push_up", "Diamond Push-ups", "Triceps / Inner Chest", ExerciseCategory.UPPER, 3, "10–14", 60, Difficulty.INTERMEDIATE, listOf("triceps", "chest", "front delts"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Form a soft diamond with thumbs and index fingers beneath sternum.", "Track elbows backward close to ribs.", "Push firmly to full lockout.",
            "Flaring elbows straight outward.", "Collapsing shoulders into ears."),

        // BACK (+7)
        ex("barbell_row", "Barbell Row", "Back / Thickness", ExerciseCategory.UPPER, 4, "8–10", 90, Difficulty.INTERMEDIATE, listOf("lats", "rhomboids", "lower back"), VisualGuideType.ROW_HORIZONTAL, true,
            "Hinge torso cleanly around 45° with neutral flat spine.", "Pull bar smoothly to lower ribs / upper navel.", "Control the weight back down without rounding lumbar.",
            "Standing nearly upright and shrugging.", "Jerking the hips to heave weight up."),
        ex("single_arm_db_row", "Single-Arm DB Row", "Back / Lats", ExerciseCategory.UPPER, 3, "10–12 / side", 60, Difficulty.BEGINNER, listOf("lats", "rhomboids", "biceps"), VisualGuideType.ROW_HORIZONTAL, true,
            "Brace opposite hand firmly on bench with flat back.", "Sweep elbow backward in an arc toward your hip.", "Pause briefly squeezing the working lat.",
            "Twisting torso open to cheat extra height.", "Pulling straight up with biceps only."),
        ex("face_pull", "Face Pulls", "Rear Delts / Upper Back", ExerciseCategory.UPPER, 3, "15–20", 60, Difficulty.BEGINNER, listOf("rear delts", "rotator cuff", "mid traps"), VisualGuideType.ROW_HORIZONTAL, true,
            "Set rope pulley at upper chest or forehead level.", "Pull rope toward temples while rotating thumbs backward.", "Pause 1 second squeezing rear delts.",
            "Using too much weight and leaning backward.", "Dropping elbows below shoulders."),
        ex("straight_arm_pulldown", "Straight-Arm Pulldown", "Lats (Isolation)", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("lats", "teres major", "core"), VisualGuideType.PULL_VERTICAL, true,
            "Keep soft locked elbows and hinged chest posture.", "Arc bar smoothly down to thighs using pure lats.", "Return high for a full overhead lat stretch.",
            "Bending elbows into a tricep pushdown.", "Standing too close to the pulley stack."),
        ex("chin_ups", "Chin-ups", "Lats / Biceps", ExerciseCategory.UPPER, 3, "6–10", 90, Difficulty.INTERMEDIATE, listOf("lats", "biceps", "core"), VisualGuideType.PULL_VERTICAL, true,
            "Use underhand shoulder-width grip.", "Pull chest smoothly toward bar with elbows tucked.", "Lower all the way down with control.",
            "Using kip swing from hips.", "Stopping halfway down."),
        ex("inverted_row", "Inverted Row", "Mid-Back / Posture", ExerciseCategory.UPPER, 3, "10–14", 60, Difficulty.BEGINNER, listOf("rhomboids", "lats", "rear delts"), VisualGuideType.ROW_HORIZONTAL, true,
            "Set bar at waist height and hold rigid straight plank.", "Pull sternum cleanly up to bar squeezing shoulder blades.", "Lower slowly keeping hips lifted.",
            "Letting hips sag behind torso.", "Cranking chin forward to reach bar."),
        ex("t_bar_row", "T-Bar Row", "Mid-Back / Lats", ExerciseCategory.UPPER, 3, "8–12", 90, Difficulty.INTERMEDIATE, listOf("upper back", "lats", "erectors"), VisualGuideType.ROW_HORIZONTAL, true,
            "Keep chest proud and hinge firmly from hips.", "Drive elbows back tight along ribs.", "Squeeze mid-back cleanly before lowering.",
            "Rounding upper or lower back.", "Bouncing plates off the floor."),

        // SHOULDERS (+5)
        ex("arnold_press", "Arnold Press", "Shoulders (All Heads)", ExerciseCategory.UPPER, 3, "10–12", 75, Difficulty.INTERMEDIATE, listOf("front delts", "side delts", "triceps"), VisualGuideType.PRESS_OVERHEAD, true,
            "Start palms facing your face at chin height.", "Rotate wrists smoothly outward as you press overhead.", "Reverse the rotation slowly while lowering.",
            "Arching lower back when fatigued.", "Rushing the mid-rep rotation."),
        ex("rear_delt_fly", "Rear Delt Flyes", "Rear Delts", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("rear delts", "rhomboids"), VisualGuideType.RAISE_LATERAL, true,
            "Hinge forward cleanly or sit chest-down on incline bench.", "Sweep light dumbbells wide leading with pinkies down.", "Control the return with zero swing.",
            "Pinching traps hard instead of isolating rear delts.", "Using heavy momentum."),
        ex("cable_lateral_raise", "Cable Lateral Raise", "Side Delts", ExerciseCategory.UPPER, 4, "12–15 / side", 60, Difficulty.INTERMEDIATE, listOf("side delts"), VisualGuideType.RAISE_LATERAL, true,
            "Set pulley at wrist height for constant bottom tension.", "Raise arm slightly forward in the scapular plane.", "Control all the way past the thigh on descent.",
            "Leaning excessively away to cheat the start.", "Shrugging shoulder upward."),
        ex("front_raise", "Front Raise", "Front Delts", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("front delts", "upper chest"), VisualGuideType.RAISE_LATERAL, true,
            "Stand tall with core braced and soft elbows.", "Raise weights smoothly just to eye height.", "Lower for 3 controlled seconds.",
            "Rocking torso backward at start.", "Lifting far above shoulder line."),
        ex("pike_push_up", "Pike Push-ups", "Shoulders / Triceps", ExerciseCategory.UPPER, 3, "8–12", 75, Difficulty.INTERMEDIATE, listOf("front delts", "side delts", "triceps"), VisualGuideType.PRESS_OVERHEAD, true,
            "Lift hips high into an inverted V shape.", "Lower crown of head slightly ahead of fingertips.", "Press cleanly back through arms.",
            "Flaring elbows excessively wide.", "Turning into a flat push-up."),

        // ARMS (+8)
        ex("barbell_curl", "Barbell Curl", "Biceps", ExerciseCategory.UPPER, 3, "8–12", 60, Difficulty.BEGINNER, listOf("biceps", "forearms"), VisualGuideType.PULL_VERTICAL, true,
            "Pin elbows softly beside ribs.", "Curl bar smoothly up without rolling shoulders forward.", "Lower slowly into near-full extension.",
            "Swinging hips to initiate the rep.", "Cutting the bottom stretch short."),
        ex("hammer_curl", "Hammer Curl", "Biceps / Brachialis", ExerciseCategory.UPPER, 3, "10–12", 60, Difficulty.BEGINNER, listOf("biceps", "forearms"), VisualGuideType.PULL_VERTICAL, true,
            "Hold dumbbells with neutral thumbs-up grip.", "Keep elbows stationary against ribs.", "Squeeze firmly at top and descend slowly.",
            "Swinging shoulders forward.", "Dropping weights rapidly."),
        ex("incline_db_curl", "Incline DB Curl", "Biceps (Long Head)", ExerciseCategory.UPPER, 3, "10–12", 60, Difficulty.INTERMEDIATE, listOf("biceps"), VisualGuideType.PULL_VERTICAL, true,
            "Set bench to 45° and let arms hang vertically.", "Keep elbows fixed pointing toward floor.", "Curl smoothly with supinated wrists.",
            "Drifting elbows forward on concentric.", "Arching lower back off pad."),
        ex("cable_curl", "Cable Curl", "Biceps", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("biceps", "forearms"), VisualGuideType.PULL_VERTICAL, true,
            "Stand tall one step back for continuous cable tension.", "Keep wrists straight and elbows pinned.", "Control the lowering tempo cleanly.",
            "Leaning back to heave stack.", "Moving elbows forward."),
        ex("tricep_pushdown", "Tricep Rope Pushdown", "Triceps", ExerciseCategory.UPPER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("triceps"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Keep upper arms glued against torso sides.", "Extend forearms downward and flare rope apart at bottom.", "Control upward to ~90° elbow bend.",
            "Leaning chest over rope to push with bodyweight.", "Letting elbows flare outward."),
        ex("overhead_tricep_ext", "Overhead Tricep Ext.", "Triceps (Long Head)", ExerciseCategory.UPPER, 3, "10–12", 60, Difficulty.INTERMEDIATE, listOf("triceps"), VisualGuideType.PRESS_OVERHEAD, true,
            "Keep biceps near ears with ribs tucked down.", "Lower smoothly for a deep long-head stretch.", "Extend tall to full lockout.",
            "Arching lower back excessively.", "Flaring elbows very wide."),
        ex("skull_crusher", "Skull Crushers", "Triceps", ExerciseCategory.UPPER, 3, "10–12", 75, Difficulty.INTERMEDIATE, listOf("triceps"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Angle upper arms slightly backward behind vertical.", "Lower EZ bar softly behind forehead.", "Extend cleanly with shoulders still.",
            "Flaring elbows out sideways.", "Dropping bar rapidly toward face."),
        ex("close_grip_bench", "Close-Grip Bench", "Triceps / Chest", ExerciseCategory.UPPER, 3, "8–10", 90, Difficulty.INTERMEDIATE, listOf("triceps", "chest", "front delts"), VisualGuideType.PUSH_HORIZONTAL, true,
            "Place hands shoulder-width apart to protect wrists.", "Tuck elbows tightly alongside ribs.", "Press bar smoothly over mid-chest.",
            "Gripping overly narrow causing wrist pain.", "Bouncing off sternum."),

        // CORE (+6)
        ex("hanging_knee_raise", "Hanging Knee Raise", "Lower Abs", ExerciseCategory.CORE, 3, "10–15", 60, Difficulty.INTERMEDIATE, listOf("abs", "hip flexors", "forearms"), VisualGuideType.CORE_ALTERNATING, false,
            "Start in still dead hang with shoulders packed.", "Curl pelvis upward toward ribs instead of swinging.", "Lower legs slowly to stop momentum.",
            "Swinging torso front to back.", "Lifting knees with hips only."),
        ex("russian_twist", "Russian Twist", "Obliques", ExerciseCategory.CORE, 3, "16 / side", 45, Difficulty.BEGINNER, listOf("obliques", "abs"), VisualGuideType.CORE_ALTERNATING, false,
            "Sit tall with chest proud and slight lean back.", "Rotate ribs cleanly side to side—not just hands.", "Keep exhales smooth on every twist.",
            "Hunching lower back sharply.", "Spinning arms rapidly without torso turn."),
        ex("side_plank", "Side Plank", "Obliques / Core", ExerciseCategory.CORE, 3, "30 sec / side", 45, Difficulty.BEGINNER, listOf("obliques", "glutes", "shoulders"), VisualGuideType.PLANK_HOLD, false,
            "Stack elbow strictly under shoulder.", "Lift hips into a crisp diagonal straight line.", "Hold breath steady and squeeze glutes.",
            "Letting top hip roll forward.", "Sagging bottom shoulder."),
        ex("ab_rollout", "Ab Wheel Rollout", "Core (Deep Abs)", ExerciseCategory.CORE, 3, "8–12", 75, Difficulty.ADVANCED, listOf("abs", "lats", "shoulders"), VisualGuideType.PLANK_HOLD, false,
            "Tuck tailbone under hard before rolling out.", "Stop immediately before lower back starts arching.", "Pull wheel back with lats and deep abs.",
            "Dropping belly toward floor.", "Bending hips back on return."),
        ex("mountain_climbers", "Mountain Climbers", "Core / Conditioning", ExerciseCategory.CORE, 3, "30–40 sec", 45, Difficulty.BEGINNER, listOf("abs", "hip flexors", "shoulders"), VisualGuideType.PUSH_HORIZONTAL, false,
            "Keep wrists stacked under shoulders in crisp plank.", "Drive knees cleanly toward chest without bouncing hips.", "Breathe rhythmically through nose and mouth.",
            "Piking hips high into a triangle.", "Dropping shoulders back behind hands."),
        ex("hollow_body_hold", "Hollow Body Hold", "Core", ExerciseCategory.CORE, 3, "30 sec", 45, Difficulty.INTERMEDIATE, listOf("abs", "hip flexors"), VisualGuideType.CORE_ALTERNATING, false,
            "Glue entire lower back flat against floor.", "Lift shoulder blades slightly and reach long.", "Bend knees if lower back lifts off mat.",
            "Leaving a big gap under lumbar spine.", "Holding breath rigidly."),

        // LEGS / LOWER BODY (+12)
        ex("bulgarian_split_squat", "Bulgarian Split Squat", "Quads / Glutes", ExerciseCategory.LOWER, 3, "8–12 / leg", 90, Difficulty.INTERMEDIATE, listOf("quads", "glutes", "hamstrings"), VisualGuideType.SQUAT, false,
            "Rest rear laces lightly on bench; load 90% on front leg.", "Lower hips smoothly until back knee nears floor.", "Drive up evenly through whole front foot.",
            "Stance too narrow causing knee wobble.", "Letting front knee cave inward."),
        ex("leg_press", "Leg Press", "Quads / Glutes", ExerciseCategory.LOWER, 4, "10–12", 90, Difficulty.BEGINNER, listOf("quads", "glutes"), VisualGuideType.SQUAT, false,
            "Plant feet mid-sled shoulder width apart.", "Lower sled until knees reach ~90° with hips glued down.", "Press through mid-foot without violently locking knees.",
            "Letting tailbone peel upward off pad.", "Fully snapping knees straight at top."),
        ex("walking_lunges", "Walking Lunges", "Quads / Glutes", ExerciseCategory.LOWER, 3, "10 / leg", 75, Difficulty.BEGINNER, listOf("quads", "glutes", "calves"), VisualGuideType.SQUAT, false,
            "Take balanced step landing heel-to-midfoot.", "Drop back knee gently just above floor.", "Drive cleanly forward into tall upright stride.",
            "Front knee collapsing inward.", "Short choppy strides."),
        ex("goblet_squat", "Goblet Squat", "Quads / Core", ExerciseCategory.LOWER, 3, "10–12", 75, Difficulty.BEGINNER, listOf("quads", "glutes", "abs"), VisualGuideType.SQUAT, false,
            "Hug dumbbell vertically snug against upper sternum.", "Sit elbows smoothly inside knees at depth.", "Keep chest proud driving up through whole foot.",
            "Letting elbows drift forward away from chest.", "Lifting heels off floor."),
        ex("hip_thrust", "Hip Thrust", "Glutes", ExerciseCategory.LOWER, 4, "10–12", 90, Difficulty.BEGINNER, listOf("glutes", "hamstrings", "core"), VisualGuideType.HINGE, false,
            "Rest upper back edge cleanly on bench pad.", "Drive heels hard and tuck pelvis at top lockout.", "Keep chin gently tucked looking slightly ahead.",
            "Hyperextending lower back instead of squeezing glutes.", "Feet positioned too close or far."),
        ex("leg_curl", "Leg Curl", "Hamstrings", ExerciseCategory.LOWER, 3, "10–14", 60, Difficulty.BEGINNER, listOf("hamstrings"), VisualGuideType.HINGE, false,
            "Align machine pivot directly beside knee joint.", "Curl heels firmly while keeping hips pressed down.", "Lower over 3 controlled seconds.",
            "Lifting hips upward to cheat the curl.", "Dropping stack rapidly."),
        ex("leg_extension", "Leg Extension", "Quads", ExerciseCategory.LOWER, 3, "12–15", 60, Difficulty.BEGINNER, listOf("quads"), VisualGuideType.SQUAT, false,
            "Sit snug with ankle pad resting just above foot crease.", "Extend smoothly and squeeze quads 1 second at top.", "Control descent cleanly without slamming.",
            "Kicking fast with momentum.", "Leaning torso forward."),
        ex("seated_calf_raise", "Seated Calf Raise", "Calves (Soleus)", ExerciseCategory.LOWER, 3, "15–20", 45, Difficulty.BEGINNER, listOf("calves"), VisualGuideType.CALF_RAISE, false,
            "Lower heels fully into deep 1-second bottom stretch.", "Drive cleanly through big toe balls.", "Pause briefly at peak squeeze.",
            "Bouncing rapidly off bottom.", "Rolling ankles outward."),
        ex("sumo_squat", "Sumo Squat", "Inner Thighs / Glutes", ExerciseCategory.LOWER, 3, "10–12", 75, Difficulty.BEGINNER, listOf("adductors", "glutes", "quads"), VisualGuideType.SQUAT, false,
            "Stand wide with toes angled ~35° outward.", "Push knees wide along exact toe line.", "Keep torso tall throughout descent and drive.",
            "Collapsing knees inward at bottom.", "Pitching chest sharply forward."),
        ex("glute_bridge", "Glute Bridge", "Glutes / Core", ExerciseCategory.LOWER, 3, "12–15", 45, Difficulty.BEGINNER, listOf("glutes", "hamstrings", "abs"), VisualGuideType.HINGE, false,
            "Keep feet hip-width apart close to glutes.", "Drive through heels pausing 1 second at top.", "Lower hips gently without slapping floor.",
            "Overarching lower back at top.", "Pushing through toes only."),
        ex("step_ups", "Step-ups", "Quads / Glutes", ExerciseCategory.LOWER, 3, "10 / leg", 60, Difficulty.BEGINNER, listOf("quads", "glutes", "calves"), VisualGuideType.SQUAT, false,
            "Place entire working foot flat on sturdy box.", "Lean slightly forward and drive up without pushing off back toe.", "Lower smoothly taking 2 full seconds.",
            "Vaulting upward off rear leg.", "Knee wobbling inward."),
        ex("wall_sit", "Wall Sit", "Quads (Isometric)", ExerciseCategory.LOWER, 3, "35–45 sec", 60, Difficulty.BEGINNER, listOf("quads", "glutes"), VisualGuideType.SQUAT, false,
            "Slide down until thighs sit parallel with floor (90°).", "Keep entire back and shoulders pressed flat against wall.", "Breathe steadily keeping weight through heels.",
            "Resting palms heavily on knees.", "Sliding knees far ahead of ankles."),

        // CONDITIONING & FULL-BODY (+4)
        ex("kettlebell_swing", "Kettlebell Swing", "Glutes / Conditioning", ExerciseCategory.LOWER, 3, "15–20", 60, Difficulty.INTERMEDIATE, listOf("glutes", "hamstrings", "core", "lats"), VisualGuideType.HINGE, false,
            "Explode hips forward while keeping arms loose like ropes.", "Stand tall into sharp plank at top; never lean back.", "Wait until bell nears hips before hinging back.",
            "Turning the hinge into a front squat.", "Lifting bell using shoulders."),
        ex("box_jump", "Box Jump", "Power / Legs", ExerciseCategory.LOWER, 3, "6–8", 90, Difficulty.INTERMEDIATE, listOf("quads", "glutes", "calves"), VisualGuideType.SQUAT, false,
            "Swing arms back into quick quarter-squat load.", "Land softly on box with full feet and bent knees.", "Step down gently between reps to protect Achilles.",
            "Landing stiff-legged with loud impact.", "Jumping down backwards repeatedly."),
        ex("farmers_carry", "Farmer's Carry", "Grip / Core / Traps", ExerciseCategory.CORE, 3, "30–40 sec", 60, Difficulty.BEGINNER, listOf("forearms", "upper back", "abs", "obliques"), VisualGuideType.PLANK_HOLD, true,
            "Stand tall packing shoulders slightly back and down.", "Walk crisp controlled steps with zero side-to-side sway.", "Keep gaze straight ahead.",
            "Shrugging ears upward.", "Short leaning shuffle steps."),
        ex("good_morning", "Bodyweight Good Morning", "Hamstrings / Back", ExerciseCategory.LOWER, 3, "12–15", 45, Difficulty.BEGINNER, listOf("hamstrings", "glutes", "lower back"), VisualGuideType.HINGE, false,
            "Hands light behind head with elbows open wide.", "Push hips straight back keeping spine completely neutral.", "Stand tall squeezing glutes softly.",
            "Pulling forward on the neck.", "Locking knees rigidly straight.")
    )

    fun equipmentFor(exerciseId: String): Equipment = when (exerciseId) {
        "pull_ups", "push_ups", "plank", "dead_bug", "decline_push_up", "diamond_push_up",
        "chin_ups", "inverted_row", "pike_push_up", "hanging_knee_raise", "russian_twist",
        "side_plank", "mountain_climbers", "hollow_body_hold", "walking_lunges", "sumo_squat",
        "glute_bridge", "step_ups", "box_jump", "wall_sit", "good_morning", "chest_dips" -> Equipment.BODYWEIGHT
        "lateral_raise", "incline_db_press", "dumbbell_fly", "single_arm_db_row", "arnold_press",
        "rear_delt_fly", "front_raise", "hammer_curl", "incline_db_curl", "goblet_squat",
        "bulgarian_split_squat", "farmers_carry", "kettlebell_swing" -> Equipment.DUMBBELL
        "bench_press", "overhead_press", "squat", "romanian_deadlift", "barbell_row",
        "barbell_curl", "skull_crusher", "close_grip_bench", "hip_thrust", "t_bar_row" -> Equipment.BARBELL
        "lat_pulldown", "seated_row", "cable_crossover", "face_pull", "straight_arm_pulldown",
        "cable_lateral_raise", "cable_curl", "tricep_pushdown", "overhead_tricep_ext" -> Equipment.CABLE
        else -> Equipment.MACHINE
    }

    fun saferSwapsFor(exerciseId: String): List<String> = when (exerciseId) {
        "pull_ups", "chin_ups" -> listOf("lat_pulldown", "inverted_row")
        "overhead_press", "arnold_press" -> listOf("lateral_raise", "cable_lateral_raise")
        "bench_press", "chest_dips" -> listOf("push_ups", "cable_crossover")
        "barbell_row", "t_bar_row" -> listOf("seated_row", "single_arm_db_row")
        "squat" -> listOf("goblet_squat", "leg_press")
        "romanian_deadlift" -> listOf("glute_bridge", "hip_thrust")
        "bulgarian_split_squat", "box_jump" -> listOf("glute_bridge", "step_ups")
        "ab_rollout", "hanging_knee_raise" -> listOf("dead_bug", "plank")
        "push_ups", "diamond_push_up", "decline_push_up" -> listOf("cable_crossover", "dumbbell_fly")
        else -> listOf("seated_row", "glute_bridge")
    }

    fun findById(id: String): Exercise? = extendedExercises.find { it.id == id }

    // Smart biomechanics resolver covering ALL 60 exercises seamlessly!
    fun biomechanicsFor(exercise: Exercise): MovementBiomechanics {
        AnatomyCatalog.byExerciseId[exercise.id]?.let { return it }

        val targetSet = exercise.targetMuscles.joinToString(" ").lowercase()
        val activations = mutableListOf<MuscleActivation>()
        fun add(m: MuscleId, tier: ActivationTier, pct: Int, role: String) {
            if (activations.none { it.muscle == m }) activations.add(MuscleActivation(m, tier, pct, role))
        }

        if ("chest" in targetSet || "pec" in targetSet) add(MuscleId.CHEST, ActivationTier.PRIMARY, 92, "Primary horizontal pressing force")
        if ("lat" in targetSet) add(MuscleId.LATS, ActivationTier.PRIMARY, 92, "Drives width & vertical/horizontal pull")
        if ("rhomboid" in targetSet || "trap" in targetSet || "mid" in targetSet) add(MuscleId.UPPER_BACK, ActivationTier.PRIMARY, 86, "Postural mid-back retraction")
        if ("side delt" in targetSet) add(MuscleId.SIDE_DELTS, ActivationTier.PRIMARY, 94, "Key shoulder-width cap builder")
        if ("rear delt" in targetSet) add(MuscleId.REAR_DELTS, ActivationTier.PRIMARY, 88, "Balances shoulder capsule & posture")
        if ("front delt" in targetSet) add(MuscleId.FRONT_DELTS, ActivationTier.SECONDARY, 72, "Assists forward pressing & lift")
        if ("bicep" in targetSet) add(MuscleId.BICEPS, ActivationTier.PRIMARY, 88, "Drives elbow flexion under load")
        if ("tricep" in targetSet) add(MuscleId.TRICEPS, ActivationTier.PRIMARY, 90, "Drives elbow extension & lockout")
        if ("forearm" in targetSet) add(MuscleId.FOREARMS, ActivationTier.STABILIZER, 66, "Grip stability throughout set")
        if ("oblique" in targetSet) add(MuscleId.OBLIQUES, ActivationTier.PRIMARY, 86, "Rotational & side-trunk bracing")
        if ("abs" in targetSet || "core" in targetSet) add(MuscleId.ABS, ActivationTier.PRIMARY, 84, "Deep spine protection & waist brace")
        if ("hip flexor" in targetSet) add(MuscleId.HIP_FLEXORS, ActivationTier.SECONDARY, 68, "Controls hip drive and lift")
        if ("quad" in targetSet) add(MuscleId.QUADS, ActivationTier.PRIMARY, 92, "Powers knee extension & depth control")
        if ("glute" in targetSet) add(MuscleId.GLUTES, ActivationTier.PRIMARY, 90, "Primary hip extensor power")
        if ("hamstring" in targetSet) add(MuscleId.HAMSTRINGS, ActivationTier.PRIMARY, 90, "Controls hinge & knee stability")
        if ("adductor" in targetSet) add(MuscleId.ADDUCTORS, ActivationTier.SECONDARY, 72, "Inner-thigh stance control")
        if ("lower back" in targetSet || "erector" in targetSet) add(MuscleId.LOWER_BACK, ActivationTier.SECONDARY, 72, "Guards neutral spine under load")
        if ("calf" in targetSet || "calves" in targetSet) add(MuscleId.CALVES, ActivationTier.PRIMARY, 94, "Ankle extension drive")

        if (activations.isEmpty()) {
            add(MuscleId.ABS, ActivationTier.STABILIZER, 60, "Stabilizes trunk alignment")
            add(MuscleId.UPPER_BACK, ActivationTier.SECONDARY, 70, "Supports healthy posture")
        }

        val joints = when (exercise.category) {
            ExerciseCategory.UPPER -> listOf(
                JointLoad(JointId.SHOULDERS, if ("overhead" in exercise.name.lowercase() || "dip" in exercise.name.lowercase()) StressLevel.HIGH else StressLevel.MODERATE, "Pack shoulder blades down and avoid shrugging."),
                JointLoad(JointId.ELBOWS, StressLevel.LOW, "Stop short of violent lockout snaps.")
            )
            ExerciseCategory.CORE -> listOf(
                JointLoad(JointId.LOWER_BACK, StressLevel.MODERATE, "Keep ribs tucked and lumbar neutral; stop if arching.")
            )
            else -> listOf(
                JointLoad(JointId.KNEES, StressLevel.MODERATE, "Track knees aligned directly over middle toes."),
                JointLoad(JointId.LOWER_BACK, StressLevel.LOW, "Brace core gently through full range.")
            )
        }

        return MovementBiomechanics(
            activations = activations.sortedByDescending { it.peakPercent },
            jointLoads = joints,
            postureAngles = listOf(
                PostureAngleCue("Control", "3s", "Slow lowering phase"),
                PostureAngleCue("Alignment", "Neutral", "Stacked joints throughout")
            ),
            tempo = TempoSpec(3, 1, 1),
            breath = BreathPattern(2, 1, 2, "Inhale on lowering · Exhale on effort"),
            saferAlternativeHint = "Swap to ${saferSwapsFor(exercise.id).firstOrNull()?.let { findById(it)?.name } ?: "a lighter variation"} for reduced joint stress."
        )
    }
}
