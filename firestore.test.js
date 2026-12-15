const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const USER_PHONE = "03001234567";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("User profile by mobile number: create FREE succeeds, self-upgrade without backupCode fails", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("users").doc(USER_PHONE).set({
      userId: USER_PHONE,
      phoneNumber: "0300-1234567",
      displayName: "0300-1234567",
      email: "",
      plan: "FREE",
      backupCode: "",
      dailyQuotaDate: "2026-12-15",
      dailyVideosUsed: 0,
      totalVideosGenerated: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot list all users
  await assertFails(db.collection("users").get());

  // Cannot directly upgrade to PRO without a matching backupCode document
  await assertFails(
    db.collection("users").doc(USER_PHONE).update({
      plan: "PRO",
      backupCode: "884739",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Backup codes: cannot list all codes, valid 6-digit approval batch succeeds", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("users").doc(USER_PHONE).set({
      userId: USER_PHONE,
      phoneNumber: "0300-1234567",
      displayName: "0300-1234567",
      email: "",
      plan: "FREE",
      backupCode: "",
      dailyQuotaDate: "2026-12-15",
      dailyVideosUsed: 0,
      totalVideosGenerated: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("paymentOrders").doc("ord_1").set({
      userId: USER_PHONE,
      userEmail: "",
      userName: "0300-1234567",
      requestedPlan: "PRO",
      amountPkr: 499,
      paymentMethod: "EASYPAISA",
      receiverNumber: "03436523646",
      senderNumber: "03001234567",
      transactionId: "TXN998877",
      screenshotBase64: "iVBORw0KGgoAAAANSUhEUg==",
      status: "PENDING",
      adminNote: "",
      backupCode: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  const batch = db.batch();
  batch.set(db.collection("backupCodes").doc("884739"), {
    code: "884739",
    userId: USER_PHONE,
    plan: "PRO",
    orderId: "ord_1",
    createdAt: new Date(Date.now() - 500),
    updatedAt: new Date(Date.now() - 500),
  });
  batch.update(db.collection("users").doc(USER_PHONE), {
    plan: "PRO",
    backupCode: "884739",
    updatedAt: new Date(Date.now() - 500),
  });
  batch.update(db.collection("paymentOrders").doc("ord_1"), {
    status: "APPROVED",
    adminNote: "Approved • Backup Code: 884739",
    backupCode: "884739",
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch.commit());

  // Cannot list backupCodes
  await assertFails(db.collection("backupCodes").get());

  // Single lookup by exact 6-digit code succeeds
  await assertSucceeds(db.collection("backupCodes").doc("884739").get());
});
