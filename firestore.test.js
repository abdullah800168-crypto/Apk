const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_abteam_123";
const BOB_UID = "bob_abteam_456";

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

function validProject(uid, ts) {
  return {
    userId: uid,
    name: "Portfolio Studio",
    description: "Responsive landing page with dark IDE theme",
    templateType: "HTML_WEB",
    frameworkLabel: "HTML5 + CSS3 + JS",
    languageTag: "WEB",
    fileCount: 3,
    pinned: true,
    status: "ACTIVE",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validFile(uid, projectId, ts) {
  return {
    userId: uid,
    projectId,
    name: "index.html",
    path: "src/index.html",
    language: "HTML",
    content: "<!DOCTYPE html><html><body><h1>AB TEAM TOOL</h1></body></html>",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSnippet(uid, ts) {
  return {
    userId: uid,
    prefix: "hero",
    title: "Dark Hero Section",
    language: "HTML",
    body: "<section class=\"hero\"><h1>Title</h1></section>",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write projects, files, or snippets", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/projects/proj_1`).set(validProject(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/projects/proj_1/files/file_1`).set(validFile(ALICE_UID, "proj_1", ts))
  );
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/snippets/snip_1`).set(validSnippet(ALICE_UID, ts))
  );
});

test("Owner can atomically create project + starter file, list, update, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const batch = aliceDb.batch();
  batch.set(
    aliceDb.doc(`users/${ALICE_UID}/projects/proj_1`),
    validProject(ALICE_UID, created)
  );
  batch.set(
    aliceDb.doc(`users/${ALICE_UID}/projects/proj_1/files/file_1`),
    validFile(ALICE_UID, "proj_1", created)
  );
  await assertSucceeds(batch.commit());

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/projects`).get());
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/projects/proj_1/files`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/projects/proj_1`).update({
      name: "Portfolio Studio v2",
      pinned: false,
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/projects/proj_1/files/file_1`).update({
      content: "<!DOCTYPE html><html><body>Updated</body></html>",
      updatedAt: updated,
    })
  );

  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/projects/proj_1/files/file_1`).delete());
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/projects/proj_1`).delete());
});

test("Owner can CRUD custom snippets; rejects invalid payloads and @DocumentId key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/snippets/snip_1`).set(validSnippet(ALICE_UID, ts))
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/snippets`).get());
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/snippets/snip_1`).update({
      title: "Updated Hero",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra `id` field
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/snippets/snip_bad`).set({
      id: "snip_bad",
      ...validSnippet(ALICE_UID, ts),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/snippets/snip_future`).set(
      validSnippet(ALICE_UID, new Date(Date.now() + 60000))
    )
  );
});

test("Cross-user access and shadow/immutable updates are denied", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`users/${BOB_UID}/projects/bob_proj`).set(validProject(BOB_UID, ts));
    await ctx.firestore().doc(`users/${BOB_UID}/projects/bob_proj/files/bob_file`).set(validFile(BOB_UID, "bob_proj", ts));
    await ctx.firestore().doc(`users/${BOB_UID}/snippets/bob_snip`).set(validSnippet(BOB_UID, ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection(`users/${BOB_UID}/projects`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/projects/bob_proj`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/projects/bob_proj/files/bob_file`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/snippets/bob_snip`).get());

  // Reject orphaned file with nonexistent parent project
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/projects/missing_proj/files/f1`).set(
      validFile(ALICE_UID, "missing_proj", ts)
    )
  );

  // Reject userId spoofing and ghost field
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/projects/spoof`).set({
      ...validProject(BOB_UID, ts),
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/projects/ghost`).set({
      ...validProject(ALICE_UID, ts),
      isAdmin: true,
    })
  );
});
