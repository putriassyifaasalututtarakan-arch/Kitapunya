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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    name: "Andi Pratama",
    handle: "@andikreator",
    bio: "Kreator KlipKita",
    link: "klipkita.app/@andikreator",
    email: "andi@klipkita.app",
    phone: "+62 812-3456-7890",
    userPointsBalance: 2500000,
    followers: 48200,
    totalLikes: 1200000,
    liveHours: 47.5,
    giftIdr: 5569600,
    productCommissionIdr: 1840000,
    soldProductsCount: 342,
    darkTheme: true,
    autoPlay: true,
    allowComments: true,
    notifOrders: true,
    privateAccount: false,
    language: "Bahasa Indonesia",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCartPayload(ts) {
  return {
    productId: "p1",
    name: "Grinder Kopi Elektrik",
    priceIdr: 189000,
    originalPriceIdr: 329000,
    discountPercent: 43,
    emoji: "☕",
    sellerHandle: "@rakakopi",
    quantity: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validVideoPayload(uid, ts) {
  return {
    userId: uid,
    author: "Andi Pratama",
    handle: "@andikreator",
    caption: "Promo tumbler aurora! #klipkita",
    category: "Produk Video",
    audio: "Suara asli - @andikreator",
    visualEmoji: "🛍️",
    visualTag: "PENAWARAN PRODUK BARU",
    likes: 1,
    liked: false,
    bookmarked: false,
    liveFlag: false,
    productName: "Tumbler Aurora LED",
    productPriceIdr: 125000,
    productDiscountPercent: 25,
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any KlipKita documents", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("videos").get());
});

test("Owner can create, read, and partially update profile; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Valid partial update preserving createdAt & userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Bio baru KlipKita!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future time",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cart CRUD & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("p1").set(validCartPayload(created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("p1").update({
      quantity: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject quantity = 0
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("p1").update({
      quantity: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched productId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("p2").set(validCartPayload(created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("p1").delete());
});

test("Orders are immutable after creation and scoped to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      totalIdr: 189000,
      itemCount: 1,
      paymentMethod: "Google Play",
      status: "completed",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({ totalIdr: 0 })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").delete()
  );
});

test("User videos reject @DocumentId field 'id', allow partial updates, enforce ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("videos").doc("vid_1").set(validVideoPayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("videos").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("videos").get());

  // Reject extra 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("videos").doc("vid_2").set({
      ...validVideoPayload(ALICE_UID, created),
      id: "vid_2",
    })
  );

  // Partial update on likes/liked/bookmarked
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("videos").doc("vid_1").update({
      likes: 2,
      liked: true,
      bookmarked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Notifications and comments enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
      userId: ALICE_UID,
      title: "Pesanan Baru!",
      subtitle: "1 produk via Google Play",
      emoji: "🛍️",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("comments").doc("c_1").set({
      userId: ALICE_UID,
      videoId: "v1",
      authorHandle: "@andikreator",
      text: "Mantap banget!",
      createdAt: ts,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("comments").get());
});
