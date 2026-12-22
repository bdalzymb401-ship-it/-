const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sampleProject(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    nameEn: "RoastLab Coffee",
    nameAr: "روست لاب قهوة",
    packageName: "com.studio.roastlab",
    description: "Specialty coffee ordering app",
    templateKey: "CAFE",
    minSdk: 24,
    targetSdk: 36,
    versionName: "1.0.0",
    versionCode: 1,
    paletteKey: "EMERALD",
    darkPreview: true,
    rtlPreview: true,
    screens: [
      {
        id: "scr_home",
        titleEn: "Home",
        titleAr: "الرئيسية",
        route: "home",
        components: [
          {
            id: "cmp_1",
            type: "TOP_BAR",
            labelEn: "RoastLab",
            labelAr: "روست لاب",
            subTextEn: "",
            subTextAr: "",
            style: "PRIMARY",
            iconKey: "COFFEE",
            checked: false,
            progress: 0.5,
          },
        ],
      },
    ],
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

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

test("Unauthenticated users cannot read or write any DroidCraft collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/projects/proj_1`).set(sampleProject(ALICE_UID))
  );
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Anon",
      preferredLanguage: "en",
      themeMode: "dark",
      createdAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );
});

test("Owner can create, read, list, partially update, and delete own projects", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.doc(`users/${ALICE_UID}/projects/proj_1`);

  await assertSucceeds(docRef.set(sampleProject(ALICE_UID)));
  await assertSucceeds(docRef.get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/projects`).get());

  // Partial update keeping createdAt immutable
  await assertSucceeds(
    docRef.update({
      nameEn: "RoastLab Pro",
      darkPreview: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    docRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    docRef.update({
      nameEn: "Time Traveler",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject invalid @DocumentId `id` field inside create payload
  await assertFails(
    aliceDb
      .doc(`users/${ALICE_UID}/projects/proj_bad`)
      .set(sampleProject(ALICE_UID, { id: "proj_bad" }))
  );

  await assertSucceeds(docRef.delete());
});

test("Cross-user isolation blocks Bob from accessing Alice's projects or profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/projects/proj_secret`).set(sampleProject(ALICE_UID))
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/projects/proj_secret`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/projects/proj_secret`).update({
      nameEn: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/projects/proj_spoof`).set(sampleProject(ALICE_UID))
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}/projects/proj_secret`).delete());
});

test("Owner can manage profile preferences and AI generation history with bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "ar",
      themeMode: "dark",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Invalid language enum rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      preferredLanguage: "fr",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid AI generation record
  const genRef = aliceDb.doc(`users/${ALICE_UID}/ai_generations/gen_1`);
  await assertSucceeds(
    genRef.set({
      userId: ALICE_UID,
      prompt: "تطبيق متجر ساعات فاخرة",
      language: "ar",
      resultTitle: "Kronos Watch Store",
      resultSummary: "Two-screen luxury store blueprint",
      screenCount: 2,
      createdAt: past,
    })
  );

  // AI history records are immutable (update denied)
  await assertFails(genRef.update({ resultTitle: "Tampered" }));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/ai_generations`).get());
  await assertSucceeds(genRef.delete());
});
