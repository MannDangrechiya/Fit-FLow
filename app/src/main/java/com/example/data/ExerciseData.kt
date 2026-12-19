package com.example.data

import com.example.model.Difficulty
import com.example.model.Exercise
import com.example.model.ExerciseCategory
import com.example.model.VisualGuideType

object ExerciseData {
    val exercises: List<Exercise> = listOf(
        Exercise(
            id = "pull_ups",
            name = "Pull-ups",
            muscleGroup = "Back / Lats",
            category = ExerciseCategory.UPPER,
            sets = 3,
            reps = "8–12",
            restSeconds = 90,
            formTips = listOf(
                "Grip slightly wider than shoulder width with thumbs wrapped.",
                "Depress your shoulder blades first before bending your elbows.",
                "Drive elbows down toward your back pockets until chin clears the bar."
            ),
            commonMistakes = listOf(
                "Using hip swing or kipping momentum to clear the bar.",
                "Shrugging shoulders up toward your ears at the top."
            ),
            coachScript = "Pull-ups build width for your V-taper. Start in an active hang, brace your core, pull your shoulder blades down, and drive your elbows smoothly toward your ribs. Pause briefly at the top, then lower with full control.",
            difficulty = Difficulty.INTERMEDIATE,
            targetMuscles = listOf("lats", "biceps", "rhomboids", "rear delts"),
            visualGuide = VisualGuideType.PULL_VERTICAL,
            isUpperRender = true
        ),
        Exercise(
            id = "push_ups",
            name = "Push-ups",
            muscleGroup = "Chest / Triceps",
            category = ExerciseCategory.UPPER,
            sets = 3,
            reps = "12–15",
            restSeconds = 60,
            formTips = listOf(
                "Set hands slightly wider than shoulders and screw palms into the floor.",
                "Keep elbows tucked around 45 degrees from your torso.",
                "Squeeze glutes and abs so your body forms one rigid line."
            ),
            commonMistakes = listOf(
                "Letting lower back sag toward the floor.",
                "Flaring elbows straight out at 90 degrees."
            ),
            coachScript = "Push-ups train chest thickness and shoulder stability. Lock your glutes and ribs down into a straight plank, lower your chest smoothly with elbows at forty-five degrees, and push the floor away until your shoulder blades spread at the top.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("chest", "triceps", "front delts", "core"),
            visualGuide = VisualGuideType.PUSH_HORIZONTAL,
            isUpperRender = true
        ),
        Exercise(
            id = "lateral_raise",
            name = "Lateral Raise",
            muscleGroup = "Shoulders (Side Delts)",
            category = ExerciseCategory.UPPER,
            sets = 4,
            reps = "12–15",
            restSeconds = 60,
            formTips = listOf(
                "Stand tall with a slight forward lean of about 10 degrees.",
                "Lead the motion outward with your elbows, not your wrists.",
                "Raise dumbbells just to shoulder height in a slight forward arc."
            ),
            commonMistakes = listOf(
                "Swinging heavy dumbbells using lower back momentum.",
                "Shrugging traps upward to lift the weight."
            ),
            coachScript = "Lateral raises are your number one V-taper shoulder builder. Keep a light weight, soften your elbows, and sweep your arms slightly forward like pouring out two pitchers. Control every inch on the way down so the side delts do all the work.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("side delts", "supraspinatus"),
            visualGuide = VisualGuideType.RAISE_LATERAL,
            isUpperRender = true
        ),
        Exercise(
            id = "overhead_press",
            name = "Overhead Press",
            muscleGroup = "Shoulders",
            category = ExerciseCategory.UPPER,
            sets = 3,
            reps = "8–10",
            restSeconds = 90,
            formTips = listOf(
                "Stack wrists directly over elbows in the front rack position.",
                "Brace your abs and squeeze glutes hard to prevent arching.",
                "Press vertically and tuck your head gently through once the bar passes."
            ),
            commonMistakes = listOf(
                "Hyperextending the lower back into a standing incline press.",
                "Flaring elbows too far backward during the start."
            ),
            coachScript = "Overhead press builds capped, dense shoulders. Squeeze your glutes and draw your ribs down before pressing straight up overhead. Once the weight clears your forehead, push your head slightly through and finish strong with stacked joints.",
            difficulty = Difficulty.INTERMEDIATE,
            targetMuscles = listOf("front delts", "side delts", "triceps", "upper chest"),
            visualGuide = VisualGuideType.PRESS_OVERHEAD,
            isUpperRender = true
        ),
        Exercise(
            id = "seated_row",
            name = "Seated Row",
            muscleGroup = "Back",
            category = ExerciseCategory.UPPER,
            sets = 3,
            reps = "10–12",
            restSeconds = 75,
            formTips = listOf(
                "Sit tall with chest proud and shoulders relaxed down.",
                "Initiate each rep by gliding your shoulder blades together.",
                "Pull the handle smoothly toward your lower ribs / upper navel."
            ),
            commonMistakes = listOf(
                "Rocking the torso far backward to yank the stack.",
                "Pulling with arms only while keeping shoulder blades locked."
            ),
            coachScript = "Seated rows thicken your mid-back and improve posture. Keep your chest tall, initiate the pull with your shoulder blades, and bring the handle right to your lower ribs. Squeeze for a beat, then let your arms reach forward for a controlled stretch.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("rhomboids", "mid traps", "lats", "biceps"),
            visualGuide = VisualGuideType.ROW_HORIZONTAL,
            isUpperRender = true
        ),
        Exercise(
            id = "lat_pulldown",
            name = "Lat Pulldown",
            muscleGroup = "Back / Lats",
            category = ExerciseCategory.UPPER,
            sets = 3,
            reps = "10–12",
            restSeconds = 75,
            formTips = listOf(
                "Lock thighs snugly under the pad and grip 1.5x shoulder width.",
                "Lean back slightly around 15 degrees and lift your sternum.",
                "Pull the bar to your upper collarbone by driving elbows downward."
            ),
            commonMistakes = listOf(
                "Pulling behind the neck, risking shoulder impingement.",
                "Leaning nearly flat backward to use body weight."
            ),
            coachScript = "Lat pulldowns dial in wide-back activation. Anchor your thighs, lift your chest slightly, and think about crushing oranges in your armpits as you pull the bar to your upper chest. Release upward smoothly for a full lat stretch.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("lats", "teres major", "biceps", "lower traps"),
            visualGuide = VisualGuideType.PULL_VERTICAL,
            isUpperRender = true
        ),
        Exercise(
            id = "bench_press",
            name = "Bench Press",
            muscleGroup = "Chest",
            category = ExerciseCategory.UPPER,
            sets = 4,
            reps = "6–10",
            restSeconds = 120,
            formTips = listOf(
                "Retract and depress shoulder blades firmly into the bench.",
                "Plant feet flat for gentle leg drive while keeping hips glued down.",
                "Lower the bar under control to your lower sternum."
            ),
            commonMistakes = listOf(
                "Bouncing the bar off the chest with zero pause or control.",
                "Lifting hips off the bench during heavy reps."
            ),
            coachScript = "Bench press builds strong upper-body mass. Pull your shoulder blades back and down into the pad, plant your feet firmly, and lower the bar cleanly to your lower chest. Drive it back up on a slight arc while keeping your shoulders pinned.",
            difficulty = Difficulty.INTERMEDIATE,
            targetMuscles = listOf("pectorals", "front delts", "triceps"),
            visualGuide = VisualGuideType.PUSH_HORIZONTAL,
            isUpperRender = true
        ),
        Exercise(
            id = "plank",
            name = "Plank",
            muscleGroup = "Core",
            category = ExerciseCategory.CORE,
            sets = 3,
            reps = "30–45 sec",
            restSeconds = 45,
            formTips = listOf(
                "Stack elbows directly beneath shoulders with forearms parallel.",
                "Tuck your pelvis slightly under and squeeze glutes hard.",
                "Pull elbows mentally toward your toes to fire the deep abs."
            ),
            commonMistakes = listOf(
                "Letting hips droop down and straining the lower back.",
                "Piking hips high into a resting pyramid shape."
            ),
            coachScript = "Planks tighten your waist to accentuate the V-taper. Tuck your tailbone, squeeze your glutes and quads, and pull your elbows toward your toes without moving them. Keep breathing steadily right through the tension.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("transverse abs", "rectus abdominis", "obliques"),
            visualGuide = VisualGuideType.PLANK_HOLD,
            isUpperRender = false
        ),
        Exercise(
            id = "dead_bug",
            name = "Dead Bug",
            muscleGroup = "Core",
            category = ExerciseCategory.CORE,
            sets = 3,
            reps = "10 / side",
            restSeconds = 45,
            formTips = listOf(
                "Press your lower back gently flat against the mat throughout.",
                "Start with knees bent at 90 degrees over hips and arms vertical.",
                "Exhale slowly as opposite arm and leg reach toward the floor."
            ),
            commonMistakes = listOf(
                "Letting a big gap open beneath your lower back.",
                "Rushing through reps without exhaling on extension."
            ),
            coachScript = "Dead bugs strengthen anti-extension core control. Glue your lower back to the floor, take a slow exhale, and extend opposite arm and leg long while keeping your torso completely still. Switch sides with deliberate rhythm.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("deep core", "hip flexors", "rectus abdominis"),
            visualGuide = VisualGuideType.CORE_ALTERNATING,
            isUpperRender = false
        ),
        Exercise(
            id = "squat",
            name = "Squat",
            muscleGroup = "Legs",
            category = ExerciseCategory.LOWER,
            sets = 4,
            reps = "8–10",
            restSeconds = 120,
            formTips = listOf(
                "Stand with feet slightly wider than hip width, toes angled out 20°.",
                "Take a deep breath into your belly and brace 360 degrees.",
                "Sit down between your hips while knees track in line with toes."
            ),
            commonMistakes = listOf(
                "Allowing knees to cave inward on the way up.",
                "Heels lifting off the floor from shifting weight forward."
            ),
            coachScript = "Squats anchor balanced lower-body strength and metabolic output. Brace your core hard, keep your chest proud, and descend smoothly between your hips with knees tracking over your toes. Drive through the whole foot to stand tall.",
            difficulty = Difficulty.INTERMEDIATE,
            targetMuscles = listOf("quads", "glutes", "adductors", "core"),
            visualGuide = VisualGuideType.SQUAT,
            isUpperRender = false
        ),
        Exercise(
            id = "romanian_deadlift",
            name = "Romanian Deadlift",
            muscleGroup = "Hamstrings / Glutes",
            category = ExerciseCategory.LOWER,
            sets = 3,
            reps = "8–12",
            restSeconds = 90,
            formTips = listOf(
                "Unlock knees softly and keep the bar or dumbbells close to your legs.",
                "Push your hips straight back as if closing a car door behind you.",
                "Stop descending once your hips stop traveling back (mid-shin)."
            ),
            commonMistakes = listOf(
                "Rounding the lower back while chasing extra depth.",
                "Letting the weight drift far out in front of the shins."
            ),
            coachScript = "Romanian deadlifts sculpt your posterior chain. Keep a soft bend in your knees, pack your lats tight, and glide the weight close along your thighs while pushing your hips back. When you feel a deep hamstring stretch, drive your hips forward to finish.",
            difficulty = Difficulty.INTERMEDIATE,
            targetMuscles = listOf("hamstrings", "glutes", "erectors", "lats"),
            visualGuide = VisualGuideType.HINGE,
            isUpperRender = false
        ),
        Exercise(
            id = "calf_raise",
            name = "Calf Raise",
            muscleGroup = "Calves",
            category = ExerciseCategory.LOWER,
            sets = 4,
            reps = "12–20",
            restSeconds = 45,
            formTips = listOf(
                "Stand with the balls of your feet securely on an elevated edge.",
                "Lower slowly into a deep stretch and pause for one full second.",
                "Press straight up through your big toe joint to peak height."
            ),
            commonMistakes = listOf(
                "Bouncing rapidly off the Achilles tendon without pauses.",
                "Rolling ankles outward onto the pinky toes."
            ),
            coachScript = "Slow, strict calf raises deliver real growth. Drop all the way down into a full stretch and hold for one second to kill momentum. Then press high onto the balls of your feet, pause at the peak, and lower smoothly.",
            difficulty = Difficulty.BEGINNER,
            targetMuscles = listOf("gastrocnemius", "soleus"),
            visualGuide = VisualGuideType.CALF_RAISE,
            isUpperRender = false
        )
    )
}
