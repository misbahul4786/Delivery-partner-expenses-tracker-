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

test("Unauthenticated users are denied across all collections including leaves & referrals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("leaves").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("referrals").get());
});

test("UserProfile with language, uniqueRiderId, mobile, photoUri, and OTHER vehicle succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Kumar",
      email: "aarav@example.com",
      mobileNumber: "9876543210",
      city: "Bengaluru",
      vehicleType: "OTHER",
      vehicleName: "Bicycle",
      odometerKm: 240.0,
      activePlatforms: ["Blinkit", "Zomato", "MyLocal"],
      darkMode: true,
      languageCode: "ur",
      uniqueRiderId: "GL-849201",
      referralCode: "GIG-AAR849",
      customDailyHoursGoal: 9.0,
      onboardingCompleted: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "hi",
      onboardingCompleted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("leaves").get());
});

test("EV Charging expense, Payout deductions, Leaves, and Referrals CRUD & security", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const nowMs = Date.now() - 2000;

  // EV Charging Expense
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("expenses").doc("exp_ev").set({
      userId: ALICE_UID,
      category: "CHARGING",
      amount: 45.0,
      tripKm: 90.0,
      paid: true,
      dateMillis: nowMs,
      notes: "Home charger",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Payout with deductions & penalties
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payouts").doc("pay_ded").set({
      userId: ALICE_UID,
      platform: "Swiggy",
      amount: 3150.0,
      grossAmount: 3500.0,
      deductionAmount: 250.0,
      penaltyAmount: 100.0,
      adjustmentAmount: 0.0,
      deductionReason: "COD settlement & late cancellation",
      status: "PENDING",
      expectedDateMillis: nowMs + 86400000,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Leave entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("leaves").doc("leave_1").set({
      userId: ALICE_UID,
      dateMillis: nowMs,
      leaveType: "HOLIDAY",
      reason: "Festival",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Referral entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("referrals").doc("ref_1").set({
      userId: ALICE_UID,
      inviteeName: "Rohan Singh",
      inviteePhone: "9988776655",
      referralCodeUsed: "GIG-AAR849",
      status: "JOINED",
      rewardAmount: 250.0,
      invitedAtMillis: nowMs,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("referrals").doc("ref_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("leaves").doc("leave_1").delete());
});
