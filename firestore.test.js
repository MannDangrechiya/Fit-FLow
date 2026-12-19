const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any FormFit data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      activePlanId: "v_taper_recomp",
      heightCm: 173,
      useKg: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("personalRecords").get()
  );
});

test("Owner can create, read, and partially update user profile; cross-user and extra keys denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      activePlanId: "v_taper_recomp",
      heightCm: 173,
      shoulderWidthCm: 112,
      hipWidthCm: 92,
      useKg: true,
      sensitiveJoints: ["SHOULDERS"],
      bookmarkedIds: ["pull_ups"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activePlanId: "push_pull_legs",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activePlanId: "full_body_foundation",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      activePlanId: "hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Blanket users list denied
  await assertFails(aliceDb.collection("users").get());
});

test("Workouts, Personal Records, Custom Routines, and Weights enforce ownership and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Workout log create + list
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("w_1")
      .set({
        userId: ALICE_UID,
        routineName: "Upper Body A",
        durationSeconds: 1850,
        setsCompleted: 16,
        createdAt: past,
      })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );

  // Personal record create + update + mismatch ID rejection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("personalRecords")
      .doc("pull_ups")
      .set({
        userId: ALICE_UID,
        exerciseId: "pull_ups",
        bestWeightKg: 10,
        bestReps: 12,
        updatedAt: past,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("personalRecords")
      .doc("pull_ups")
      .update({
        bestWeightKg: 12.5,
        bestReps: 10,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("personalRecords")
      .doc("bench_press")
      .set({
        userId: ALICE_UID,
        exerciseId: "wrong_id",
        bestWeightKg: 80,
        bestReps: 8,
        updatedAt: past,
      })
  );

  // Custom routine create + empty exerciseIds rejection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customRoutines")
      .doc("r_1")
      .set({
        userId: ALICE_UID,
        name: "Arms & Delts",
        exerciseIds: ["bicep_curls", "lateral_raises"],
        createdAt: past,
        updatedAt: past,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customRoutines")
      .doc("r_2")
      .set({
        userId: ALICE_UID,
        name: "Empty",
        exerciseIds: [],
        createdAt: past,
        updatedAt: past,
      })
  );

  // Weight entry create + out-of-range rejection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("weights")
      .doc("wt_1")
      .set({
        userId: ALICE_UID,
        weightKg: 69.2,
        label: "Dec 19",
        createdAt: past,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("weights")
      .doc("wt_bad")
      .set({
        userId: ALICE_UID,
        weightKg: 999,
        label: "Invalid",
        createdAt: past,
      })
  );
});
