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

function sampleProjectPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    title: "Fintech Dashboard",
    category: "UI/UX",
    canvasPreset: "Mobile 390x844",
    showGrid: true,
    snapEnabled: true,
    frames: [
      {
        id: "frame_1",
        name: "Home",
        x: 0,
        y: 0,
        width: 390,
        height: 844,
        backgroundColor: 0xffffffff,
        backgroundGradientEnd: 0xffeef2ff,
        cornerRadius: 24,
        layoutMode: "FREE",
        itemSpacing: 12,
        padding: 16,
      },
    ],
    nodes: [
      {
        id: "node_1",
        frameId: "frame_1",
        type: "TEXT",
        name: "Heading",
        x: 24,
        y: 64,
        width: 240,
        height: 48,
        rotation: 0,
        opacity: 1,
        zIndex: 1,
        visible: true,
        locked: false,
        fillColor: 0xff0f172a,
        text: "Welcome Back",
      },
    ],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleStylePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "Cyber Cyan",
    primaryHex: "#2DD4BF",
    secondaryHex: "#818CF8",
    gradientEnabled: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user: denied across users, projects, and styles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_1")
      .set(sampleProjectPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("styles").get()
  );
});

test("User profile: owner create, partial update, get allowed; listing and cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Designer",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Lead UI",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Projects: owner CRUD, list, rename, and full canvas update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const projectsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("projects");

  await assertSucceeds(
    projectsRef.doc("proj_1").set(sampleProjectPayload(ALICE_UID))
  );
  await assertSucceeds(projectsRef.get());

  // Rename only
  await assertSucceeds(
    projectsRef.doc("proj_1").update({
      title: "Fintech Mobile v2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Full editor save (preserves createdAt and userId)
  await assertSucceeds(
    projectsRef.doc("proj_1").update({
      title: "Fintech Mobile v2",
      category: "Icon Pack",
      canvasPreset: "Icon 512x512",
      showGrid: false,
      snapEnabled: true,
      frames: [],
      nodes: [],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(projectsRef.doc("proj_1").delete());
});

test("Projects: rejects cross-user access, @DocumentId 'id' field, ghost keys, future timestamps, and invalid category", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceProjects = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("projects");

  await assertSucceeds(
    aliceProjects.doc("proj_1").set(sampleProjectPayload(ALICE_UID))
  );

  // Cross-user denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );

  // Reject @DocumentId 'id' field inside body
  await assertFails(
    aliceProjects
      .doc("proj_bad_id")
      .set(sampleProjectPayload(ALICE_UID, { id: "proj_bad_id" }))
  );

  // Reject ghost field
  await assertFails(
    aliceProjects
      .doc("proj_ghost")
      .set(sampleProjectPayload(ALICE_UID, { isAdmin: true }))
  );

  // Reject invalid category enum
  await assertFails(
    aliceProjects
      .doc("proj_cat")
      .set(sampleProjectPayload(ALICE_UID, { category: "InvalidCat" }))
  );

  // Reject future timestamp
  await assertFails(
    aliceProjects.doc("proj_future").set(
      sampleProjectPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceProjects.doc("proj_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("StyleTokens: owner CRUD and isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const stylesRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("styles");

  await assertSucceeds(
    stylesRef.doc("style_1").set(sampleStylePayload(ALICE_UID))
  );
  await assertSucceeds(stylesRef.get());
  await assertSucceeds(
    stylesRef.doc("style_1").update({
      name: "Oceanic Gradient",
      primaryHex: "#06B6D4",
      gradientEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("styles").get()
  );
  await assertSucceeds(stylesRef.doc("style_1").delete());
});
