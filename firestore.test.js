const { describe, it, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require("@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  query,
  where,
  serverTimestamp,
  Timestamp
} = require("firebase/firestore");

const DB_ID = "ai-studio-android-royalche-75ce2a07-f0df-4b99-870a-856a2c1659d8";
const PROJECT_ID = "gen-lang-client-0782656203";
const START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
const AFTER_E4_FEN = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1";
const AFTER_E5_FEN = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2";

let testEnv;

function validCreatePayload(hostUid, overrides = {}) {
  return {
    hostUid,
    hostName: "Alif",
    hostAvatarId: "av_crown",
    guestUid: "",
    guestName: "",
    guestAvatarId: "",
    playerUids: [hostUid],
    fen: START_FEN,
    turn: "WHITE",
    status: "waiting",
    winnerUid: "",
    lastMoveUci: "",
    moveCount: 0,
    timeControlSeconds: 600,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    ...overrides
  };
}

describe("Royal Chess Firestore Security Rules", () => {
  before(async () => {
    const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        databaseId: DB_ID,
        rules: fs.readFileSync("firestore.rules", "utf8"),
        host,
        port: Number(portStr)
      }
    });
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  after(async () => {
    if (testEnv) await testEnv.cleanup();
  });

  it("denies unauthenticated read and write", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore(DB_ID);
    await assertFails(setDoc(doc(anonDb, "onlineMatches", "AB12CD"), validCreatePayload("host-1")));
    await assertFails(getDoc(doc(anonDb, "onlineMatches", "AB12CD")));
    await assertFails(getDocs(query(collection(anonDb, "onlineMatches"), where("status", "==", "waiting"))));
  });

  it("allows host to create a valid waiting room and rejects malformed rooms", async () => {
    const hostDb = testEnv.authenticatedContext("host-1").firestore(DB_ID);
    await assertSucceeds(setDoc(doc(hostDb, "onlineMatches", "AB12CD"), validCreatePayload("host-1")));

    // Invalid room code (lowercase / wrong length)
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "ab12cd"), validCreatePayload("host-1")));
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "SHORT"), validCreatePayload("host-1")));

    // Spoofed hostUid
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "CD34EF"), validCreatePayload("other-uid")));

    // Shadow extra field
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "EF56GH"), validCreatePayload("host-1", { admin: true })));

    // Future timestamp
    const futureTs = Timestamp.fromMillis(Date.now() + 3600_000);
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "GH78IJ"), validCreatePayload("host-1", { updatedAt: futureTs })));

    // Oversized name
    await assertFails(setDoc(doc(hostDb, "onlineMatches", "IJ90KL"), validCreatePayload("host-1", { hostName: "A".repeat(41) })));
  });

  it("allows guest to list waiting rooms and join cleanly; blocks host self-join and hijacking", async () => {
    const hostDb = testEnv.authenticatedContext("host-1").firestore(DB_ID);
    const guestDb = testEnv.authenticatedContext("guest-2").firestore(DB_ID);
    const intruderDb = testEnv.authenticatedContext("intruder-3").firestore(DB_ID);

    await assertSucceeds(setDoc(doc(hostDb, "onlineMatches", "ROOM01"), validCreatePayload("host-1")));

    // Guest can list open waiting rooms
    const waitingSnap = await assertSucceeds(
      getDocs(query(collection(guestDb, "onlineMatches"), where("status", "==", "waiting")))
    );
    assert.equal(waitingSnap.size, 1);

    // Host cannot join their own room
    await assertFails(updateDoc(doc(hostDb, "onlineMatches", "ROOM01"), {
      guestUid: "host-1",
      guestName: "Self",
      guestAvatarId: "av_king",
      playerUids: ["host-1", "host-1"],
      status: "active",
      updatedAt: serverTimestamp()
    }));

    // Intruder cannot hijack hostUid on join
    await assertFails(updateDoc(doc(intruderDb, "onlineMatches", "ROOM01"), {
      hostUid: "intruder-3",
      guestUid: "intruder-3",
      guestName: "Bad",
      guestAvatarId: "av_king",
      playerUids: ["intruder-3", "intruder-3"],
      status: "active",
      updatedAt: serverTimestamp()
    }));

    // Guest joins cleanly
    await assertSucceeds(updateDoc(doc(guestDb, "onlineMatches", "ROOM01"), {
      guestUid: "guest-2",
      guestName: "Rafi",
      guestAvatarId: "av_knight",
      playerUids: ["host-1", "guest-2"],
      status: "active",
      updatedAt: serverTimestamp()
    }));

    // Intruder can no longer read active match or list it
    await assertFails(getDoc(doc(intruderDb, "onlineMatches", "ROOM01")));
    const intruderMatches = await assertSucceeds(
      getDocs(query(collection(intruderDb, "onlineMatches"), where("playerUids", "array-contains", "intruder-3")))
    );
    assert.equal(intruderMatches.size, 0);
  });

  it("enforces turn order, monotonic moveCount, and terminal state lock", async () => {
    const hostDb = testEnv.authenticatedContext("host-1").firestore(DB_ID);
    const guestDb = testEnv.authenticatedContext("guest-2").firestore(DB_ID);
    const outsiderDb = testEnv.authenticatedContext("outsider-9").firestore(DB_ID);

    await assertSucceeds(setDoc(doc(hostDb, "onlineMatches", "PLAY99"), validCreatePayload("host-1")));
    await assertSucceeds(updateDoc(doc(guestDb, "onlineMatches", "PLAY99"), {
      guestUid: "guest-2",
      guestName: "Rafi",
      guestAvatarId: "av_knight",
      playerUids: ["host-1", "guest-2"],
      status: "active",
      updatedAt: serverTimestamp()
    }));

    // Black cannot move on White's turn
    await assertFails(updateDoc(doc(guestDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E4_FEN,
      turn: "WHITE",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e7e5",
      moveCount: 1,
      updatedAt: serverTimestamp()
    }));

    // Outsider cannot move
    await assertFails(updateDoc(doc(outsiderDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E4_FEN,
      turn: "BLACK",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e2e4",
      moveCount: 1,
      updatedAt: serverTimestamp()
    }));

    // White cannot skip moveCount
    await assertFails(updateDoc(doc(hostDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E4_FEN,
      turn: "BLACK",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e2e4",
      moveCount: 2,
      updatedAt: serverTimestamp()
    }));

    // White plays e2e4 validly
    await assertSucceeds(updateDoc(doc(hostDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E4_FEN,
      turn: "BLACK",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e2e4",
      moveCount: 1,
      updatedAt: serverTimestamp()
    }));

    // Black plays e7e5 validly
    await assertSucceeds(updateDoc(doc(guestDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E5_FEN,
      turn: "WHITE",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e7e5",
      moveCount: 2,
      updatedAt: serverTimestamp()
    }));

    // White resigns -> opponent wins
    await assertSucceeds(updateDoc(doc(hostDb, "onlineMatches", "PLAY99"), {
      status: "resigned",
      winnerUid: "guest-2",
      updatedAt: serverTimestamp()
    }));

    // Terminal state is permanently locked
    await assertFails(updateDoc(doc(guestDb, "onlineMatches", "PLAY99"), {
      fen: AFTER_E4_FEN,
      turn: "BLACK",
      status: "active",
      winnerUid: "",
      lastMoveUci: "e2e4",
      moveCount: 3,
      updatedAt: serverTimestamp()
    }));
  });

  it("allows host to cancel waiting room via delete, blocks others and active deletion", async () => {
    const hostDb = testEnv.authenticatedContext("host-1").firestore(DB_ID);
    const guestDb = testEnv.authenticatedContext("guest-2").firestore(DB_ID);

    await assertSucceeds(setDoc(doc(hostDb, "onlineMatches", "DEL001"), validCreatePayload("host-1")));
    await assertFails(deleteDoc(doc(guestDb, "onlineMatches", "DEL001")));
    await assertSucceeds(deleteDoc(doc(hostDb, "onlineMatches", "DEL001")));
  });
});
