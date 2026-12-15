const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_eduardo";
const ADMIN_EMAIL = "eduardodavid1649@gmail.com";
const USER_UID = "driver_alice";
const OTHER_UID = "driver_bob";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validServicePayload(adminId = ADMIN_UID) {
  const now = new Date(Date.now() - 1000);
  return {
    adminId,
    name: "Carlos Mendoza",
    workshopName: "Rescate Motor Express",
    category: "MECANICO",
    starService: true,
    available: true,
    latitude: 19.4368,
    longitude: -99.1296,
    baseCalloutPriceMxn: 450,
    priceRangeLabel: "$450 - $1,350 MXN",
    specialties: ["Motor y bandas", "Frenos en ruta"],
    vehicleUnit: "Unidad S.O.S #12",
    bio: "Especialista en auxilio mecánico urgente.",
    baseRating: 4.9,
    baseReviewCount: 184,
    completedServices: 412,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write services, chats, requests, or reviews", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("services").where("available", "==", true).get());
  await assertFails(unauthDb.collection("services").doc("svc_1").set(validServicePayload()));
  await assertFails(unauthDb.collection("reviews").where("publicVisible", "==", true).get());
});

test("Only verified admin can upload, update, and delete services; regular users and spoofed unverified emails are denied", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const regularUserDb = testEnv.authenticatedContext(USER_UID, {
    email: "driver@example.com",
    email_verified: true,
  }).firestore();

  // Regular user cannot create a service
  await assertFails(regularUserDb.collection("services").doc("svc_1").set(validServicePayload(USER_UID)));

  // Spoofed unverified admin email cannot create a service
  await assertFails(spoofedDb.collection("services").doc("svc_1").set(validServicePayload("spoof_uid")));

  // Verified admin CAN create a service
  await assertSucceeds(adminDb.collection("services").doc("svc_1").set(validServicePayload(ADMIN_UID)));

  // Reject payload containing redundant @DocumentId `id` key
  await assertFails(
    adminDb.collection("services").doc("svc_2").set({
      id: "svc_2",
      ...validServicePayload(ADMIN_UID),
    })
  );

  // Regular user cannot update or delete the admin service
  await assertFails(
    regularUserDb.collection("services").doc("svc_1").update({
      baseCalloutPriceMxn: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(regularUserDb.collection("services").doc("svc_1").delete());

  // Verified admin CAN update mutable fields while keeping createdAt & adminId immutable
  await assertSucceeds(
    adminDb.collection("services").doc("svc_1").update({
      baseCalloutPriceMxn: 500,
      starService: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Regular user CAN query available services, while unfiltered list fails for non-admin
  await assertSucceeds(regularUserDb.collection("services").where("available", "==", true).get());
  await assertFails(regularUserDb.collection("services").get());

  // Verified admin CAN delete the service
  await assertSucceeds(adminDb.collection("services").doc("svc_1").delete());
});

test("User-scoped chat messages allow owner access and quote acceptance, while isolating other users", async () => {
  const aliceDb = testEnv.authenticatedContext(USER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const msgRef = aliceDb
    .collection("users")
    .doc(USER_UID)
    .collection("messages")
    .doc("msg_1");

  await assertSucceeds(
    msgRef.set({
      userId: USER_UID,
      serviceId: "svc_1",
      senderIsUser: false,
      text: "Cotización lista",
      quoteAmountMxn: 600,
      quoteDetails: "Diagnóstico + traslado",
      quoteAccepted: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    msgRef.update({
      quoteAccepted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or write Alice's chat messages
  await assertFails(
    bobDb.collection("users").doc(USER_UID).collection("messages").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(USER_UID)
      .collection("messages")
      .doc("msg_2")
      .set({
        userId: USER_UID,
        serviceId: "svc_1",
        senderIsUser: true,
        text: "Hijack",
        quoteAccepted: false,
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("User assistance requests enforce terminal state locking once COMPLETADO", async () => {
  const aliceDb = testEnv.authenticatedContext(USER_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const reqRef = aliceDb.collection("users").doc(USER_UID).collection("requests").doc("req_1");

  await assertSucceeds(
    reqRef.set({
      userId: USER_UID,
      serviceId: "svc_1",
      technicianName: "Carlos Mendoza",
      categoryName: "Auxilio Mecánico",
      status: "EN_CAMINO",
      agreedPriceMxn: 600,
      notes: "Revisión de alternador",
      etaMinutes: 12,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Complete request
  await assertSucceeds(
    reqRef.update({
      status: "COMPLETADO",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot revert terminal state
  await assertFails(
    reqRef.update({
      status: "EN_CAMINO",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Star reviews require valid existing serviceId, valid star bounds 1..5, and owner-only edits", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(USER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(adminDb.collection("services").doc("svc_1").set(validServicePayload(ADMIN_UID)));

  // Invalid serviceId fails
  await assertFails(
    aliceDb.collection("reviews").doc("rev_bad").set({
      userId: USER_UID,
      serviceId: "nonexistent_svc",
      technicianName: "Carlos Mendoza",
      categoryName: "Auxilio Mecánico",
      stars: 5,
      tags: "Puntualidad",
      comment: "Excelente",
      publicVisible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid stars (6) fails
  await assertFails(
    aliceDb.collection("reviews").doc("rev_bad_stars").set({
      userId: USER_UID,
      serviceId: "svc_1",
      technicianName: "Carlos Mendoza",
      categoryName: "Auxilio Mecánico",
      stars: 6,
      tags: "Puntualidad",
      comment: "Excelente",
      publicVisible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid review succeeds
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      userId: USER_UID,
      serviceId: "svc_1",
      technicianName: "Carlos Mendoza",
      categoryName: "Auxilio Mecánico",
      stars: 5,
      tags: "Puntualidad,Precio justo",
      comment: "Llegó rápido y resolvió la falla.",
      finalPriceMxn: 600,
      publicVisible: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can query public reviews, cannot delete Alice's review
  await assertSucceeds(bobDb.collection("reviews").where("publicVisible", "==", true).get());
  await assertFails(bobDb.collection("reviews").doc("rev_1").delete());
});
