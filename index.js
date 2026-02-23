const express = require("express");
const cors = require("cors");
const multer = require("multer");

const app = express();
const upload = multer({ dest: "uploads/" });

app.use(cors());
app.use(express.json());

const PORT = 51091;
const HOST = `http://localhost:${PORT}/api`;

// ================================
// 가짜 DB
// ================================
let USER = {
  mberId: "user",
  mberPassword: "1234",
  mberNm: "Mobile man",
  sexdstn: "M",
  height: 170,
  weight: 65,
  brthdy: "2000-01-01",
  stepTarget: 6000,
  waterTarget: 2000
};

let TOKEN = null;
let STEP = 0;
let WATER = 0;
let HEART_LIST = [];
let FOOD_LIST = [];
let ALARM_LIST = [];

// ================================
// 공통 응답
// ================================
const ok = (res, extra = {}) =>
  res.json({
    STATUS_CD: "M0000",
    STATUS_MSG: "SUCCESS",
    success: true,
    host: HOST,
    ...extra
  });

const err = (res, msg = "ERROR") =>
  res.status(200).json({
    STATUS_CD: "E0001",
    STATUS_MSG: msg,
    success: false,
    host: HOST
  });

// ================================
// 인증 체크
// ================================
const auth = (req, res, next) => {
  const a = req.headers.authorization;
  if (!a || a !== `Bearer ${TOKEN}`) return err(res, "INVALID TOKEN");
  next();
};

// ================================
// 101. Sign-up
// ================================
app.post("/api/authenticate/signup", upload.none(), (req, res) => {
  USER = { ...USER, ...req.body };
  ok(res);
});

// ================================
// 102. Sign-in
// ================================
app.post("/api/authenticate/signin", (req, res) => {
  const { mberId, mberPassword } = req.body;

  if (mberId === USER.mberId && mberPassword === USER.mberPassword) {
    TOKEN = Math.random().toString(16).slice(2).toUpperCase();
    return ok(res, { tkn: TOKEN });
  }
  err(res, "LOGIN FAIL");
});

// ================================
// 103. Sign-out
// ================================
app.get("/api/authenticate/signout", auth, (req, res) => {
  TOKEN = null;
  ok(res);
});

// ================================
// 201. Get profile
// ================================
app.get("/api/profile", auth, (req, res) => {
  ok(res, USER);
});

// ================================
// 202. Update profile
// ================================
app.put("/api/profile", auth, (req, res) => {
  USER = { ...USER, ...req.body };
  ok(res);
});

// ================================
// 301. Home
// ================================
app.get("/api/home", auth, (req, res) => {
  ok(res, {
    ...USER,
    step: STEP,
    water: WATER,
    heartList: HEART_LIST
  });
});

// ================================
// 401. Insert step
// ================================
app.post("/api/step", auth, (req, res) => {
  STEP += req.body.stepCount || 0;
  ok(res);
});

// ================================
// 402. Get step
// ================================
app.get("/api/step", auth, (req, res) => {
  ok(res, { step: STEP });
});

// ================================
// 403. Step list by date
// ================================
app.get("/api/step/:date", auth, (req, res) => {
  ok(res, {
    list: [{
      stepUid: 1,
      rcordDt: req.params.date,
      mberId: USER.mberId,
      registDt: req.params.date,
      stepCnt: STEP
    }]
  });
});

// ================================
// 501. Insert heart (랜덤)
// ================================
app.post("/api/heart", auth, (req, res) => {
  const rate = Math.floor(Math.random() * 201);
  HEART_LIST.push({
    heartRate: rate,
    rcordDt: new Date().toISOString().slice(0,10)
  });
  ok(res);
});

// ================================
// 502. Get today heart
// ================================
app.get("/api/heart", auth, (req, res) => {
  ok(res, {
    lastHeartRate: HEART_LIST.at(-1)?.heartRate || 0,
    list: HEART_LIST
  });
});

// ================================
// 601. Insert food
// ================================
app.post("/api/food", auth, upload.single("file"), (req, res) => {
  FOOD_LIST.push({
    foodUid: FOOD_LIST.length + 1,
    foodKndCd: req.body.foodKndCd
  });
  ok(res);
});

// ================================
// 602. Get food list
// ================================
app.get("/api/food/:date", auth, (req, res) => {
  ok(res, { list: FOOD_LIST });
});

// ================================
// 603. Delete food
// ================================
app.delete("/api/food/:id", auth, (req, res) => {
  FOOD_LIST = FOOD_LIST.filter(f => f.foodUid != req.params.id);
  ok(res);
});

// ================================
// 701. Insert water
// ================================
app.post("/api/water", auth, (req, res) => {
  WATER += req.body.water || 0;
  ok(res);
});

// ================================
// 702. Get water
// ================================
app.get("/api/water", auth, (req, res) => {
  ok(res, { water: WATER });
});

// ================================
// 801. Insert alarm
// ================================
app.post("/api/alarm", auth, (req, res) => {
  ALARM_LIST.push({
    alarmUid: ALARM_LIST.length + 1,
    ...req.body,
    useYn: "Y"
  });
  ok(res);
});

// ================================
// 802. Get alarm list
// ================================
app.get("/api/alarm", auth, (req, res) => {
  ok(res, { list: ALARM_LIST });
});

// ================================
// 803. Modify alarm
// ================================
app.put("/api/alarm/:uid/:useYn", auth, (req, res) => {
  ALARM_LIST = ALARM_LIST.map(a =>
    a.alarmUid == req.params.uid ? { ...a, useYn: req.params.useYn } : a
  );
  ok(res);
});

// ================================
app.listen(PORT, () => {
  console.log(`✅ MOCK API RUNNING : ${HOST}`);
});
