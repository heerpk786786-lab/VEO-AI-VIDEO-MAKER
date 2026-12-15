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
const ADMIN_EMAIL = "heerpk786786@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write users, videos, or paymentOrders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("paymentOrders").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      plan: "FREE",
      dailyQuotaDate: "2026-12-15",
      dailyVideosUsed: 0,
      totalVideosGenerated: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, quota update, and plan self-upgrade block", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Khan",
      email: "alice@example.com",
      plan: "FREE",
      dailyQuotaDate: "2026-12-15",
      dailyVideosUsed: 0,
      totalVideosGenerated: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyVideosUsed: 1,
      totalVideosGenerated: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // User cannot self-upgrade plan to KING
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      plan: "KING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User videos subcollection isolation and Kotlin payload parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("videos").doc("vid_1").set({
      userId: ALICE_UID,
      title: "Royal Dulha Entry",
      originalPrompt: "Is ko Dulha bana do",
      englishPrompt: "Transform the subject into a royal groom",
      durationSeconds: 30,
      quality: "HD",
      targetSizeMb: 17,
      actualSizeMb: 16.4,
      localFilePath: "/data/user/0/app/files/videos/vid_1.mp4",
      watermarked: true,
      seed: 123456,
      characterDescription: "Young South Asian man in gold sherwani",
      locationDescription: "Royal palace courtyard at sunset",
      clipCount: 4,
      templateName: "Dulha Royal Entry",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("videos").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("videos").get());
});

test("Payment orders: user creates PENDING Easypaisa order, admin approves, user cannot self-approve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("paymentOrders").doc("ord_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice Khan",
      requestedPlan: "KING",
      amountPkr: 999,
      paymentMethod: "EASYPAISA",
      receiverNumber: "03436523646",
      senderNumber: "03001234567",
      transactionId: "TID99887766",
      screenshotBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAAB",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User must filter by userId
  await assertSucceeds(aliceDb.collection("paymentOrders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("paymentOrders").get());

  // User cannot self-approve
  await assertFails(
    aliceDb.collection("paymentOrders").doc("ord_1").update({
      status: "APPROVED",
      adminNote: "Self approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can list all and approve
  await assertSucceeds(adminDb.collection("paymentOrders").get());
  await assertSucceeds(
    adminDb.collection("paymentOrders").doc("ord_1").update({
      status: "APPROVED",
      adminNote: "Verified Easypaisa TID",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
