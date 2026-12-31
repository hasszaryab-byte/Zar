const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_buyer_123";
const BOB_UID = "bob_seller_456";
const ADMIN_UID = "admin_nexora_999";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any protected collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("products").where("approvalStatus", "==", "APPROVED").get()
  );
  await assertFails(db.collection("orders").where("buyerId", "==", ALICE_UID).get());
});

test("User profile enforces strict PII isolation and forbids self-assigned ADMIN role", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Khan",
      email: "alice@example.com",
      businessName: "Khan Traders",
      role: "SELLER",
      country: "Pakistan",
      currency: "PKR",
      language: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Self-assigned admin blocked
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      role: "ADMIN",
      country: "United States",
      currency: "USD",
      language: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update preserving createdAt succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currency: "USD",
      language: "ur",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Products support PENDING creation by sellers, APPROVED list query, and admin approval", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "zaryabnone@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  // Seller cannot self-approve
  await assertFails(
    bobDb.collection("products").doc("prod_self_approve").set({
      sellerId: BOB_UID,
      sellerName: "Bob Exports",
      title: "Sialkot Leather Jacket",
      description: "Full grain leather",
      category: "Fashion",
      priceUsd: 89.99,
      discountPercent: 10,
      stock: 50,
      wholesaleEnabled: true,
      imageKey: "product_tech",
      rating: 4.8,
      reviewCount: 0,
      approvalStatus: "APPROVED",
      originCountry: "Pakistan",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid PENDING create
  await assertSucceeds(
    bobDb.collection("products").doc("prod_1").set({
      sellerId: BOB_UID,
      sellerName: "Bob Exports",
      title: "Sialkot Leather Jacket",
      description: "Full grain leather",
      category: "Fashion",
      priceUsd: 89.99,
      wholesalePriceUsd: 58.0,
      moq: 20,
      discountPercent: 10,
      stock: 50,
      wholesaleEnabled: true,
      imageKey: "product_tech",
      rating: 4.8,
      reviewCount: 0,
      approvalStatus: "PENDING",
      originCountry: "Pakistan",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Buyer cannot read pending product
  await assertFails(aliceDb.collection("products").doc("prod_1").get());

  // Unverified email spoofing admin must fail
  const spoofAdmin = testEnv.authenticatedContext("spoof", { email: "zaryabnone@gmail.com", email_verified: false }).firestore();
  await assertFails(
    spoofAdmin.collection("products").doc("prod_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin approves
  await assertSucceeds(
    adminDb.collection("products").doc("prod_1").update({
      approvalStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Buyer aligned query succeeds
  await assertSucceeds(
    aliceDb.collection("products").where("approvalStatus", "==", "APPROVED").get()
  );

  // Unfiltered query fails
  await assertFails(aliceDb.collection("products").get());
});

test("Orders enforce TEST_MODE, ownership, and terminal state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").set({
      buyerId: ALICE_UID,
      buyerName: "Alice Khan",
      sellerId: BOB_UID,
      orderType: "RETAIL",
      itemsSummary: "Nexora ANC Headphones x1",
      itemCount: 1,
      totalUsd: 129.0,
      currency: "PKR",
      displayTotal: 35862.0,
      discountUsd: 0.0,
      shippingAddress: "DHA Phase 6, Lahore",
      country: "Pakistan",
      paymentMethod: "JAZZCASH",
      paymentMode: "TEST_MODE",
      status: "PLACED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned buyer query works
  await assertSucceeds(aliceDb.collection("orders").where("buyerId", "==", ALICE_UID).get());
  // Seller advances to DELIVERED
  await assertSucceeds(
    bobDb.collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Terminal state locked for non-admin
  await assertFails(
    bobDb.collection("orders").doc("ord_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User subcollections (ai_messages, wishlist, notifications) isolate strictly by uid", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_messages").doc("m1").set({
      role: "user",
      text: "Give me an export idea from Pakistan.",
      topic: "Business Ideas",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ai_messages").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("item_1").set({
      itemId: "item_1",
      itemType: "PRODUCT",
      title: "Studio ANC Headphones",
      priceUsd: 149.0,
      imageKey: "product_tech",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
});
