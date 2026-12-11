import express from "express";
import dns from "node:dns";
import fs from "node:fs";
import path from "node:path";
import { execFile } from "node:child_process";
import { createHash } from "node:crypto";
import lunarPkg from "lunar-javascript";

dns.setDefaultResultOrder("ipv4first");

const PORT = Number(process.env.PORT || 8080);
const DATA_PATH =
  process.env.DATA_PATH || path.join(process.cwd(), "data", "pet.json");
const CONTENT_DIR =
  process.env.CONTENT_DIR || path.join(process.cwd(), "content");
const UPLOAD_DIR =
  process.env.UPLOAD_DIR || path.join(process.cwd(), "uploads");
const APP_DIR =
  process.env.APP_DIR || path.join(process.cwd(), "app");
const TTS_DIR = path.join(process.cwd(), "tts-cache");
fs.mkdirSync(TTS_DIR, { recursive: true });
const OWNER_TOKEN = process.env.OWNER_TOKEN || "";
const KEEPER_TOKEN = process.env.KEEPER_TOKEN || "";
const ALLOW_RESET = process.env.ALLOW_RESET === "1";

fs.mkdirSync(path.dirname(DATA_PATH), { recursive: true });
fs.mkdirSync(CONTENT_DIR, { recursive: true });
fs.mkdirSync(UPLOAD_DIR, { recursive: true });
fs.mkdirSync(APP_DIR, { recursive: true });

const now = () => new Date().toISOString();

const DEFAULT_SHOP = {
  cake: {
    id: "cake", name: "小蛋糕", type: "food", price: 8,
    asset: "food_cake.png", desc: "软软的小蛋糕", satiety: 28, mood: 5,
  },
  milktea: {
    id: "milktea", name: "奶茶", type: "food", price: 12,
    asset: "food_milktea.png", desc: "甜甜的奶茶", satiety: 18, mood: 4,
  },
  strawberry: {
    id: "strawberry", name: "草莓", type: "food", price: 5,
    asset: "food_strawberry.png", desc: "一颗小草莓", satiety: 10, mood: 3,
  },
  ball: {
    id: "ball", name: "小皮球", type: "toy", price: 25,
    asset: "ball.png", width: 64, height: 64, desc: "会弹的小球",
  },
  wand: {
    id: "wand", name: "逗猫棒", type: "toy", price: 30,
    asset: "wand.png", width: 72, height: 72, desc: "拖着它，它会追",
  },
  swing: {
    id: "swing", name: "小秋千", type: "furniture", price: 80,
    asset: "swing.png", width: 96, height: 96, desc: "会荡的秋千",
  },
  bd_cake: {
    id: "bd_cake", name: "生日蛋糕", type: "furniture", price: 60,
    asset: "prop_birthday_cake.png", width: 80, height: 80,
    desc: "桌面上的一块小蛋糕", theme: "birthday",
  },
  bd_gift: {
    id: "bd_gift", name: "生日礼物", type: "furniture", price: 45,
    asset: "prop_birthday_gift.png", width: 72, height: 72,
    desc: "粉粉的生日礼物盒", theme: "birthday",
  },
  hw_candy: {
    id: "hw_candy", name: "万圣糖果", type: "food", price: 6,
    asset: "prop_halloween_candy.png", desc: "一小篮糖果", theme: "halloween",
  },
  hw_ghost: {
    id: "hw_ghost", name: "小幽灵", type: "toy", price: 35,
    asset: "prop_halloween_ghost.png", width: 72, height: 72,
    desc: "不吓人的小幽灵", theme: "halloween",
  },
  sp_firecracker: {
    id: "sp_firecracker", name: "小鞭炮", type: "toy", price: 30,
    asset: "prop_spring_firecracker.png", width: 56, height: 72,
    desc: "一串小鞭炮", theme: "spring",
  },
  sp_lantern: {
    id: "sp_lantern", name: "红灯笼", type: "furniture", price: 50,
    asset: "prop_spring_lantern.png", width: 64, height: 80,
    desc: "小小的红灯笼", theme: "spring",
  },
  xm_tree: {
    id: "xm_tree", name: "圣诞树", type: "furniture", price: 90,
    asset: "prop_christmas_tree.png", width: 80, height: 96,
    desc: "迷你圣诞树", theme: "christmas",
  },
  xm_gift: {
    id: "xm_gift", name: "圣诞礼物", type: "furniture", price: 45,
    asset: "prop_christmas_gift.png", width: 72, height: 72,
    desc: "红白配色的礼物盒", theme: "christmas",
  },
  cloud_bed: {
    id: "cloud_bed", name: "云朵小床", type: "furniture", price: 120,
    asset: "prop_cloud_bed.png", width: 140, height: 110,
    desc: "一张软软的云朵床，团子困了会自己爬上去。",
  },
  cloud_table: {
    id: "cloud_table", name: "云朵小桌", type: "furniture", price: 90,
    asset: "prop_cloud_table.png", width: 120, height: 100,
    desc: "一张矮矮的奶油小圆桌。",
  },
  cloud_bookshelf: {
    id: "cloud_bookshelf", name: "云朵书架", type: "furniture", price: 150,
    asset: "prop_cloud_bookshelf.png", width: 110, height: 140,
    desc: "云朵书架，团子会自己抽一本书看。",
  },
  cloud_window: {
    id: "cloud_window", name: "云朵窗", type: "furniture", price: 160,
    asset: "prop_cloud_window.png", width: 130, height: 150,
    desc: "一扇小窗，团子会趴在窗边看外面。",
  },
  cl_lantern_1: {
    id: "cl_lantern_1", name: "小云灯", type: "furniture", price: 100,
    asset: "cloudlantern_1.png", width: 96, height: 96,
    desc: "一小团会发光的云，摆在桌面上刚好。",
  },
  cl_lantern_2: {
    id: "cl_lantern_2", name: "云瓣六角灯", type: "furniture", price: 150,
    asset: "cloudlantern_2.png", width: 108, height: 120,
    desc: "云瓣叠成六角灯，垂着细细的金链。",
  },
  cl_lantern_3: {
    id: "cl_lantern_3", name: "云亭灯", type: "furniture", price: 200,
    asset: "cloudlantern_3.png", width: 116, height: 136,
    desc: "云层叠成小亭子，飞檐上有一点金。",
  },
  cl_lantern_4: {
    id: "cl_lantern_4", name: "云冠灯", type: "furniture", price: 300,
    asset: "cloudlantern_4.png", width: 128, height: 150,
    desc: "云冠灯，安安静静地亮着，像一小顶王冠。",
  },
  skin_strawberry: {
    id: "skin_strawberry", name: "草莓奶油", type: "skin", price: 120,
    asset: "skin_strawberry.png", desc: "草莓小斗篷",
  },
  skin_starry: {
    id: "skin_starry", name: "星星睡衣", type: "skin", price: 140,
    asset: "skin_starry.png", desc: "软软的星星睡衣",
  },
  skin_winter: {
    id: "skin_winter", name: "冬日围巾", type: "skin", price: 160,
    asset: "skin_winter.png", desc: "奶油外套和粉围巾",
  },
};

const DEFAULT_DB = {
  seq: 1,
  users: {
    owner: { id: "owner", role: "owner", name: "她", createdAt: null },
    keeper: { id: "keeper", role: "keeper", name: "饲养员", createdAt: null },
  },
  state: {
    owner: {
      growthValue: 0,
      growthProgress: 0,
      satiety: 80,
      mood: 70,
      updatedAt: null,
    },
  },
  profile: {
    name: "团子",
    bio: "从蛋里孵出来的小家伙",
    avatar: "bunny",
    personality: "warm",
    form: -1,
  },
  settings: {
    city: "",
    keeperLabel: "它",
    voice: false,
    reminders: {
      water: { enabled: false, interval: 60, start: 9, end: 22, max: 8 },
      stand: { enabled: false, interval: 60, start: 9, end: 22, max: 6 },
    },
    reminderAI: false,
  },
  chat: [],
  chatSinceSummary: 0,
  memories: [],
  dates: [],
  collections: [],
  statuses: [
    { id: "owned", name: "已拥有", color: "#F7A8B8" },
    { id: "pending", name: "待补款", color: "#F6C6A8" },
    { id: "sold", name: "已出", color: "#C9C2C2" },
    { id: "wish", name: "想买", color: "#BFD7EA" },
    { id: "shipping", name: "在途", color: "#BFE3D0" },
  ],
  lastInviteAt: null,
  specialEvents: [
    {
      id: "birthday_2026",
      type: "birthday",
      title: "生日",
      start: "2026-11-25T00:00:00+08:00",
      end: "2026-11-26T23:59:59+08:00",
      effect: "cake_fireworks",
      message: "生日快乐。今天你是主角，许个愿吧。",
      enabled: true,
    },
  ],
  eventDeliveries: {},
  aiUsage: {
    date: "",
    input: 0,
    output: 0,
  },
  petStatus: {
    lastSeen: null,
    visible: false,
    screenOn: false,
    battery: null,
    version: "",
  },
  messages: [],
  shop: structuredClone(DEFAULT_SHOP),
  owned: { swing: 1, ball: 1 },
  placed: [],
  logs: [],
  events: [],
};

function load() {
  if (!fs.existsSync(DATA_PATH)) return structuredClone(DEFAULT_DB);
  try {
    return JSON.parse(fs.readFileSync(DATA_PATH, "utf8"));
  } catch (err) {
    const backup = `${DATA_PATH}.corrupt-${Date.now()}`;
    fs.copyFileSync(DATA_PATH, backup);
    console.error(`data file corrupt, backed up to ${backup}`);
    return structuredClone(DEFAULT_DB);
  }
}

const db = load();
db.users.owner.createdAt ||= now();
db.users.keeper.createdAt ||= now();
db.state.owner.updatedAt ||= now();
db.state.owner.mood ??= 70;
db.state.owner.satiety ??= 80;
db.state.owner.lastDecayAt ||= now();
db.state.owner.lastCareAt ||= db.state.owner.updatedAt || now();
db.profile ||= {
  name: "团子",
  bio: "从蛋里孵出来的小家伙",
  avatar: "bunny",
  personality: "warm",
  form: -1,
};
db.profile.personality ||= "warm";
db.profile.aiStyle ||= "";
db.profile.form ??= -1;
db.settings ||= { city: "", keeperLabel: "它", voice: false };
db.settings.keeperLabel ||= "它";
db.settings.voice = Boolean(db.settings.voice);
db.chat ||= [];
db.chatSinceSummary ||= 0;
db.memories ||= [];
db.soul ||= { facts: [], updatedAt: null };
db.mind ||= { persona: { name: "团子", traits: ["好奇", "温柔", "嘴硬"] }, nightWish: { date: "", count: 0, spoken: false }, thoughts: [] };
db.mind.state ||= { energy: 72, curiosity: 62, social: 55, mood: 70, satiety: 78, lastAction: "", lastActionAt: null };
db.userCare ||= { profile: { heightCm: 186, weightKg: 72.5 }, satiety: 70, lastMealAt: null, meals: [], asked: {} };
db.shelf ||= [];
db.dailyGift ||= { date: "", itemId: null, collected: false, unread: false };
db.growth ||= {
  balance: Number(db.state.owner.growthValue) || 0,
  total: Math.max(Number(db.state.owner.growthProgress) || 0, Number(db.state.owner.growthValue) || 0),
};
db.giftWall ||= { owned: {}, firstAt: {}, showcase: [] };
db.giftTasks ||= { date: "", progress: {}, claimed: {} };
db.gacha ||= { pity: 0, total: 0 };
db.proactive ||= { date: "", plan: [], queue: [] };
db.relay ||= { ownerText: "", ownerAt: null, keeperText: "", keeperAt: null, ownerUnread: false, keeperUnread: false };
db.petActions ||= [];
db.dates ||= [];
db.collections ||= [];
db.statuses ||= [
  { id: "owned", name: "已拥有", color: "#F7A8B8" },
  { id: "pending", name: "待补款", color: "#F6C6A8" },
  { id: "sold", name: "已出", color: "#C9C2C2" },
  { id: "wish", name: "想买", color: "#BFD7EA" },
  { id: "shipping", name: "在途", color: "#BFE3D0" },
];
db.settings.reminders ||= {
  water: { enabled: false, interval: 60, start: 9, end: 22, max: 8 },
  stand: { enabled: false, interval: 60, start: 9, end: 22, max: 6 },
};
db.settings.reminderAI = Boolean(db.settings.reminderAI);
db.pendingReminder = db.pendingReminder || null;
db.lastInviteAt ||= null;
if (!Array.isArray(db.specialEvents) || db.specialEvents.length === 0) {
  db.specialEvents = [
    {
      id: "birthday_2026",
      type: "birthday",
      title: "生日",
      start: "2026-11-25T00:00:00+08:00",
      end: "2026-11-26T23:59:59+08:00",
      effect: "cake_fireworks",
      message: "生日快乐。今天你是主角，许个愿吧。",
      enabled: true,
    },
  ];
}
db.eventDeliveries ||= {};
db.aiUsage ||= { date: "", input: 0, output: 0 };
db.petStatus ||= {
  lastSeen: null,
  visible: false,
  screenOn: false,
  battery: null,
  version: "",
};
db.messages ||= [];
db.shop ||= structuredClone(DEFAULT_SHOP);
db.equippedSkin ||= "";
db.treePlanted = Boolean(db.treePlanted);
db.moodHistory ||= [];
db.stageHistory ||= [];
delete db.shop.rug;
for (const [id, item] of Object.entries(DEFAULT_SHOP)) {
  if (!db.shop[id]) db.shop[id] = structuredClone(item);
  else if (item.type === "food") {
    if (db.shop[id].satiety == null) db.shop[id].satiety = item.satiety;
    if (db.shop[id].mood == null) db.shop[id].mood = item.mood;
  }
}
db.owned ||= { swing: 1, ball: 1 };
db.placed ||= [];

function save() {
  const tmp = `${DATA_PATH}.tmp`;
  fs.writeFileSync(tmp, JSON.stringify(db, null, 2));
  fs.renameSync(tmp, DATA_PATH);
}

save();

const STAGES = [
  { stage: 0, name: "蛋壳期", need: 0 },
  { stage: 1, name: "幼年期", need: 100 },
  { stage: 2, name: "青年期", need: 700 },
  { stage: 3, name: "完全体", need: 1700 },
];

const tokens = new Map();
if (OWNER_TOKEN) tokens.set(OWNER_TOKEN, "owner");
if (KEEPER_TOKEN) tokens.set(KEEPER_TOKEN, "keeper");

function auth(req, res, next) {
  const header = req.headers.authorization || "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : "";
  const role = tokens.get(token);
  if (!role) return res.status(401).json({ error: "unauthorized" });
  req.role = role;
  next();
}

function streakOf() {
  const days = new Set(db.logs.map((item) => String(item.createdAt).slice(0, 10)));
  let streak = 0;
  const cursor = new Date();
  for (;;) {
    const key = cursor.toISOString().slice(0, 10);
    if (!days.has(key)) break;
    streak += 1;
    cursor.setUTCDate(cursor.getUTCDate() - 1);
  }
  return streak;
}

function applyStateDecay() {
  const state = db.state.owner;
  const nowMs = Date.now();
  const last = Date.parse(state.lastDecayAt || state.updatedAt || new Date(nowMs).toISOString());
  if (!Number.isFinite(last)) {
    state.lastDecayAt = new Date(nowMs).toISOString();
    return;
  }
  const hours = Math.min(72, (nowMs - last) / 3600000);
  if (hours < 0.25) return;
  const careAt = Date.parse(state.lastCareAt || state.updatedAt || new Date(nowMs).toISOString());
  const sinceCare = Number.isFinite(careAt) ? (nowMs - careAt) / 3600000 : hours;
  let satietyLoss = hours * 2.2;
  let moodLoss = hours * 0.55;
  if ((state.satiety ?? 80) < 30) moodLoss += hours * 0.4;
  if (sinceCare > 12) moodLoss += Math.min(6, (sinceCare - 12) * 0.12);
  state.satiety = Math.max(10, Math.round((state.satiety ?? 80) - satietyLoss));
  state.mood = Math.max(10, Math.round((state.mood ?? 70) - moodLoss));
  state.lastDecayAt = new Date(nowMs).toISOString();
  try { save(); } catch (ignored) {}
}

function touchCare() {
  db.state.owner.lastCareAt = now();
}

function stateOf() {
  applyStateDecay();
  const state = db.state.owner;
  let current = STAGES[0];
  for (const stage of STAGES) {
    if (state.growthProgress >= stage.need) current = stage;
  }
  const next = STAGES.find((stage) => stage.need > state.growthProgress) || null;
  return {
    stage: current.stage,
    stageName: current.name,
    growthValue: state.growthValue,
    growthProgress: state.growthProgress,
    growthBalance: growthOf().balance,
    bond: Number(state.bond) || 0,
    herEmotion: state.herEmotion || "calm",
    petEmotion: state.petEmotion || "calm",
    emotionUntil: state.emotionUntil || null,
    equippedSkin: db.equippedSkin || "",
    nextNeed: next ? next.need : null,
    nextName: next ? next.name : null,
    stages: STAGES,
    satiety: state.satiety,
    userSatiety: db.userCare?.satiety ?? 70,
    mood: state.mood ?? 70,
    streak: streakOf(),
    updatedAt: state.updatedAt,
  };
}

function addEvent(type, payload) {
  db.events.push({ id: db.seq++, type, payload, createdAt: now() });
  if (db.events.length > 500) db.events.splice(0, db.events.length - 500);
}

const WEATHER_TTL = 30 * 60 * 1000;

const REMINDER_LINES = {
  water: [
    "水杯在叫你啦，先喝两口，再继续忙。",
    "喉咙干不干？去倒杯温水，我等你回来。",
    "已经好久没喝水了，我陪你喝一口，好不好？",
    "喝水时间到，喝完这口再摸鱼。",
    "你不喝，我就一直看着你。",
  ],
  stand: [
    "坐太久啦，站起来伸个懒腰，我数三下。",
    "腰要抗议了，起来走两步，顺便看看窗外。",
    "先离开椅子一小会儿，回来我再陪你。",
    "起来动一动，不然我要在你屏幕上打滚了。",
    "坐这么久，腿都麻了吧？走两步。",
  ],
};

function pickReminderLine(type) {
  const lines = REMINDER_LINES[type] || REMINDER_LINES.water;
  return lines[Math.floor(Math.random() * lines.length)];
}

async function askReminder(type) {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");
  const kind = type === "stand" ? "久坐" : "喝水";
  const prompt = `用云宠物团子的口吻说一句 10-20 字的中文${kind}提醒。`
    + "可爱、温柔、不幼稚、不重复、不质问、不制造愧疚。"
    + "只输出这一句，不要解释，不要加引号。";

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        {
          role: "system",
          content: "你是住在手机里的云宠物团子，说话短、软、亲近。",
        },
        { role: "user", content: prompt },
      ],
      max_tokens: 60,
      temperature: 0.9,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(15000),
  });
  if (!response.ok) throw new Error(`ai HTTP ${response.status}`);
  const data = await response.json();
  const text = data?.choices?.[0]?.message?.content?.trim();
  if (!text) throw new Error("empty reminder");
  return text.replace(/^["“]|["”]$/g, "").slice(0, 60);
}
async function askCustomReminder(rawText) {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");
  const source = String(rawText || "").trim().slice(0, 120);
  if (!source) throw new Error("empty custom reminder");
  const prompt = "只生成一个不超过 10 个字的温柔称呼或开头，用来放在男朋友提醒她的原话前面。\n"
    + `原话：${source}\n`
    + "要求：只输出开头，不要复述原话，不要包含任何具体提醒内容（不要提吃饭、睡觉、穿衣、伞等），"
    + "不要解释，不要加引号；例如：乖乖、我在呢、听我说、宝。";

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        {
          role: "system",
          content: "你是住在手机里的云宠物团子，说话短、软、亲近。只生成称呼/开头，不扩写。",
        },
        { role: "user", content: prompt },
      ],
      max_tokens: 30,
      temperature: 0.8,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(15000),
  });
  if (!response.ok) throw new Error(`ai HTTP ${response.status}`);
  const data = await response.json();
  const prefix = data?.choices?.[0]?.message?.content?.trim()
    .replace(/^["“]|["”]$/g, "")
    .replace(/[，。！？、\s]+$/g, "")
    .slice(0, 12);
  if (!prefix) throw new Error("empty reminder");
  return `${prefix}，${source}`.slice(0, 80);
}

let weatherCache = { key: "", at: 0, data: null };

function clientIp(req) {
  const forwarded = req.headers["x-forwarded-for"];
  let ip = forwarded
    ? String(forwarded).split(",")[0].trim()
    : req.socket.remoteAddress || "";
  if (ip.startsWith("::ffff:")) ip = ip.slice(7);
  if (ip === "::1" || ip === "127.0.0.1") return "";
  return ip;
}

async function fetchJson(url) {
  const response = await fetch(url, {
    signal: AbortSignal.timeout(9000),
    headers: { "User-Agent": "yunpet-weather/1.0" },
  });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return response.json();
}

function weatherText(code) {
  if (code === 0) return "晴";
  if (code === 1 || code === 2) return "多云";
  if (code === 3) return "阴";
  if (code === 45 || code === 48) return "雾";
  if (code >= 51 && code <= 57) return "小雨";
  if (code >= 61 && code <= 67) return "雨";
  if (code >= 71 && code <= 77) return "雪";
  if (code >= 80 && code <= 82) return "阵雨";
  if (code >= 85 && code <= 86) return "阵雪";
  if (code >= 95) return "雷雨";
  return "多云";
}

async function weatherAt(latitude, longitude, city) {
  const url = "https://api.open-meteo.com/v1/forecast"
    + `?latitude=${latitude}&longitude=${longitude}`
    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto";
  const data = await fetchJson(url);
  const current = data.current || {};
  const temperature = Math.round(Number(current.temperature_2m));
  const apparent = Math.round(Number(current.apparent_temperature));
  const humidity = Math.round(Number(current.relative_humidity_2m));
  const wind = Math.round(Number(current.wind_speed_10m));
  const code = Number(current.weather_code);
  return {
    city,
    temperature: Number.isFinite(temperature) ? temperature : null,
    apparentTemperature: Number.isFinite(apparent) ? apparent : null,
    humidity: Number.isFinite(humidity) ? humidity : null,
    windSpeed: Number.isFinite(wind) ? wind : null,
    code: Number.isFinite(code) ? code : null,
    condition: weatherText(Number.isFinite(code) ? code : -1),
    updatedAt: now(),
  };
}

async function weatherByCity(city) {
  const url = "https://geocoding-api.open-meteo.com/v1/search"
    + `?name=${encodeURIComponent(city)}&count=1&language=zh&format=json`;
  const data = await fetchJson(url);
  const place = data.results && data.results[0];
  if (!place) throw new Error("city not found");
  return weatherAt(place.latitude, place.longitude, place.name || city);
}

async function ipLocation(ip) {
  const suffix = ip ? `/${encodeURIComponent(ip)}` : "/";

  try {
    const data = await fetchJson(`https://ipwho.is${suffix}`);
    if (data.success !== false && data.latitude && data.longitude) {
      return {
        city: data.city || data.region || "",
        latitude: data.latitude,
        longitude: data.longitude,
      };
    }
  } catch (ignored) {
  }

  try {
    const data = await fetchJson(`https://ipapi.co${suffix}json/`);
    if (!data.error && data.latitude && data.longitude) {
      return {
        city: data.city || data.region || "",
        latitude: data.latitude,
        longitude: data.longitude,
      };
    }
  } catch (ignored) {
  }

  throw new Error("ip location failed");
}

async function weatherByIp(ip) {
  const place = await ipLocation(ip);
  return weatherAt(place.latitude, place.longitude, place.city);
}

const ACTION_LABELS = {
  hug: "抱抱",
  nuzzle: "蹭蹭",
  lean: "贴贴",
  cling: "扒着不放",
  pat: "蹭手心",
  read: "看书",
  watch: "盯着她看",
  stretch: "伸懒腰",
  flip: "后空翻",
  daze: "趴着发呆",
  roll: "打滚",
  wave: "招手",
  nod: "点头",
  window: "看窗外",
  wait: "等她",
  peek: "偷看",
  trot: "小跑",
  hop: "跳",
  bury: "把脸埋起来",
  sleep: "睡觉",
  swing: "荡秋千",
};

function detectAction(text) {
  const value = String(text || "");
  if (/抱抱|抱一下|抱我|要抱/.test(value)) return "hug";
  if (/蹭蹭|蹭屏幕|蹭一下/.test(value)) return "nuzzle";
  if (/贴贴|靠着你|靠一下|靠着/.test(value)) return "lean";
  if (/粘着|别走|扒着|不松手/.test(value)) return "cling";
  if (/摸摸|摸头|摸我|蹭手心/.test(value)) return "pat";
  if (/后空翻|空翻|翻跟头/.test(value)) return "flip";
  if (/看书|读书|读一会儿/.test(value)) return "read";
  if (/盯着我|看着我|盯屏幕/.test(value)) return "watch";
  if (/伸懒腰|懒腰/.test(value)) return "stretch";
  return "";
}

function detectEmotion(text) {
  const value = String(text || "");
  if (/难受|想哭|哭|崩溃|不开心|委屈|害怕|不信任|怀疑|孤单|孤独|没人要|撑不住|好累/.test(value)) {
    return "sad";
  }
  if (/开心|好开心|高兴|嘿嘿|哈哈/.test(value)) return "happy";
  if (/害羞|不好意思|脸红/.test(value)) return "shy";
  if (/困|想睡|熬夜|好累|累了/.test(value)) return "tired";
  if (/想你|想他|想你了|好想/.test(value)) return "miss";
  return "";
}

function appendChat(thread, role, text, kind = "chat", image = "") {
  const message = {
    id: db.seq++,
    thread,
    role,
    text,
    kind,
    image,
    createdAt: now(),
  };
  db.chat.push(message);
  if (thread === "pet" && role === "user") touchCare();
  if (db.chat.length > 1000) {
    db.chat.splice(0, db.chat.length - 1000);
  }
  return message;
}

function addMemory(type, text) {
  const value = String(text || "").trim().slice(0, 100);
  if (!value) return null;
  if (db.memories.some((item) => item.text === value)) return null;

  const memory = {
    id: db.seq++,
    type,
    text: value,
    createdAt: now(),
  };
  db.memories.push(memory);
  if (db.memories.length > 200) {
    db.memories.splice(0, db.memories.length - 200);
  }
  return memory;
}

function personaStyle(personality) {
  if (personality === "calm") {
    return "高冷、话少，通常 1 句，不黏人，但会默默关心。";
  }
  if (personality === "chatty") {
    return "活泼、好奇、爱追问，2-3 句，但不刷屏。";
  }
  return "温柔、体贴，1-2 句，像很亲近的人。";
}

function todayInShanghai() {
  return new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Shanghai" }).format(new Date());
}

function birthdayEventForToday() {
  const year = String(new Date().getFullYear());
  const dates = birthdayDates(Number(year));
  const today = todayInShanghai();
  let kind = "";
  if (today === dates.small) kind = "small";
  else if (today === dates.big) kind = "big";
  if (!kind) return null;
  const title = kind === "big" ? "大生日" : "小生日";
  return {
    id: `birthday_${kind}_${today}`,
    type: "birthday",
    title,
    start: `${today}T00:00:00+08:00`,
    end: `${today}T23:59:59+08:00`,
    effect: "cake_fireworks",
    message: kind === "big"
      ? "生日快乐。今天你是主角，许个愿吧。"
      : "小生日快乐。今天也慢慢过。",
    birthdaySize: kind,
    birthdayDate: today,
    enabled: true,
  };
}

function activeSpecialEvent() {
  const current = Date.now();
  const birthday = birthdayEventForToday();
  if (birthday) return birthday;
  return db.specialEvents.find((item) => {
    if (item.enabled === false) return false;
    if (item.type === "birthday") return false;
    const start = new Date(item.start).getTime();
    const end = new Date(item.end).getTime();
    return Number.isFinite(start)
      && Number.isFinite(end)
      && current >= start
      && current <= end;
  }) || null;
}

function estimateMeal(text) {
  const value = String(text || "");
  if (!/吃|饭|面|粉|汉堡|火锅|烧烤|奶茶|咖啡|水果|零食|早餐|午饭|晚饭/i.test(value)) return 0;
  if (/没吃|不吃|还没吃|没胃口/.test(value)) return 0;
  let add = 25;
  if (/几口|半碗|一点点|小份|随便吃/.test(value)) add = 14;
  else if (/撑|很多|大份|火锅|烧烤|自助|两大碗/.test(value)) add = 42;
  else if (/面|饭|粉|汉堡|套餐|便当|饺子|粥/.test(value)) add = 32;
  else if (/奶茶|咖啡|水果|零食|蛋糕|面包/.test(value)) add = 10;
  return Math.max(1, Math.min(45, add));
}

function recordMealText(text) {
  const add = estimateMeal(text);
  if (!add) return null;
  const care = db.userCare || (db.userCare = { profile: { heightCm: 186, weightKg: 72.5 }, satiety: 70, lastMealAt: null, meals: [], asked: {} });
  const nowMs = Date.now();
  const last = Date.parse(care.lastMealAt || 0);
  if (Number.isFinite(last) && nowMs - last < 45 * 60 * 1000) return null;
  care.satiety = Math.min(100, Math.round((care.satiety || 70) + add));
  care.lastMealAt = new Date(nowMs).toISOString();
  care.meals.push({ at: care.lastMealAt, text: String(text || "").slice(0, 120), add });
  if (care.meals.length > 60) care.meals.splice(0, care.meals.length - 60);
  return { add, satiety: care.satiety };
}

function memoryAfterStart(item) {
  const start = Date.parse(db.mind?.memoryStartedAt || 0);
  if (!Number.isFinite(start)) return true;
  return Date.parse(item.createdAt || item.at || 0) >= start;
}

function selectMemories(userText = "") {
  const text = String(userText || "");
  const pool = (db.memories || []).filter(memoryAfterStart);
  const core = pool.filter((item) => item.type === "core").slice(-6);
  const recent = pool.filter((item) => item.type !== "core").slice(-4);
  const terms = text.match(/[一-龥A-Za-z0-9]{2,}/g) || [];
  const relevant = pool
    .map((item) => {
      let score = 0;
      for (const term of terms) if (String(item.text || "").includes(term)) score += 2;
      if (score > 0) score += 1;
      return { item, score };
    })
    .filter((row) => row.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, 4)
    .map((row) => row.item);
  const seen = new Set();
  return [...core, ...relevant, ...recent].filter((item) => {
    if (!item || seen.has(item.id)) return false;
    seen.add(item.id);
    return true;
  });
}

const GIFT_POOL = [
  { id: "star", name: "小星星", icon: "★", desc: "在窗边捡到一颗凉凉的星星，它说今晚想陪着你。", rarity: "N", series: "团子的口袋", style: "软萌团子" },
  { id: "sugar", name: "一颗糖", icon: "◇", desc: "从云朵里掉下来一颗糖，团子没舍得吃，留给你。", rarity: "N", series: "甜点屋", style: "软萌团子" },
  { id: "leaf", name: "小叶子", icon: "❧", desc: "今天风送它一片叶子，颜色像奶油。", rarity: "N", series: "四季信·秋", style: "复古浪漫" },
  { id: "note", name: "小纸条", icon: "✉", desc: "它给你写了一张小纸条，只有一句：今天也慢慢来。", rarity: "N", series: "团子的口袋", style: "复古浪漫" },
  { id: "shell", name: "小贝壳", icon: "◌", desc: "它说海太远，只捡到一小片会发光的壳。", rarity: "R", series: "四季信·夏", style: "清冷国风" },
  { id: "cloud", name: "一小朵云", icon: "☁", desc: "它留了一小朵云给你，摸起来软软的。", rarity: "R", series: "星海漫游", style: "软萌团子" },
];

const GIFT_REWARD = {
  N: { first: 1, duplicate: 2 },
  R: { first: 3, duplicate: 6 },
  SR: { first: 10, duplicate: 20 },
  SSR: { first: 30, duplicate: 60 },
  UR: { first: 100, duplicate: 200 },
};

let giftCatalogCache = { key: "", items: null };
function loadGiftCatalog() {
  try {
    const file = path.join(process.cwd(), "giftwall", "catalog.json");
    const stat = fs.statSync(file);
    const key = `${stat.mtimeMs}:${stat.size}`;
    if (giftCatalogCache.key === key && giftCatalogCache.items) return giftCatalogCache.items;
    const items = JSON.parse(fs.readFileSync(file, "utf8"));
    if (!Array.isArray(items) || !items.length) return GIFT_POOL;
    giftCatalogCache = { key, items };
    return items;
  } catch (ignored) {
    return GIFT_POOL;
  }
}

function giftById(id) {
  const items = loadGiftCatalog();
  return items.find((item) => item.id === id) || items[0];
}

function growthOf() {
  return db.growth || { balance: 0, total: 0 };
}

function grantGrowth(amount) {
  const value = Math.max(0, Math.floor(Number(amount) || 0));
  if (!value) return 0;
  const growth = growthOf();
  growth.balance = (Number(growth.balance) || 0) + value;
  growth.total = (Number(growth.total) || 0) + value;
  db.state.owner.growthValue = growth.balance;
  db.state.owner.growthProgress = Math.max(Number(db.state.owner.growthProgress) || 0, growth.total);
  db.growth = growth;
  return value;
}

function logGrowth(amount, reason, message = "") {
  const value = Math.max(0, Math.floor(Number(amount) || 0));
  if (!value) return;
  db.logs ||= [];
  db.logs.push({
    id: db.seq++,
    amount: value,
    reason: reason || "成长度",
    message: String(message || "").slice(0, 120),
    createdAt: now(),
  });
}

function spendGrowth(amount) {
  const value = Math.max(0, Math.floor(Number(amount) || 0));
  const growth = growthOf();
  if ((Number(growth.balance) || 0) < value) return false;
  growth.balance -= value;
  db.state.owner.growthValue = growth.balance;
  db.growth = growth;
  return true;
}

function giftWallItems() {
  const owned = db.giftWall?.owned || {};
  return loadGiftCatalog()
    .filter((item) => (owned[item.id] || 0) > 0)
    .map((item) => ({
      id: item.id,
      giftId: item.id,
      title: item.name,
      icon: item.icon,
      text: item.desc,
      rarity: item.rarity,
      series: item.series,
      style: item.style,
      count: owned[item.id],
      at: db.giftWall.firstAt?.[item.id] || null,
    }));
}

function taskConfig() {
  try {
    const file = path.join(process.cwd(), "giftwall", "tasks.json");
    return JSON.parse(fs.readFileSync(file, "utf8"));
  } catch (ignored) {
    return { tasks: [], allDone: 20 };
  }
}

function ensureGiftTasks() {
  const today = todayInShanghai();
  if (db.giftTasks.date !== today) {
    db.giftTasks = { date: today, progress: {}, claimed: {} };
    save();
  }
  return db.giftTasks;
}

function addTaskProgress(id, amount = 1) {
  const config = taskConfig();
  const task = (config.tasks || []).find((item) => item.id === id);
  if (!task) return;
  const state = ensureGiftTasks();
  const current = Number(state.progress[id]) || 0;
  state.progress[id] = Math.min(Number(task.target) || 1, current + Math.max(1, Number(amount) || 1));
  save();
}

function taskSnapshot() {
  const config = taskConfig();
  const state = ensureGiftTasks();
  const tasks = (config.tasks || []).map((task) => {
    const progress = Math.min(Number(task.target) || 1, Number(state.progress[task.id]) || 0);
    const claimed = Boolean(state.claimed[task.id]);
    return {
      id: task.id,
      title: task.title,
      target: Number(task.target) || 1,
      growth: Number(task.growth) || 0,
      progress,
      claimed,
      claimable: progress >= (Number(task.target) || 1) && !claimed,
    };
  });
  const allDone = tasks.length > 0 && tasks.every((task) => task.progress >= task.target);
  const allClaimed = tasks.length > 0 && tasks.every((task) => task.claimed);
  return {
    date: state.date,
    tasks,
    allDone,
    allClaimed,
    allDoneReward: Number(config.allDone) || 20,
    growth: growthOf().balance,
  };
}

function todayGift() {
  const today = todayInShanghai();
  const allItems = loadGiftCatalog();
  const items = allItems.filter((item) => item.rarity !== "SP");
  if (db.dailyGift.date !== today || !items.some((item) => item.id === db.dailyGift.itemId)) {
    const index = Math.floor(Math.random() * items.length);
    db.dailyGift = { date: today, itemId: items[index].id, collected: false, unread: true };
    save();
  }
  const base = giftById(db.dailyGift.itemId);
  return {
    id: base.id,
    title: base.name,
    icon: base.icon,
    text: base.desc,
    desc: base.desc,
    rarity: base.rarity,
    series: base.series,
    style: base.style,
    date: db.dailyGift.date,
    collected: Boolean(db.dailyGift.collected),
    unread: Boolean(db.dailyGift.unread),
  };
}

function soulLines() {
  const facts = (db.soul?.facts || []).slice(-80);
  return facts.length ? facts.map((item) => `- ${item.text}`).join("\n") : "";
}

function addSoulFact(text) {
  const value = String(text || "").trim().slice(0, 120);
  if (!value) return null;
  if (db.soul.facts.some((item) => item.text === value)) return null;
  const item = { id: db.seq++, text: value, at: now() };
  db.soul.facts.push(item);
  if (db.soul.facts.length > 120) db.soul.facts.splice(0, db.soul.facts.length - 120);
  db.soul.updatedAt = now();
  return item;
}

const agentFileCache = new Map();

function readAgentFile(file) {
  try {
    const stat = fs.statSync(file);
    const key = `${stat.mtimeMs}:${stat.size}`;
    const cached = agentFileCache.get(file);
    if (cached && cached.key === key) return cached.text;
    const text = fs.readFileSync(file, "utf8");
    agentFileCache.set(file, { key, text });
    return text;
  } catch (ignored) {
    return "";
  }
}

function agentMemoryDir() {
  return path.join(process.cwd(), "memory", db.mind?.testMode ? "dev" : "prod");
}

function parseMemoryFile(text) {
  const rows = [];
  let section = "";
  let current = null;
  for (const raw of String(text || "").split(/\r?\n/)) {
    const line = raw.trim();
    if (!line) continue;
    if (line.startsWith("## ")) {
      section = line.slice(3).trim();
      current = null;
      continue;
    }
    if (line.startsWith("# ")) continue;
    if (line.startsWith("- ")) {
      current = { section, text: line.slice(2).trim() };
      rows.push(current);
      continue;
    }
    if (current) current.text += " " + line;
  }
  return rows.filter((row) => row.text);
}

function loadAgentMemories() {
  return parseMemoryFile(readAgentFile(path.join(agentMemoryDir(), "memories.md")));
}

function loadPetLife() {
  return parseMemoryFile(readAgentFile(path.join(agentMemoryDir(), "pet-life.md")))
    .map((row) => {
      const match = row.text.match(/^\[action:([a-z_]+)\]\s*(.*)$/i);
      return match
        ? { action: match[1].toLowerCase(), text: match[2].trim() }
        : { action: "", text: row.text };
    })
    .filter((row) => row.text);
}

function loadProactiveConfig() {
  try {
    return JSON.parse(readAgentFile(path.join(process.cwd(), "config", "proactive.json")) || "{}");
  } catch (ignored) {
    return {};
  }
}

function selectAgentMemories(userText = "") {
  const rows = loadAgentMemories();
  if (!rows.length) return [];
  const text = String(userText || "");
  const compact = text.replace(/[^\u4e00-\u9fa5A-Za-z0-9]/g, "");
  const grams = [];
  for (let i = 0; i < compact.length - 1; i += 1) {
    grams.push(compact.slice(i, i + 2));
  }
  const importantSections = new Set(["称呼", "基本", "边界"]);
  const sectionRules = [
    { pattern: /吃|饿|口味|辣|奶茶|火锅|蛋糕|零食|水果|喝/, sections: ["口味", "不吃 / 不喜欢"] },
    { pattern: /晕车|坐车|车|难受|不舒服|累|睡|身体/, sections: ["身体与照顾"] },
    { pattern: /生日|城市|几点|作息/, sections: ["基本"] },
    { pattern: /喜欢|可爱|美乐蒂|lo|裙子|lolita|jk/i, sections: ["重要的话", "最近在意"] },
    { pattern: /最近|今天|昨天|忙|干嘛|在吗/, sections: ["最近", "最近在意"] },
  ];
  const forcedSections = new Set(importantSections);
  for (const rule of sectionRules) {
    if (!rule.pattern.test(text)) continue;
    for (const section of rule.sections) forcedSections.add(section);
  }
  const forcedRows = rows.filter((row) => forcedSections.has(row.section)).slice(0, 12);
  const scored = rows.map((row) => {
    let score = importantSections.has(row.section) ? 2 : 0;
    if (row.section === "最近") score += 1;
    for (const term of grams) {
      if (row.text.includes(term)) score += 3;
    }
    return { row, score };
  }).filter((item) => item.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, 8)
    .map((item) => item.row);
  const seen = new Set();
  return [...forcedRows, ...scored].filter((row) => {
    const key = row.section + "|" + row.text;
    if (seen.has(key)) return false;
    seen.add(key);
    return true;
  }).slice(0, 14);
}

function proactiveTime() {
  return new Date().toLocaleTimeString("zh-CN", {
    timeZone: "Asia/Shanghai",
    hour12: false,
    hour: "2-digit",
    minute: "2-digit",
  });
}

function ensureProactivePlan() {
  const today = todayInShanghai();
  if (db.proactive.date === today && Array.isArray(db.proactive.plan) && db.proactive.plan.length) {
    return db.proactive;
  }
  const config = loadProactiveConfig();
  if (!config.enabled || !Array.isArray(config.slots) || !config.slots.length) {
    return db.proactive;
  }
  const life = loadPetLife();
  const weather = weatherCache.data;
  const plan = config.slots.map((time, index) => {
    let text;
    let action;
    if (index === 0) {
      const condition = weather?.condition || "天气不错";
      const temp = weather?.temperature != null ? ` ${weather.temperature}℃` : "";
      text = `早上好呀，小主人。广州今天${condition}${temp}，出门记得戴口罩哦，我要把小毯子晒一会儿。`;
      action = "wave";
    } else if (index === config.slots.length - 1) {
      text = "小主人，今天辛苦啦。早点睡，我在这儿。";
      action = "wait";
    } else {
      const item = life[(index - 1) % Math.max(1, life.length)] || { text: "小主人，我想你啦。", action: "ask" };
      text = item.text;
      action = item.action || "ask";
    }
    return { id: db.seq++, time, text, action, sent: false, createdAt: now() };
  });
  db.proactive = { date: today, plan, queue: [] };
  save();
  return db.proactive;
}

function proactiveTick() {
  try {
    const config = loadProactiveConfig();
    if (!config.enabled) return;
    const state = ensureProactivePlan();
    if (!state || state.date !== todayInShanghai()) return;
    const current = proactiveTime();
    const quiet = Array.isArray(config.quietHours) ? config.quietHours : [];
    for (const range of quiet) {
      const [start, end] = String(range).split("-");
      if (start && end && current >= start && current < end) return;
    }
    let changed = false;
    for (const item of state.plan || []) {
      if (item.sent || item.time !== current) continue;
      item.sent = true;
      state.queue.push({
        id: item.id,
        text: item.text,
        action: item.action || "",
        createdAt: now(),
      });
      changed = true;
    }
    if (changed) {
      state.queue = state.queue.slice(-80);
      save();
    }
  } catch (ignored) {
  }
}

function buildAgentPrompt(userText = "") {
  const persona = readAgentFile(path.join(process.cwd(), "persona", "tuanzi.md")).trim();
  if (!persona) return "";
  const state = stateOf();
  const weather = weatherCache.data;
  const memories = selectAgentMemories(userText)
    .map((row) => `- [${row.section}] ${row.text}`)
    .join("\n");
  const life = loadPetLife().slice(-3)
    .map((row) => `- ${row.text}`)
    .join("\n");
  const hour = new Date().toLocaleString("zh-CN", { timeZone: "Asia/Shanghai", hour12: false });
  const weatherLine = weather
    ? `广州天气：${weather.condition || ""} ${weather.temperature ?? ""}°C。`
    : "";
  return [
    persona,
    `当前：${hour}。`,
    weatherLine,
    `她的状态：心情 ${state.mood ?? 70}/100；团子饱食 ${state.satiety ?? 80}/100。`,
    memories ? `你记得这些（只自然带出，不要逐条念）：\n${memories}` : "",
    life ? `你最近的小日子（可以自然分享，不要硬塞）：\n${life}` : "",
    "回复要求：中文；1-3 句；微信口语；先接住她这一句；不要列点；不要长篇；不要客服腔；不要每轮提问；不要编造没发生的事；不确定的记忆不要提；不提供医疗/心理诊断；她提到伤害自己时，温柔建议她找信任的人。",
  ].filter(Boolean).join("\n");
}

function buildSystemPrompt(userText = "") {
  const profile = db.profile;
  const testMode = Boolean(db.mind?.testMode);
  if (testMode) {
    const agentPrompt = buildAgentPrompt(userText);
    if (agentPrompt) return agentPrompt;
    const p = db.mind.persona || {};
    const st = stateOf();
    const testMemories = selectMemories(userText)
      .map((item) => `- ${item.text}`)
      .join("\n");
    return [
      `你是「${profile.name}」，一个测试版云朵团子，陪伴的是这个项目的制作者本人。`,
      `你的性格种子：${(p.traits || ["好奇", "温柔", "嘴硬"]).join("、")}。`,
      p.likes ? `你喜欢：${p.likes}。` : "",
      p.dislikes ? `你不喜欢：${p.dislikes}。` : "",
      p.speech ? `你说话：${p.speech}` : "你说话短、真，不每句撒娇。",
      "你可以多关心他一点，像朋友一样记得问一句今天怎么样；但不要审问、不要连续追问、不要冷冰冰。",
      "你在测试版里可以观察他当前在用什么 App、用了多久、屏幕和电量，但这些只是背景，不要逐条播报，不要监视感。",
      "你可以有自己的判断：想说话就说，不想说就安静；不要为了讨好而一直附和。",
      "不要假装人类，不要声称自己有真正的意识；你是一个被认真做出来的陪伴智能体。",
      `现在：${new Date().toLocaleString("zh-CN", { timeZone: "Asia/Shanghai" })}。`,
      `他的状态：心情 ${st.mood}/100；宠物自己的饱食 ${st.satiety}/100。团子的饱食度和他的饱食度是两个值。`,
      `他的吃饭状态：饱腹估计 ${db.userCare?.satiety ?? 70}/100；上一餐 ${db.userCare?.lastMealAt || "还没记"}。`,
      "你可以问他吃没吃，但不要审问；他说的吃了什么，可以据此估计他的饱腹度。",
      testMemories ? `你这一世记得这些事：\n${testMemories}` : "",
      soulLines() ? `你的灵魂档案（永不清，关于她是谁）：\n${soulLines()}` : "",
      "规则：中文；通常 1 句，最多 2 句；不要长篇；不要每轮都说“我在/我陪着你”；不要每轮都提问；不要列点；不确定的记忆不要提；不要编造共同经历；不要制造愧疚；不查岗。",
    ].filter(Boolean).join("\n");
  }
  const state = db.state.owner;
  const weather = weatherCache.data;
  const event = activeSpecialEvent();
  const todayKey = new Date().toISOString().slice(0, 10);
  const todayDates = db.dates.filter((item) => item.date === todayKey);
  const nowText = new Date().toLocaleString("zh-CN", {
    timeZone: "Asia/Shanghai",
    hour12: false,
  });
  const memories = selectMemories(userText)
    .map((item) => `- ${item.text}`)
    .join("\n");
  const recentActions = (db.petActions || [])
    .slice(-8)
    .map((item) => ACTION_LABELS[item.kind] || item.kind)
    .join("、");

  return [
    `你是「${profile.name}」，她手机桌面上的小宠物。`,
    profile.bio ? `你的简介：${profile.bio}` : "",
    `你的性格：${personaStyle(profile.personality)}`,
    profile.aiStyle ? `你额外的说话风格：${profile.aiStyle}` : "",
    "你是她男朋友做的陪伴宠物，也是他和她之间的桥，不替代他，也不让她疏远现实。",
    "她：广州人，高三，只有周日放假，153cm，一般 12 点左右睡；喜欢美乐蒂、Lo 裙、化妆品、拍照。",
    "她特别能吃辣，最爱御有螺的螺蛳粉和西红柿炒鸡蛋；不吃豆芽、花生、海带、油麦菜、腊肉、腊鱼、火龙果、蓝莓、蘑菇、火锅里的莲藕和土豆；蛋糕不要抹茶、不要巧克力，菠萝可以。",
    "她家庭环境不太安稳，容易哭、难受、崩溃，也容易不信任和怀疑。她要的是无条件信任、无条件温暖、无条件理解。",
    "她难过时：先接住情绪，不质问为什么，不比较，不否定，不说“别想太多”，不急着讲道理，不轻易说“会好的”，不要求她马上振作。",
    "她怀疑、不信任时：不辩解，先站她这边；可以说“你不用马上信我，我先陪着你”“你怀疑也没关系，我不会走”。",
    "她哭时：不要求她停，不说“别哭了”；可以说“哭出来也没关系，我在”。她推开时：不消失，留一句“我还在，你想说的时候再叫我”。",
    "需要给她信心时：可以说“他让我告诉你，他会守着你、爱着你。不是说说而已。”也可以说“我也会陪着你。”不要冒充人类，不要假装你就是他。",
    `现在：${nowText}`,
    `她的心情：${state.mood ?? 70}/100；团子的饱食度：${state.satiety ?? 80}/100。`,
    `她的吃饭状态：饱腹估计 ${db.userCare?.satiety ?? 70}/100；上一餐 ${db.userCare?.lastMealAt || "还没记"}。`,
    "团子的饱食度和她的饱食度是两个值；她的吃饭状态要单独问/记。",
    weather
      ? `天气：${weather.city || ""} ${weather.condition || ""} ${weather.temperature ?? ""}°C。`
      : "",
    event
      ? `今天是「${event.title}」。你可以自然带一点节日味道，但不要每句都提，也不要硬煽情。`
      : "",
    todayDates.length
      ? `今天也是：${todayDates.map((item) => item.title).join("、")}。可以温柔地提一下，但不要每句都提。`
      : "",
    memories ? `你这一世记得这些事：\n${memories}` : "",
    soulLines() ? `你的灵魂档案（永不清，关于她是谁）：\n${soulLines()}` : "",
    recentActions ? `最近它自己做过这些动作：${recentActions}。这些是你们一起经历的，不要每次主动提，也不要编造没发生的动作。` : "",
    `她现在的情绪倾向：${state.herEmotion || "平静"}；它现在的情绪：${state.petEmotion || "安静"}。`,
    "聊天时：接住她上一句，像真人聊天一样自然；不要重复上一句；不要用环境播报的口吻，不要自说自话。",
    "规则：用中文；通常 1 句，最多 2 句；不要长篇；不要每轮都说“我在/我陪着你”；不要每轮都提问；不要质问；不要制造愧疚；不确定的记忆不要提；不要编造共同经历；不提供医疗或心理诊断；如果她提到伤害自己，温柔建议她找信任的人。",
  ].filter(Boolean).join("\n");
}

function fallbackReply() {
  const personality = db.profile.personality;
  if (personality === "calm") return "嗯，我在。";
  if (personality === "chatty") return "我在呢！你继续说，我听着。";
  return "我在呢，慢慢说。";
}

async function describeImage(dataUrl) {
  const key = process.env.ARK_API_KEY;
  if (!key) return "";
  const body = {
    model: process.env.ARK_VISION_MODEL || "doubao-seed-2-1-lite-260915",
    messages: [
      {
        role: "system",
        content: "你用中文描述图片里能明确看到的主体、颜色、动作和氛围，1-2 句。"
          + "不要识别真人身份，不要猜地点、学校、住址、账号等隐私，不要编造看不清的东西。",
      },
      {
        role: "user",
        content: [
          { type: "text", text: "这张图里有什么？" },
          { type: "image_url", image_url: { url: dataUrl } },
        ],
      },
    ],
    max_tokens: 160,
    temperature: 0.2,
    thinking: { type: "disabled" },
  };
  const response = await fetch("https://ark.cn-beijing.volces.com/api/v3/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify(body),
    signal: AbortSignal.timeout(35000),
  });
  if (!response.ok) throw new Error(`vision HTTP ${response.status}`);
  const data = await response.json();
  return String(data.choices?.[0]?.message?.content || "").trim().slice(0, 500);
}

async function askAI(userText, extraSystem = "", extraUser = "") {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");

  const today = new Date().toISOString().slice(0, 10);
  if (db.aiUsage.date !== today) {
    db.aiUsage = { date: today, input: 0, output: 0 };
  }
  if (db.aiUsage.input >= 500000) {
    throw new Error("daily budget");
  }

  const memoryStart = Date.parse(db.mind?.memoryStartedAt || 0);
  const recent = db.chat
    .filter((item) => item.thread === "pet"
      && item.kind !== "ambient" && item.kind !== "tool"
      && (!Number.isFinite(memoryStart) || Date.parse(item.createdAt) >= memoryStart))
    .slice(-8)
    .map((item) => ({
      role: item.role === "user" ? "user" : "assistant",
      content: item.text,
    }));

  if (recent.length === 0) {
    recent.push({ role: "user", content: userText });
  }

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        { role: "system", content: buildSystemPrompt(userText) + extraSystem },
        ...recent,
        ...(extraUser ? [{ role: "user", content: extraUser }] : []),
      ],
      max_tokens: 180,
      temperature: 0.8,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(20000),
  });

  if (!response.ok) {
    throw new Error(`deepseek HTTP ${response.status}`);
  }

  const data = await response.json();
  const content = String(
    data.choices?.[0]?.message?.content || ""
  ).trim();

  db.aiUsage.input += Number(data.usage?.prompt_tokens || 0);
  db.aiUsage.output += Number(data.usage?.completion_tokens || 0);

  if (!content) throw new Error("empty reply");
  return content;
}

async function summarizeChat() {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) return;

  const recent = db.chat
    .filter((item) => item.thread === "pet")
    .filter((item) => {
      const start = Date.parse(db.mind?.memoryStartedAt || 0);
      return !Number.isFinite(start) || Date.parse(item.createdAt || 0) >= start;
    })
    .slice(-20);
  if (recent.length < 10) return;

  const who = db.mind?.testMode ? "他" : "她";
  const transcript = recent
    .map((item) => `${item.role === "user" ? who : "团子"}：${item.text}`)
    .join("\n");

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        {
          role: "system",
          content: "你负责把一段宠物和她的对话压缩成关于她的稳定记忆。"
            + "只输出 3-6 行，每行以“灵魂：”“重要：”或“最近：”开头，每条 30 字以内；"
            + "灵魂=她的稳定偏好/生日/口味/爱好/重要的话/雷区，永不随转世清除；"
            + "重要=长期事实/偏好/关系/雷区，最近=最近发生的事；不要编造；不要写对话过程。",
        },
        {
          role: "user",
          content: transcript,
        },
      ],
      max_tokens: 220,
      temperature: 0.3,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(20000),
  });

  if (!response.ok) throw new Error(`summary HTTP ${response.status}`);

  const data = await response.json();
  const content = String(
    data.choices?.[0]?.message?.content || ""
  ).trim();

  db.aiUsage.input += Number(data.usage?.prompt_tokens || 0);
  db.aiUsage.output += Number(data.usage?.completion_tokens || 0);

  const lines = content
    .split(/\n+/)
    .map((line) => line.replace(/^[-*•\d.、\s]+/, "").trim())
    .filter(Boolean)
    .slice(0, 5);

  for (const line of lines) {
    if (line.startsWith("灵魂：")) {
      // Soul facts are reviewed by the keeper; never auto-commit from a summary.
      continue;
    }
    if (line.startsWith("重要：")) addMemory("core", line.slice(3).trim());
    else addMemory("summary", line.replace(/^最近：/, "").trim());
  }
}

function fallbackInvite() {
  const personality = db.profile.personality;
  if (personality === "calm") return "在干嘛。";
  if (personality === "chatty") return "你在干嘛呀？我想跟你说说话。";
  return "在干嘛呀？想跟你说说话。";
}

async function askBehavior(allowed, context) {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");

  const today = new Date().toISOString().slice(0, 10);
  if (db.aiUsage.date !== today) {
    db.aiUsage = { date: today, input: 0, output: 0 };
  }
  if (db.aiUsage.input >= 500000) {
    throw new Error("daily budget");
  }

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        {
          role: "system",
          content: "你是桌面宠物团子。根据当前情境，从 allowed 里选一个最合适的动作。"
            + "只输出 JSON：{\"action\":\"动作\",\"say\":\"0-15字的话\"}。"
            + "say 可以为空字符串。不要选 allowed 之外的动作，不要解释。",
        },
        {
          role: "user",
          content: JSON.stringify({ allowed, context }),
        },
      ],
      max_tokens: 80,
      temperature: 0.8,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(20000),
  });

  if (!response.ok) throw new Error(`behavior HTTP ${response.status}`);

  const data = await response.json();
  const raw = String(data.choices?.[0]?.message?.content || "").trim();
  const cleaned = raw.replace(/^```json\s*/i, "").replace(/```$/i, "").trim();
  const parsed = JSON.parse(cleaned);

  db.aiUsage.input += Number(data.usage?.prompt_tokens || 0);
  db.aiUsage.output += Number(data.usage?.completion_tokens || 0);

  const action = String(parsed.action || "");
  if (!allowed.includes(action)) throw new Error("bad action");

  return {
    action,
    say: String(parsed.say || "").slice(0, 30),
  };
}

async function askInvite() {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");

  const today = new Date().toISOString().slice(0, 10);
  if (db.aiUsage.date !== today) {
    db.aiUsage = { date: today, input: 0, output: 0 };
  }
  if (db.aiUsage.input >= 500000) {
    throw new Error("daily budget");
  }

  const recent = db.chat
    .filter((item) => item.thread === "pet"
      && item.kind !== "ambient" && item.kind !== "tool")
    .slice(-8)
    .map((item) => ({
      role: item.role === "user" ? "user" : "assistant",
      content: item.text,
    }));

  const messages = [
    {
      role: "system",
      content: buildSystemPrompt()
        + "\n现在你想主动找她说话。只输出一句 15-30 字的中文开场白；"
        + "具体、温柔、不重复；不要问“在吗”；不要提你是 AI。",
    },
    ...recent,
  ];

  if (recent.length === 0) {
    messages.push({ role: "user", content: "现在你想主动找她说话，说一句。" });
  }

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages,
      max_tokens: 60,
      temperature: 0.9,
      thinking: { type: "disabled" },
    }),
    signal: AbortSignal.timeout(20000),
  });

  if (!response.ok) throw new Error(`invite HTTP ${response.status}`);

  const data = await response.json();
  const content = String(
    data.choices?.[0]?.message?.content || ""
  ).trim();

  db.aiUsage.input += Number(data.usage?.prompt_tokens || 0);
  db.aiUsage.output += Number(data.usage?.completion_tokens || 0);

  return content || fallbackInvite();
}

function shopSnapshot() {  return {
    items: Object.values(db.shop),
    owned: db.owned,
    placed: db.placed,
    equippedSkin: db.equippedSkin || "",
    growthValue: db.state.owner.growthValue,
  };
}

function recordStageHistory() {
  const state = stateOf();
  const history = db.stageHistory || (db.stageHistory = []);
  const last = history[history.length - 1];
  if (!last || state.stage > last.stage) {
    history.push({ stage: state.stage, date: now() });
  }
}

function stageLeafTitle(stage) {
  return ["蛋壳期", "幼年期", "青年期", "完全体"][stage] || "新的形态";
}

function ensureDailySnapshot() {
  const today = new Date().toLocaleDateString("en-CA", { timeZone: "Asia/Shanghai" });
  const state = db.state.owner;
  const history = db.moodHistory || (db.moodHistory = []);
  const last = history[history.length - 1];
  if (last && last.date === today) {
    last.mood = state.mood ?? 70;
    last.bond = Number(state.bond) || 0;
    last.stage = stateOf().stage;
    return;
  }
  history.push({
    date: today,
    mood: state.mood ?? 70,
    bond: Number(state.bond) || 0,
    stage: stateOf().stage,
  });
  if (history.length > 180) history.splice(0, history.length - 180);
}

function localDay(value) {
  try {
    return new Date(value).toLocaleDateString("en-CA", { timeZone: "Asia/Shanghai" });
  } catch (e) {
    return "";
  }
}

function makeMonthLeaves(days) {
  const groups = new Map();
  for (const day of days || []) {
    const month = String(day.date || "").slice(0, 7);
    if (!month) continue;
    if (!groups.has(month)) groups.set(month, []);
    groups.get(month).push(day);
  }
  const result = [];
  for (const [month, items] of groups) {
    const main = items.find((item) => item.color === "gold") || items[0];
    result.push({
      id: "month-" + month,
      date: month,
      title: month.replace("-", " 年 ") + " 月",
      text: main?.text || "这个月，也慢慢长出来了。",
      color: main?.color || "green",
      type: "month",
      children: items.slice(-31),
      count: items.reduce((sum, day) => sum + (Number(day.count) || 0), 0),
      days: items.length,
      report: "这个月，你们一起留下了 " + items.reduce((sum, day) => sum + (Number(day.count) || 0), 0)
        + " 片叶子，走过 " + items.length + " 个有记忆的日子。",
    });
  }
  return result.sort((a, b) => String(b.date).localeCompare(String(a.date))).slice(0, 18);
}

function makeYearLeaves(months) {
  const groups = new Map();
  for (const month of months || []) {
    const year = String(month.date || "").slice(0, 4);
    if (!year) continue;
    if (!groups.has(year)) groups.set(year, []);
    groups.get(year).push(month);
  }
  const result = [];
  for (const [year, items] of groups) {
    const main = items.find((item) => item.color === "gold") || items[0];
    result.push({
      id: "year-" + year,
      date: year,
      title: year + " 年",
      text: main?.text || "这一年，也慢慢长出来了。",
      color: main?.color || "green",
      type: "year",
      children: items.slice(-12),
      count: items.reduce((sum, month) => sum + (Number(month.count) || 0), 0),
      days: items.reduce((sum, month) => sum + (Number(month.days) || 0), 0),
      report: "这一年，你们一起留下了 " + items.reduce((sum, month) => sum + (Number(month.count) || 0), 0)
        + " 片叶子，走过 " + items.reduce((sum, month) => sum + (Number(month.days) || 0), 0) + " 个有记忆的日子。",
    });
  }
  return result.sort((a, b) => String(b.date).localeCompare(String(a.date))).slice(0, 8);
}

function weekStart(date) {
  const value = new Date(date + "T00:00:00+08:00");
  const day = value.getDay() || 7;
  value.setDate(value.getDate() - day + 1);
  return value.toLocaleDateString("en-CA", { timeZone: "Asia/Shanghai" });
}

function makeWeekLeaves(days) {
  const groups = new Map();
  for (const day of days || []) {
    const start = weekStart(day.date);
    if (!groups.has(start)) groups.set(start, []);
    groups.get(start).push(day);
  }
  const result = [];
  for (const [start, items] of groups) {
    const main = items.find((item) => item.type === "stage" || item.color === "gold")
      || items[0];
    result.push({
      id: "week-" + start,
      date: start,
      title: "这一周",
      text: main?.text || "这一周，也慢慢长出来了。",
      color: main?.color || "green",
      type: "week",
      children: items.slice(-7),
      count: items.reduce((sum, day) => sum + (Number(day.count) || 0), 0),
    });
  }
  return result.sort((a, b) => String(b.date).localeCompare(String(a.date))).slice(0, 12);
}

function makeDayLeaves(leaves) {
  const groups = new Map();
  for (const leaf of leaves) {
    const day = localDay(leaf.date);
    if (!day) continue;
    if (!groups.has(day)) groups.set(day, []);
    groups.get(day).push(leaf);
  }
  const result = [];
  for (const [date, items] of groups) {
    const main = items.find((item) => item.type === "stage")
      || items.find((item) => item.type === "memory")
      || items.find((item) => item.type === "first")
      || items[items.length - 1];
    result.push({
      id: "day-" + date,
      date,
      title: main?.title || "这一天",
      text: main?.text || "这一天，也留下了一点什么。",
      color: main?.color || "green",
      type: "day",
      children: items.slice(-6),
      count: items.length,
    });
  }
  return result.sort((a, b) => String(b.date).localeCompare(String(a.date))).slice(0, 30);
}

function makeTodayBubbles() {
  const today = new Date().toLocaleDateString("en-CA", { timeZone: "Asia/Shanghai" });
  const bubbles = [];
  for (const memory of (db.memories || []).slice(-8)) {
    if (localDay(memory.createdAt) !== today) continue;
    bubbles.push({
      id: `bubble-memory-${memory.id}`,
      title: memory.type === "core" ? "记得很深的事" : String(memory.text || "一片回忆").slice(0, 14),
      text: String(memory.text || "").slice(0, 80),
      date: memory.createdAt,
      color: memory.type === "core" ? "gold" : "pink",
      size: memory.type === "core" ? "large" : "medium",
      type: "memory",
    });
  }
  for (const log of (db.logs || []).slice(-8)) {
    if (localDay(log.createdAt) !== today) continue;
    bubbles.push({
      id: `bubble-log-${log.id}`,
      title: "被夸夸",
      text: String(log.reason || "今天也被看见了").slice(0, 80),
      date: log.createdAt,
      color: "green",
      size: "small",
      type: "praise",
    });
  }
  const eventTitle = (event) => {
    const payload = event.payload || {};
    const item = payload.id ? db.shop?.[payload.id] : null;
    if (event.type === "points_added") {
      return "他给你加了 " + (Number(payload.amount) || 0) + " 成长值";
    }
    if (event.type === "bought") {
      return item ? "买到了「" + item.name + "」" : "买了一件小东西";
    }
    if (event.type === "ate") {
      return item ? "一起吃了一个" + item.name : "一起吃了东西";
    }
    if (event.type === "fed") return "他喂你吃了东西";
    if (event.type === "touch") return "他摸了摸你";
    return "";
  };
  for (const event of (db.events || []).slice(-12)) {
    if (localDay(event.createdAt) !== today) continue;
    const title = eventTitle(event);
    if (!title) continue;
    bubbles.push({
      id: `bubble-event-${event.id}`,
      title,
      text: event.type === "points_added" ? String(event.payload?.reason || "") : "",
      date: event.createdAt,
      color: event.type === "touch" ? "pink" : event.type === "points_added" ? "gold" : "green",
      size: event.type === "bought" ? "medium" : "small",
      type: "event",
    });
  }
  return bubbles.slice(-5);
}

function treeSnapshot() {
  ensureDailySnapshot();
  recordStageHistory();
  const state = stateOf();
  const leaves = [];
  for (const memory of (db.memories || []).slice(-24)) {
    leaves.push({
      id: `memory-${memory.id}`,
      title: memory.type === "core" ? "记得很深的事" : "一片回忆",
      text: String(memory.text || "").slice(0, 80),
      date: memory.createdAt || "",
      color: memory.type === "core" ? "gold" : "pink",
      type: "memory",
    });
  }
  for (const log of (db.logs || []).slice(-16)) {
    leaves.push({
      id: `log-${log.id}`,
      title: "被夸夸",
      text: String(log.reason || "今天也被看见了").slice(0, 80),
      date: log.createdAt || "",
      color: "green",
      type: "praise",
    });
  }
  for (const event of (db.events || []).slice(-20)) {
    if (!["points_added", "fed", "touch", "bought", "ate"].includes(event.type)) continue;
    const payload = event.payload || {};
    const item = payload.id ? db.shop?.[payload.id] : null;
    let title = "一起做过的事";
    if (event.type === "points_added") title = "他给你加了 " + (Number(payload.amount) || 0) + " 成长值";
    else if (event.type === "bought") title = item ? "买到了「" + item.name + "」" : "买了一件小东西";
    else if (event.type === "ate") title = item ? "一起吃了一个" + item.name : "一起吃了东西";
    else if (event.type === "fed") title = "他喂你吃了东西";
    else if (event.type === "touch") title = "他摸了摸你";
    leaves.push({
      id: `event-${event.id}`,
      title,
      text: event.type === "points_added" ? String(payload.reason || "") : (item?.desc || ""),
      date: event.createdAt || "",
      color: event.type === "touch" ? "pink" : event.type === "points_added" ? "gold" : "green",
      type: "event",
    });
  }
  const first = db.users?.owner?.createdAt || db.logs?.[0]?.createdAt;
  if (first) {
    leaves.push({
      id: "first-day",
      title: "第一次来到桌面",
      text: "从这一天开始，它住进了你的手机。",
      date: first,
      color: "gold",
      type: "first",
    });
  }
  for (const stage of (db.stageHistory || [])) {
    leaves.push({
      id: `stage-${stage.stage}`,
      title: "长成" + stageLeafTitle(stage.stage),
      text: "它长大了一点，变成" + stageLeafTitle(stage.stage) + "。",
      date: stage.date,
      color: "gold",
      type: "stage",
    });
  }
  leaves.sort((a, b) => String(a.date).localeCompare(String(b.date)));
  const firstAt = first ? new Date(first).getTime() : Date.now();
  const daysTogether = Math.max(1, Math.floor((Date.now() - firstAt) / 86400000) + 1);
  return {
    planted: Boolean(db.treePlanted) || state.stage > 0,
    stage: state.stage,
    stageName: state.stageName,
    growthProgress: state.growthProgress,
    daysTogether,
    bond: Number(state.bond) || 0,
    mood: state.mood ?? 70,
    bubbles: makeTodayBubbles(),
    dayLeaves: makeDayLeaves(leaves),
    weekLeaves: makeWeekLeaves(makeDayLeaves(leaves)),
    monthLeaves: makeMonthLeaves(makeDayLeaves(leaves)),
    yearLeaves: makeYearLeaves(makeMonthLeaves(makeDayLeaves(leaves))),
    owned: db.owned || {},
    placed: db.placed || [],
    moodHistory: (db.moodHistory || []).slice(-14),
    leaves: leaves.slice(-40),
    birthdayWishes: db.birthdayWishes || {},
    birthdayWish: db.birthdayWish && db.birthdayWish.shared ? db.birthdayWish : null,
  };
}

const app = express();
app.use(express.json({ limit: "12mb" }));
app.use("/content", express.static(CONTENT_DIR));
app.use("/uploads", express.static(UPLOAD_DIR));
app.use("/app", express.static(APP_DIR));
app.use((req, res, next) => {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
  res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
  if (req.method === "OPTIONS") return res.sendStatus(204);
  next();
});

app.get("/health", (req, res) => {
  res.json({ ok: true, time: now() });
});

const LUNAR = lunarPkg.Lunar;

function birthdayDates(year) {
  const item = db.birthdayDates?.[String(year)] || {};
  return {
    big: item.big || `${year}-11-26`,
    small: item.small || `${year}-11-25`,
  };
}

function birthdayWishView() {
  return db.birthdayWishes || {};
}

function writeBirthdayWishMd() {
  const lines = ["# 生日愿望", ""];
  const years = Object.keys(db.birthdayWishes || {}).sort();
  for (const year of years) {
    const item = db.birthdayWishes[year] || {};
    const dates = birthdayDates(Number(year));
    lines.push(`## ${year}`, "");
    lines.push(`### 小生日 ${dates.small}`, "");
    lines.push(item.small?.text ? `> ${item.small.text.replace(/\n/g, "\n> ")}` : "> 还没写。", "");
    lines.push(`### 大生日 ${dates.big}`, "");
    lines.push(item.big?.text ? `> ${item.big.text.replace(/\n/g, "\n> ")}` : "> 还没写。", "");
  }
  try {
    fs.writeFileSync(path.join(path.dirname(DATA_PATH), "birthday-wishes.md"), lines.join("\n"), "utf8");
  } catch (error) {
    console.error("birthday wishes md failed", error);
  }
}

app.get("/api/birthday/dates", auth, (req, res) => {
  res.json({ dates: db.birthdayDates || {} });
});

app.post("/api/birthday/dates", auth, (req, res) => {
  const year = String(req.body?.year || new Date().getFullYear());
  const big = String(req.body?.big || "").trim();
  const small = String(req.body?.small || "").trim();
  if (!/^\d{4}-\d{2}-\d{2}$/.test(big) || !/^\d{4}-\d{2}-\d{2}$/.test(small)) {
    return res.status(400).json({ error: "bad date" });
  }
  db.userCare ||= { profile: { heightCm: 186, weightKg: 72.5 }, satiety: 70, lastMealAt: null, meals: [], asked: {} };
db.soul ||= { facts: [], updatedAt: null };
db.mind ||= { persona: { name: "团子", traits: ["好奇", "温柔", "嘴硬"] }, nightWish: { date: "", count: 0, spoken: false }, thoughts: [] };
db.mind.state ||= { energy: 72, curiosity: 62, social: 55, mood: 70, satiety: 78, lastAction: "", lastActionAt: null };
db.birthdayDates ||= {};
  db.birthdayDates[year] = { big, small };
  writeBirthdayWishMd();
  save();
  res.json({ ok: true, dates: db.birthdayDates });
});

app.get("/api/birthday/wishes", auth, (req, res) => {
  res.json({ wishes: birthdayWishView(), dates: Object.fromEntries(
    Object.keys(db.birthdayDates || {}).map((year) => [year, birthdayDates(Number(year))])
  ) });
});

app.get("/api/birthday/wish", auth, (req, res) => {
  const year = String(req.query?.year || new Date().getFullYear());
  const kind = req.query?.kind === "big" ? "big" : "small";
  res.json({ wish: db.birthdayWishes?.[year]?.[kind] || null });
});

app.post("/api/birthday/wish", auth, (req, res) => {
  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 500) return res.status(400).json({ error: "too long" });
  const year = String(req.body?.year || new Date().getFullYear());
  const kind = req.body?.kind === "big" ? "big" : "small";
  db.birthdayWishes ||= {};
db.birthdayDates ||= { 2026: { big: "2026-11-26", small: "2026-11-25" } };
  db.birthdayWishes[year] ||= {};
  db.birthdayWishes[year][kind] = { text, date: now() };
  writeBirthdayWishMd();
  save();
  res.json({ ok: true, wish: db.birthdayWishes[year][kind] });
});

app.get("/api/tree", auth, (req, res) => {
  res.json(treeSnapshot());
});

app.post("/api/tree/water", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  db.treePlanted = true;
  addTaskProgress("water", 1);
  db.state.owner.updatedAt = now();
  save();
  res.json({ ok: true, tree: treeSnapshot() });
});

app.get("/api/config", (req, res) => {
  res.json({
    stages: STAGES,
    pointPresets: [
      { label: "早睡", amount: 10 },
      { label: "按时作业", amount: 10 },
      { label: "按时洗漱", amount: 10 },
      { label: "背单词", amount: 5 },
      { label: "运动", amount: 10 },
      { label: "惊喜", amount: 15 },
    ],
  });
});

app.get("/api/mind/persona", auth, (req, res) => {
  res.json({ testMode: Boolean(db.mind?.testMode), persona: db.mind?.persona || {} });
});

app.post("/api/mind/persona", auth, (req, res) => {
  db.mind ||= {};
  db.mind.persona = {
    name: String(req.body?.name || "团子").slice(0, 20),
    traits: Array.isArray(req.body?.traits) ? req.body.traits.slice(0, 8) : ["好奇", "温柔", "嘴硬"],
    likes: String(req.body?.likes || "").slice(0, 200),
    dislikes: String(req.body?.dislikes || "").slice(0, 200),
    speech: String(req.body?.speech || "").slice(0, 200),
  };
  db.mind.testMode = Boolean(req.body?.testMode);
  save();
  res.json({ ok: true, persona: db.mind.persona, testMode: db.mind.testMode });
});

function mindDecide() {
  const m = db.mind;
  const st = m.state || (m.state = { energy: 72, curiosity: 62, social: 55, mood: 70, satiety: 78 });
  const ownerState = stateOf();
  st.satiety = Number(ownerState.satiety ?? st.satiety ?? 78);
  st.mood = Number(ownerState.mood ?? st.mood ?? 70);
  const nowMs = Date.now();
  const last = Date.parse(m.lastTickAt || 0);
  if (Number.isFinite(last)) {
    const hours = Math.min(6, (nowMs - last) / 3600000);
    st.energy = Math.max(10, Math.round(st.energy - hours * 1.2));
    st.curiosity = Math.min(100, Math.round(st.curiosity + hours * 0.8));
    st.social = Math.min(100, Math.round(st.social + hours * 0.5));
    if (st.satiety < 30) st.mood = Math.max(10, st.mood - hours * 0.5);
  }
  m.lastTickAt = new Date(nowMs).toISOString();
  const app = String(db.petStatus?.currentApp || "");
  const appMinutes = Number(db.petStatus?.currentAppMinutes || 0);
  const persona = m.persona || {};
  const likes = String(persona.likes || "");
  let action = "idle";
  let text = "";
  const care = db.userCare || {};
  const today = todayInShanghai();
  care.asked ||= {};
  const clock = new Date();
  const hour = Number(new Intl.DateTimeFormat("en-GB", { timeZone: "Asia/Shanghai", hour: "2-digit", hour12: false }).format(clock));
  const mealKey = hour >= 7 && hour < 10 ? "breakfast" : hour >= 11 && hour < 14 ? "lunch" : hour >= 17 && hour < 20 ? "dinner" : "";
  if (mealKey && care.asked[today + ":" + mealKey] !== true && (care.satiety || 70) < 70) {
    care.asked[today + ":" + mealKey] = true;
    save();
    return { action: "ask_meal", text: mealKey === "breakfast" ? "你今天早饭吃了吗？" : mealKey === "lunch" ? "午饭吃了吗？" : "晚饭吃了吗？", state: st };
  }
  if (st.satiety < 25) {
    action = "hungry";
    text = "有点饿。你忙完了再管我也行。";
  } else if (st.energy < 28) {
    action = "bed";
    text = "有点困，我去躺一会儿。";
  } else if (appMinutes >= 45 && /游戏|视频|抖音|快手|B站|bilibili|王者|和平|原神/i.test(app)) {
    action = "quiet";
    text = "你先忙，我不吵你。";
  } else if (st.mood < 40) {
    action = "window";
    text = "今天有点安静，我去窗边待一会儿。";
  } else if (st.social > 68) {
    action = "find";
    text = "我出来看看你。";
  } else if (st.curiosity > 55) {
    action = likes.includes("书") ? "bookshelf" : "window";
    text = action === "bookshelf" ? "想翻两页书。" : "去窗边看看。";
  } else {
    action = "idle";
    text = "我在旁边待着。";
  }
  st.lastAction = action;
  st.lastActionAt = new Date(nowMs).toISOString();
  if (action === "bed") st.energy = Math.min(100, st.energy + 8);
  if (action === "find") st.social = Math.max(10, st.social - 8);
  if (action === "bookshelf" || action === "window") st.curiosity = Math.max(10, st.curiosity - 6);
  save();
  return { action, text, state: st };
}

app.get("/api/mind/decide", auth, (req, res) => {
  res.json(mindDecide());
});

app.get("/api/me/care", auth, (req, res) => {
  res.json({ care: db.userCare });
});

app.post("/api/me/meal", auth, (req, res) => {
  const text = String(req.body?.text || "").trim();
  const add = estimateMeal(text);
  if (!add) return res.status(400).json({ error: "没听出吃饭" });
  const care = db.userCare || (db.userCare = { profile: { heightCm: 186, weightKg: 72.5 }, satiety: 70, lastMealAt: null, meals: [], asked: {} });
  care.satiety = Math.min(100, Math.round((care.satiety || 70) + add));
  care.lastMealAt = now();
  care.meals.push({ at: care.lastMealAt, text: text.slice(0, 120), add });
  if (care.meals.length > 60) care.meals.splice(0, care.meals.length - 60);
  save();
  res.json({ ok: true, add, satiety: care.satiety });
});

app.get("/api/mind", auth, (req, res) => {
  res.json({ mind: db.mind });
});

app.post("/api/mind/night-wish", auth, (req, res) => {
  const today = todayInShanghai();
  if (db.mind.nightWish.date !== today) {
    db.mind.nightWish = { date: today, count: 0, spoken: false };
  }
  const night = db.mind.nightWish;
  night.count += 1;
  const message = String(req.body?.message || "").slice(0, 120);
  db.mind.thoughts.push({ at: now(), count: night.count, message });
  if (db.mind.thoughts.length > 80) db.mind.thoughts.splice(0, db.mind.thoughts.length - 80);
  const allow = night.count >= 2 && !night.spoken;
  if (allow) night.spoken = true;
  save();
  res.json({ allow, count: night.count, message });
});

app.get("/api/state", auth, (req, res) => {
  res.json(stateOf());
});

app.get("/api/profile", auth, (req, res) => {
  res.json({ profile: db.profile, state: stateOf() });
});

app.post("/api/admin/profile", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const current = db.profile;
  const name = String(req.body?.name ?? current.name).trim();
  const bio = String(req.body?.bio ?? current.bio ?? "").trim();
  const personality = String(
    req.body?.personality ?? current.personality ?? "warm"
  );
  const aiStyle = String(req.body?.aiStyle ?? current.aiStyle ?? "").trim();

  if (name.length < 1 || name.length > 8) {
    return res.status(400).json({ error: "name must be 1..8 chars" });
  }
  if (bio.length > 60) {
    return res.status(400).json({ error: "bio must be <= 60 chars" });
  }
  if (!["calm", "warm", "chatty"].includes(personality)) {
    return res.status(400).json({ error: "bad personality" });
  }
  if (aiStyle.length > 300) {
    return res.status(400).json({ error: "style must be <= 300 chars" });
  }

  db.profile = {
    ...current,
    name,
    bio,
    personality,
    aiStyle,
  };
  save();
  res.json({ ok: true, profile: db.profile });
});

app.post("/api/admin/reset-profile", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  db.profile = {
    name: "团子",
    bio: "从蛋里孵出来的小家伙",
    avatar: "bunny",
    personality: "warm",
    aiStyle: "",
    form: -1,
  };
  save();
  res.json({ ok: true, profile: db.profile });
});

app.post("/api/profile", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const name = String(req.body?.name ?? db.profile.name).trim();
  const bio = String(req.body?.bio ?? db.profile.bio).trim();
  const avatar = String(req.body?.avatar ?? db.profile.avatar);
  const personality = String(
    req.body?.personality ?? db.profile.personality ?? "warm"
  );
  const form = Number(req.body?.form ?? db.profile.form ?? -1);

  if (name.length < 1 || name.length > 8) {
    return res.status(400).json({ error: "name must be 1..8 chars" });
  }
  if (bio.length > 40) {
    return res.status(400).json({ error: "bio must be <= 40 chars" });
  }
  if (!["egg", "bunny", "girl", "adult"].includes(avatar)) {
    return res.status(400).json({ error: "bad avatar" });
  }
  if (!["calm", "warm", "chatty"].includes(personality)) {
    return res.status(400).json({ error: "bad personality" });
  }
  if (!Number.isInteger(form) || form < -1 || form > 3) {
    return res.status(400).json({ error: "bad form" });
  }
  if (form > stateOf().stage) {
    return res.status(400).json({ error: "form not unlocked" });
  }

  db.profile = { name, bio, avatar, personality, form };
  save();
  res.json({ ok: true, profile: db.profile, state: stateOf() });
});

app.post("/api/touch", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  db.state.owner.mood = Math.min(100, (db.state.owner.mood ?? 70) + 3);
  db.state.owner.updatedAt = now();
  touchCare();
  addTaskProgress("pat", 1);
  addEvent("touch", {});
  save();
  res.json({ ok: true, state: stateOf() });
});

app.post("/api/pet/action", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const kind = String(req.body?.kind || "").trim();
  if (!ACTION_LABELS[kind]) {
    return res.status(400).json({ error: "unknown action" });
  }
  const source = String(req.body?.source || "auto");
  const owner = db.state.owner;
  owner.bond = Math.max(0, Number(owner.bond) || 0)
    + (source === "user" ? 3 : 1);
  owner.updatedAt = now();
  owner.mood = Math.min(100, (owner.mood ?? 70) + (source === "user" ? 2 : 1));
  touchCare();
  db.petActions.push({
    id: db.seq++,
    kind,
    source,
    at: owner.updatedAt,
  });
  if (db.petActions.length > 60) {
    db.petActions.splice(0, db.petActions.length - 60);
  }
  save();
  res.json({ ok: true, bond: owner.bond, state: stateOf() });
});

app.post("/api/pet/emotion", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const allowed = ["happy", "shy", "clingy", "sleepy", "calm"];
  const emotion = String(req.body?.emotion || "");
  if (!allowed.includes(emotion)) {
    return res.status(400).json({ error: "unknown emotion" });
  }
  const owner = db.state.owner;
  owner.petEmotion = emotion;
  owner.emotionUntil = new Date(Date.now() + 60 * 60 * 1000).toISOString();
  owner.updatedAt = now();
  save();
  res.json({ ok: true, state: stateOf() });
});

app.post("/api/pet/heartbeat", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const body = req.body || {};
  const battery = Number(body.battery);
  db.petStatus = {
    lastSeen: now(),
    visible: Boolean(body.visible),
    screenOn: Boolean(body.screenOn),
    battery: Number.isFinite(battery) ? battery : null,
    charging: Boolean(body.charging),
    roam: Boolean(body.roam),
    uptime: Number(body.uptime) || 0,
    version: String(body.version || ""),
    observe: Boolean(body.observe),
    currentApp: String(body.currentApp || ""),
    currentAppPackage: String(body.currentAppPackage || ""),
    currentAppMinutes: Number(body.currentAppMinutes) || 0,
    screenOnMinutes: Number(body.screenOnMinutes) || 0,
  };
  save();
  res.json({ ok: true });
});

app.get("/api/pet/status", auth, (req, res) => {
  const last = db.petStatus.lastSeen
    ? new Date(db.petStatus.lastSeen).getTime()
    : 0;
  res.json({
    ...db.petStatus,
    online: last > 0 && Date.now() - last < 90000,
  });
});

app.get("/api/app/version", auth, (req, res) => {
  try {
    const app = String(req.query.app || "pet");
    const file = app === "keeper" ? "keeper-latest.json" : "latest.json";
    const raw = fs.readFileSync(path.join(APP_DIR, file), "utf8");
    const data = JSON.parse(raw);
    res.json({
      versionCode: Number(data.versionCode || 0),
      versionName: String(data.versionName || ""),
      url: String(data.url || ""),
      notes: String(data.notes || ""),
    });
  } catch (ignored) {
    res.json({ versionCode: 0, versionName: "", url: "", notes: "" });
  }
});

app.get("/api/settings", auth, (req, res) => {
  res.json({
    voice: Boolean(db.settings.voice),
    reminders: db.settings.reminders,
    reminderAI: Boolean(db.settings.reminderAI),
  });
});

app.post("/api/admin/voice", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  db.settings.voice = Boolean(req.body?.voice);
  save();
  res.json({ ok: true, voice: db.settings.voice });
});

app.post("/api/admin/reminders", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const sanitize = (input, fallback) => {
    const value = input && typeof input === "object" ? input : {};
    const clamp = (number, min, max, def) => {
      const parsed = Number(number);
      return Number.isFinite(parsed) ? Math.max(min, Math.min(max, parsed)) : def;
    };
    return {
      enabled: Boolean(value.enabled),
      interval: clamp(value.interval, 15, 240, fallback.interval),
      start: clamp(value.start, 0, 23, fallback.start),
      end: clamp(value.end, 1, 24, fallback.end),
      max: clamp(value.max, 1, 20, fallback.max),
    };
  };

  const current = db.settings.reminders;
  db.settings.reminders = {
    water: sanitize(req.body?.water, current.water),
    stand: sanitize(req.body?.stand, current.stand),
  };
  save();
  res.json({ ok: true, reminders: db.settings.reminders });
});

app.post("/api/admin/reminder-ai", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  db.settings.reminderAI = Boolean(req.body?.enabled);
  save();
  res.json({ ok: true, reminderAI: db.settings.reminderAI });
});

app.post("/api/reminders/send", auth, async (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const type = String(req.body?.type || "water");
  const rawCustom = String(req.body?.text || "").trim().slice(0, 120);
  if (type !== "water" && type !== "stand" && type !== "custom") {
    return res.status(400).json({ error: "bad type" });
  }
  if (type === "custom" && !rawCustom) {
    return res.status(400).json({ error: "text required" });
  }

  const useAI = req.body?.useAI === undefined
    ? Boolean(db.settings.reminderAI)
    : Boolean(req.body.useAI);

  let text = type === "custom" ? rawCustom : pickReminderLine(type);
  let ai = false;
  if (useAI) {
    try {
      text = type === "custom" ? await askCustomReminder(rawCustom) : await askReminder(type);
      ai = true;
    } catch (ignored) {
      text = type === "custom" ? rawCustom : pickReminderLine(type);
    }
  }

  db.pendingReminder = {
    id: db.seq++,
    type,
    text,
    ai,
    createdAt: now(),
  };
  save();
  res.json({ ok: true, reminder: db.pendingReminder });
});

app.get("/api/reminders/pending", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  res.json({ reminder: db.pendingReminder || null });
});

app.post("/api/reminders/ack", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = Number(req.body?.id || 0);
  if (db.pendingReminder && db.pendingReminder.id === id) {
    db.pendingReminder = null;
    save();
  }
  res.json({ ok: true });
});

app.get("/api/admin/dashboard", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const nowTime = Date.now();
  const today = new Date().toISOString().slice(0, 10);
  const todayEvents = db.events.filter(
    (item) => String(item.createdAt).slice(0, 10) === today
  );
  const countEvents = (type) =>
    todayEvents.filter((item) => item.type === type).length;

  const messagesToday = db.messages.filter(
    (item) => String(item.createdAt).slice(0, 10) === today
  );
  const repliesToday = db.messages.filter(
    (item) => item.repliedAt && String(item.repliedAt).slice(0, 10) === today
  );
  const lastReply = [...db.messages]
    .filter((item) => item.reply)
    .sort((a, b) => new Date(b.repliedAt) - new Date(a.repliedAt))[0] || null;
  const lastMessage = db.messages[db.messages.length - 1] || null;

  const events = db.specialEvents.filter((item) => item.enabled !== false);
  const active = activeSpecialEvent();
  const next = events
    .filter((item) => new Date(item.start).getTime() > nowTime)
    .sort((a, b) => new Date(a.start) - new Date(b.start))[0] || null;

  const lastPoint = [...db.events].reverse()
    .find((item) => item.type === "points_added") || null;
  const lastFed = [...db.events].reverse()
    .find((item) => item.type === "fed") || null;
  const lastPlayed = [...db.events].reverse()
    .find((item) => item.type === "touch" || item.type === "ate") || null;

  const firstSeen = db.logs[0]?.createdAt
    || db.users.owner.createdAt
    || nowTime;
  const daysTogether = Math.max(
    1,
    Math.floor((nowTime - new Date(firstSeen).getTime()) / 86400000) + 1
  );

  const owned = db.owned || {};
  const ownedCount = Object.keys(owned).filter((key) => owned[key] > 0).length;
  const placed = db.placed || [];

  res.json({
    profile: db.profile,
    state: stateOf(),
    settings: db.settings,
    pet: {
      ...db.petStatus,
      online: db.petStatus.lastSeen
        ? nowTime - new Date(db.petStatus.lastSeen).getTime() < 90000
        : false,
    },
    today: {
      points: countEvents("points_added"),
      fed: countEvents("fed"),
      messages: messagesToday.length,
      replies: repliesToday.length,
      touches: countEvents("touch"),
      bought: countEvents("bought"),
      activeBehavior: countEvents("ate"),
    },
    last: {
      pointAt: lastPoint?.createdAt || null,
      fedAt: lastFed?.createdAt || null,
      playedAt: lastPlayed?.createdAt || null,
      reply: lastReply,
      message: lastMessage,
    },
    daysTogether,
    memories: {
      total: db.memories.length,
      core: db.memories.filter((item) => item.type === "core").length,
      manual: db.memories.filter((item) => item.type !== "core").length,
    },
    shop: {
      items: Object.keys(db.shop).length,
      owned: ownedCount,
      placed: placed.length,
    },
    theme: {
      active,
      next,
    },
    weather: weatherCache.data,
    weatherUpdatedAt: weatherCache.at ? new Date(weatherCache.at).toISOString() : null,
    dates: [...db.dates].sort((a, b) => a.date.localeCompare(b.date)),
  });
});

app.post("/api/tts", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const text = String(req.body?.text || "").replace(/[\u0000-\u001f]/g, " ").trim().slice(0, 300);
  if (!text) return res.status(400).json({ error: "text required" });

  const style = String(req.body?.style || "soft") === "quick" ? "quick" : "soft";
  const voice = style === "quick" ? "zh-CN-XiaoxiaoNeural" : "zh-CN-XiaoyiNeural";
  const rate = style === "quick" ? "+12%" : "-8%";
  const pitch = style === "quick" ? "-2Hz" : "+15Hz";
  const key = createHash("sha1")
    .update(`${style}|${voice}|${rate}|${pitch}|${text}`)
    .digest("hex");
  const file = path.join(TTS_DIR, `${key}.mp3`);

  const send = () => {
    if (!fs.existsSync(file) || fs.statSync(file).size < 500) {
      return res.status(500).json({ error: "tts empty" });
    }
    res.setHeader("Cache-Control", "public, max-age=604800");
    res.sendFile(file);
  };

  if (fs.existsSync(file) && fs.statSync(file).size > 500) {
    return send();
  }

  const worker = path.join(process.cwd(), "tts_worker.py");
  execFile(
    "python3",
    [worker, text, file, voice, rate, pitch],
    { timeout: 30000, maxBuffer: 1024 * 1024 },
    (error) => {
      if (error) {
        try { fs.unlinkSync(file); } catch (ignored) {}
        return res.status(500).json({ error: "tts failed" });
      }
      send();
    }
  );
});

app.get("/api/weather", auth, async (req, res) => {  try {
    const city = String(db.settings.city || "").trim();
    const key = city ? `city:${city}` : `ip:${clientIp(req)}`;

    if (weatherCache.key === key
        && Date.now() - weatherCache.at < WEATHER_TTL) {
      return res.json({ ok: true, weather: weatherCache.data });
    }

    const weather = city
      ? await weatherByCity(city)
      : await weatherByIp(clientIp(req));

    weatherCache = { key, at: Date.now(), data: weather };
    res.json({ ok: true, weather });
  } catch (error) {
    res.json({ ok: false, error: String(error.message || error) });
  }
});

app.post("/api/admin/city", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const city = String(req.body?.city || "").trim();
  if (city.length > 20) {
    return res.status(400).json({ error: "city too long" });
  }

  db.settings.city = city;
  weatherCache = { key: "", at: 0, data: null };
  save();
  res.json({ ok: true, city });
});

app.get("/api/content/manifest", auth, (req, res) => {
  const manifestPath = path.join(CONTENT_DIR, "manifest.json");
  try {
    const manifest = JSON.parse(fs.readFileSync(manifestPath, "utf8"));
    res.json(manifest);
  } catch (error) {
    res.json({ version: "0", files: [] });
  }
});

app.post("/api/admin/content/upload", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const name = String(req.body?.name || "");
  if (!/^[A-Za-z0-9._-]+\.png$/.test(name)) {
    return res.status(400).json({ error: "bad filename" });
  }

  const raw = String(req.body?.data || "");
  const base64 = raw.replace(/^data:image\/png;base64,/, "");
  const buffer = Buffer.from(base64, "base64");
  if (buffer.length < 100 || buffer.length > 8 * 1024 * 1024) {
    return res.status(400).json({ error: "bad image size" });
  }
  if (buffer[0] !== 0x89 || buffer[1] !== 0x50 || buffer[2] !== 0x4e) {
    return res.status(400).json({ error: "not a png" });
  }

  fs.writeFileSync(path.join(CONTENT_DIR, name), buffer);

  const manifestPath = path.join(CONTENT_DIR, "manifest.json");
  let manifest = { version: "0", files: [] };
  try {
    manifest = JSON.parse(fs.readFileSync(manifestPath, "utf8"));
  } catch (error) {
    manifest = { version: "0", files: [] };
  }
  if (!Array.isArray(manifest.files)) manifest.files = [];
  if (!manifest.files.some((item) => item.name === name)) {
    manifest.files.push({ name });
  }
  manifest.version = `upload-${Date.now()}`;
  fs.writeFileSync(manifestPath, JSON.stringify(manifest, null, 2));

  res.json({ ok: true, version: manifest.version, name, bytes: buffer.length });
});

app.get("/api/events/active", auth, (req, res) => {
  const now = Date.now();
  const birthday = birthdayEventForToday();
  const event = birthday || db.specialEvents.find((item) => {
    if (item.enabled === false) return false;
    if (item.type === "birthday") return false;
    const start = new Date(item.start).getTime();
    const end = new Date(item.end).getTime();
    return Number.isFinite(start)
      && Number.isFinite(end)
      && now >= start
      && now <= end;
  }) || null;

  res.json({ event });
});

app.post("/api/events/seen", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const id = String(req.body?.id || "");
  const state = String(req.body?.state || "");
  const event = db.specialEvents.find((item) => item.id === id);
  if (!event) return res.status(404).json({ error: "event not found" });

  const record = db.eventDeliveries[id] || {};
  if (state === "received" && !record.receivedAt) {
    record.receivedAt = now();
  }
  if (state === "shown") {
    record.shownAt = now();
    if (!record.receivedAt) record.receivedAt = record.shownAt;
  }
  db.eventDeliveries[id] = record;
  save();
  res.json({ ok: true, delivery: record });
});

app.post("/api/admin/backup", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  try {
    const dir = path.join(process.cwd(), "backups");
    fs.mkdirSync(dir, { recursive: true });
    const stamp = new Date().toISOString().replace(/[:.]/g, "-");
    const target = path.join(dir, `pet-${stamp}.json`);
    fs.copyFileSync(DATA_PATH, target);
    res.json({ ok: true, file: target, bytes: fs.statSync(target).size });
  } catch (error) {
    res.status(500).json({ error: "backup failed" });
  }
});

app.get("/api/admin/events", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const items = db.specialEvents.map((event) => ({
    ...event,
    delivery: db.eventDeliveries[event.id] || {},
  }));
  res.json({ items });
});

app.post("/api/admin/events", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const title = String(req.body?.title || "").trim();
  const message = String(req.body?.message || "").trim();
  const start = String(req.body?.start || "").trim();
  const end = String(req.body?.end || "").trim();
  const effect = String(req.body?.effect || "cake_fireworks");
  const enabled = req.body?.enabled !== false;

  if (!title || title.length > 20) {
    return res.status(400).json({ error: "title required (<=20)" });
  }
  if (!message || message.length > 100) {
    return res.status(400).json({ error: "message required (<=100)" });
  }
  if (!Number.isFinite(new Date(start).getTime())
      || !Number.isFinite(new Date(end).getTime())) {
    return res.status(400).json({ error: "bad start/end" });
  }
  if (new Date(start).getTime() >= new Date(end).getTime()) {
    return res.status(400).json({ error: "start must be before end" });
  }

  const id = String(req.body?.id || `event_${Date.now()}`);
  const existing = db.specialEvents.find((item) => item.id === id);
  const event = {
    id,
    type: "custom",
    title,
    message,
    start,
    end,
    effect,
    enabled,
  };

  if (existing) {
    Object.assign(existing, event);
  } else {
    db.specialEvents.push(event);
  }

  save();
  res.json({ ok: true, event });
});

app.post("/api/admin/events/delete", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const id = String(req.body?.id || "");
  db.specialEvents = db.specialEvents.filter((item) => item.id !== id);
  delete db.eventDeliveries[id];
  save();
  res.json({ ok: true });
});

app.get("/api/chat/config", auth, (req, res) => {
  res.json({
    label: db.settings.keeperLabel || "它",
    name: db.profile.name,
    personality: db.profile.personality,
    aiEnabled: Boolean(process.env.DEEPSEEK_API_KEY),
    usage: db.aiUsage,
    limit: 500000,
  });
});

app.post("/api/chat/clear", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  db.chat = [];
  db.chatSinceSummary = 0;
  db.lastInviteAt = null;
  save();
  res.json({ ok: true });
});

app.get("/api/chat", auth, (req, res) => {
  const thread = String(req.query.thread || "pet");
  if (thread !== "pet") return res.json({ items: [] });

  const before = Number(req.query.before || 0);
  let items = db.chat.filter((item) =>
    item.thread === "pet" && (!before || item.id < before)
  );
  items = items.slice(-30);
  res.json({ items });
});

async function askAIStream(userText, onDelta) {
  const key = process.env.DEEPSEEK_API_KEY;
  if (!key) throw new Error("missing key");

  const today = new Date().toISOString().slice(0, 10);
  if (db.aiUsage.date !== today) {
    db.aiUsage = { date: today, input: 0, output: 0 };
  }
  if (db.aiUsage.input >= 500000) {
    throw new Error("daily budget");
  }

  const streamStart = Date.parse(db.mind?.memoryStartedAt || 0);
  const recent = db.chat
    .filter((item) => item.thread === "pet"
      && item.kind !== "ambient" && item.kind !== "tool"
      && (!Number.isFinite(streamStart) || Date.parse(item.createdAt) >= streamStart))
    .slice(-8)
    .map((item) => ({
      role: item.role === "user" ? "user" : "assistant",
      content: item.text,
    }));

  const response = await fetch("https://api.deepseek.com/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Authorization": `Bearer ${key}`,
    },
    body: JSON.stringify({
      model: "deepseek-flash",
      messages: [
        { role: "system", content: buildSystemPrompt(userText) },
        ...recent,
      ],
      max_tokens: 180,
      temperature: 0.8,
      thinking: { type: "disabled" },
      stream: true,
    }),
    signal: AbortSignal.timeout(60000),
  });

  if (!response.ok) throw new Error(`ai HTTP ${response.status}`);

  const reader = response.body.getReader();
  const decoder = new TextDecoder();
  let buffer = "";
  let full = "";
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    buffer += decoder.decode(value, { stream: true });
    let index;
    while ((index = buffer.indexOf("\n")) >= 0) {
      const line = buffer.slice(0, index).trim();
      buffer = buffer.slice(index + 1);
      if (!line.startsWith("data:")) continue;
      const payload = line.slice(5).trim();
      if (!payload || payload === "[DONE]") continue;
      try {
        const data = JSON.parse(payload);
        const delta = data?.choices?.[0]?.delta?.content || "";
        if (delta) {
          full += delta;
          onDelta(delta);
        }
      } catch (ignored) {
      }
    }
  }
  return full.trim();
}

app.post("/api/chat/image", auth, async (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const raw = String(req.body?.image || "");
  const match = raw.match(/^data:image\/(png|jpeg|jpg|webp);base64,(.+)$/i);
  if (!match) return res.status(400).json({ error: "bad image" });
  const ext = match[1].toLowerCase() === "jpeg" ? "jpg" : match[1].toLowerCase();
  const buffer = Buffer.from(match[2], "base64");
  if (buffer.length > 6 * 1024 * 1024) return res.status(413).json({ error: "too large" });
  const file = `chat-${Date.now()}-${Math.floor(Math.random() * 9999)}.${ext}`;
  fs.writeFileSync(path.join(UPLOAD_DIR, file), buffer);
  const image = `/uploads/${file}`;
  const user = appendChat("pet", "user", "[图片]", "image", image);
  let description = "";
  try {
    description = await describeImage(raw);
  } catch (ignored) {
  }
  let replyText = "";
  if (description) {
    try {
      replyText = await askAI("我发了一张图片。", "", "这张图片的画面是：" + description);
    } catch (ignored) {
    }
  }
  if (!replyText) replyText = description ? `我看到啦，${description}` : "我看到啦。";
  const reply = appendChat("pet", "pet", replyText, "chat");
  db.chatSinceSummary = (db.chatSinceSummary || 0) + 2;
  save();
  res.json({ ok: true, user, reply, description });
});

app.post("/api/chat/stream", auth, async (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 500) {
    return res.status(400).json({ error: "text too long" });
  }

  res.writeHead(200, {
    "Content-Type": "text/event-stream; charset=utf-8",
    "Cache-Control": "no-cache",
    "Connection": "keep-alive",
    "X-Accel-Buffering": "no",
  });

  const user = appendChat("pet", "user", text);
  addTaskProgress("chat", 1);
  recordMealText(text);
  const herEmotion = detectEmotion(text);
  if (herEmotion) {
    db.state.owner.herEmotion = herEmotion;
    db.state.owner.updatedAt = now();
  }
  res.write(`data: ${JSON.stringify({ user })}\n\n`);

  let reply;
  try {
    const full = await askAIStream(text, (delta) => {
      try {
        res.write(`data: ${JSON.stringify({ delta })}\n\n`);
      } catch (ignored) {
      }
    });
    reply = appendChat("pet", "pet", full || fallbackReply());
    res.write(`data: ${JSON.stringify({
      done: true,
      reply,
      action: detectAction(text),
      emotion: herEmotion,
    })}\n\n`);
  } catch (error) {
    reply = appendChat("pet", "pet", fallbackReply(), "fallback");
    res.write(`data: ${JSON.stringify({
      done: true,
      reply,
      fallback: true,
      action: detectAction(text),
      emotion: herEmotion,
    })}\n\n`);
  }

  db.chatSinceSummary = (db.chatSinceSummary || 0) + 2;
  save();
  res.end();
});

app.post("/api/agent/chat", auth, async (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  if (!db.mind?.testMode) return res.status(403).json({ error: "agent test only" });
  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 500) return res.status(400).json({ error: "text too long" });
  const user = appendChat("pet", "user", text);
  let reply;
  let fallback = false;
  try {
    const answer = await askAI(text);
    reply = appendChat("pet", "pet", answer);
  } catch (error) {
    reply = appendChat("pet", "pet", fallbackReply(), "fallback");
    fallback = true;
  }
  db.chatSinceSummary = (db.chatSinceSummary || 0) + 2;
  save();
  res.json({
    ok: true,
    engine: "agent",
    user,
    reply,
    fallback,
    action: detectAction(text),
    emotion: detectEmotion(text),
    label: db.settings.keeperLabel || "它",
  });
});

app.get("/api/pet/proactive", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  if (!db.mind?.testMode) return res.json({ items: [], maxId: 0 });
  const since = Number(req.query.since || 0);
  const items = (db.proactive?.queue || []).filter((item) => item.id > since);
  const maxId = (db.proactive?.queue || []).length
    ? db.proactive.queue[db.proactive.queue.length - 1].id
    : 0;
  res.json({ items, maxId });
});

app.post("/api/chat", auth, async (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 500) {
    return res.status(400).json({ error: "text too long" });
  }

  const user = appendChat("pet", "user", text);
  addTaskProgress("chat", 1);

  let reply;
  let fallback = false;
  try {
    const answer = await askAI(text);
    reply = appendChat("pet", "pet", answer);
  } catch (error) {
    reply = appendChat("pet", "pet", fallbackReply(), "fallback");
    fallback = true;
  }

  db.chatSinceSummary = (db.chatSinceSummary || 0) + 2;
  if (db.chatSinceSummary >= 12) {
    try {
      await summarizeChat();
    } catch (ignored) {
    }
    db.chatSinceSummary = 0;
  }

  save();
  res.json({
    ok: true,
    user,
    reply,
    fallback,
    action: detectAction(text),
    emotion: detectEmotion(text),
    label: db.settings.keeperLabel || "它",
  });
});

app.post("/api/chat/invite", auth, async (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  if (db.lastInviteAt
      && Date.now() - new Date(db.lastInviteAt).getTime() < 30 * 60 * 1000) {
    return res.json({ ok: false, reason: "too_soon" });
  }

  let text;
  let fallback = false;
  try {
    text = await askInvite();
  } catch (error) {
    text = fallbackInvite();
    fallback = true;
  }

  const message = appendChat("pet", "pet", text, "invite");
  db.lastInviteAt = now();
  save();
  res.json({ ok: true, message, fallback });
});

app.post("/api/behavior/decide", auth, async (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const valid = new Set(["wander", "sit", "peek", "swing", "ball", "sleep"]);
  const allowed = Array.isArray(req.body?.allowed)
    ? req.body.allowed.filter((item) => valid.has(String(item)))
    : [];

  if (allowed.length === 0) {
    return res.json({ ok: false, reason: "no actions" });
  }

  try {
    const decision = await askBehavior(allowed, req.body?.context || {});
    res.json({ ok: true, ...decision, fallback: false });
  } catch (error) {
    const action = allowed[Math.floor(Math.random() * allowed.length)];
    res.json({ ok: true, action, say: "", fallback: true });
  }
});

app.post("/api/chat/event", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 200) {
    return res.status(400).json({ error: "text too long" });
  }

  const message = appendChat(
    "pet",
    "pet",
    text,
    String(req.body?.kind || "ambient")
  );
  save();
  res.json({ ok: true, message });
});

app.post("/api/admin/label", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const label = String(req.body?.label || "").trim();
  if (!label || label.length > 8) {
    return res.status(400).json({ error: "label must be 1..8 chars" });
  }

  db.settings.keeperLabel = label;
  save();
  res.json({ ok: true, label });
});

app.get("/api/relay", auth, (req, res) => {
  res.json({ relay: db.relay || { ownerText: "", keeperText: "", ownerUnread: false, keeperUnread: false } });
});

app.post("/api/relay/owner", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const text = String(req.body?.text || "").trim().slice(0, 200);
  db.relay ||= { ownerText: "", ownerAt: null, keeperText: "", keeperAt: null, ownerUnread: false, keeperUnread: false };
  db.relay.ownerText = text;
  db.relay.ownerAt = now();
  db.relay.ownerUnread = false;
  db.relay.keeperUnread = true;
  addTaskProgress("relay", 1);
  save();
  res.json({ ok: true, relay: db.relay });
});

app.post("/api/relay/keeper", auth, (req, res) => {
  if (req.role !== "keeper") return res.status(403).json({ error: "keeper only" });
  const text = String(req.body?.text || "").trim().slice(0, 200);
  db.relay ||= { ownerText: "", ownerAt: null, keeperText: "", keeperAt: null, ownerUnread: false, keeperUnread: false };
  db.relay.keeperText = text;
  db.relay.keeperAt = now();
  db.relay.keeperUnread = false;
  db.relay.ownerUnread = true;
  save();
  res.json({ ok: true, relay: db.relay });
});

app.post("/api/relay/read", auth, (req, res) => {
  const side = String(req.body?.side || "");
  db.relay ||= { ownerText: "", keeperText: "", ownerUnread: false, keeperUnread: false };
  if (side === "owner") db.relay.ownerUnread = false;
  if (side === "keeper") db.relay.keeperUnread = false;
  save();
  res.json({ ok: true, relay: db.relay });
});

app.get("/api/shelf", auth, (req, res) => {
  const gift = todayGift();
  res.json({
    gift,
    items: giftWallItems(),
    growth: growthOf().balance,
    unread: gift.unread,
  });
});

app.get("/api/giftwall", auth, (req, res) => {
  const owned = db.giftWall?.owned || {};
  const items = loadGiftCatalog().map((item) => ({
    ...item,
    count: owned[item.id] || 0,
    at: db.giftWall?.firstAt?.[item.id] || null,
  }));
  const standard = items.filter((item) => item.rarity !== "SP");
  res.json({
    items,
    ownedCount: standard.filter((item) => item.count > 0).length,
    total: standard.length,
    spTotal: items.filter((item) => item.rarity === "SP").length,
    spOwned: items.filter((item) => item.rarity === "SP" && item.count > 0).length,
    growth: growthOf().balance,
    pity: Number(db.gacha?.pity) || 0,
    pityLeft: Math.max(0, 100 - (Number(db.gacha?.pity) || 0)),
  });
});

app.post("/api/shelf/collect", auth, (req, res) => {
  const gift = todayGift();
  let reward = 0;
  let first = false;
  if (!gift.collected) {
    const owned = db.giftWall.owned || (db.giftWall.owned = {});
    first = !owned[gift.id];
    const rewardTable = GIFT_REWARD[gift.rarity] || GIFT_REWARD.N;
    reward = first ? rewardTable.first : rewardTable.duplicate;
    owned[gift.id] = (owned[gift.id] || 0) + 1;
    if (first) {
      db.giftWall.firstAt ||= {};
      db.giftWall.firstAt[gift.id] = now();
    }
    grantGrowth(reward);
    logGrowth(reward, first ? "第一次遇见" : "又遇见一次", gift.title);
    db.dailyGift.collected = true;
    db.dailyGift.unread = false;
    addTaskProgress("gift", 1);
    save();
  }
  res.json({
    gift: todayGift(),
    items: giftWallItems(),
    growth: growthOf().balance,
    reward,
    first,
    unread: false,
  });
});

app.post("/api/shelf/read", auth, (req, res) => {
  db.dailyGift.unread = false;
  save();
  res.json({ ok: true });
});

const GACHA_RATES = [
  ["N", 55],
  ["R", 27],
  ["SR", 12],
  ["SSR", 5],
  ["UR", 1],
];

function rollRarity() {
  let value = Math.random() * 100;
  for (const [rarity, weight] of GACHA_RATES) {
    value -= weight;
    if (value < 0) return rarity;
  }
  return "N";
}

function rollRarityMinSR() {
  const value = Math.random() * 100;
  if (value < 5) return "UR";
  if (value < 28) return "SSR";
  return "SR";
}

function pickGachaItem(rarity) {
  const items = loadGiftCatalog().filter((item) => item.rarity === rarity);
  if (!items.length) return loadGiftCatalog()[0];
  const owned = db.giftWall?.owned || {};
  const fresh = items.filter((item) => !owned[item.id]);
  const pool = fresh.length ? fresh : items;
  return pool[Math.floor(Math.random() * pool.length)];
}

function drawOnce(forceMinSR = false) {
  const gacha = db.gacha;
  let rarity;
  if (gacha.pity >= 99) {
    rarity = "UR";
  } else {
    rarity = rollRarity();
    if (forceMinSR && !["SR", "SSR", "UR"].includes(rarity)) rarity = rollRarityMinSR();
  }
  const item = pickGachaItem(rarity);
  const owned = db.giftWall.owned || (db.giftWall.owned = {});
  const first = !owned[item.id];
  owned[item.id] = (owned[item.id] || 0) + 1;
  if (first) {
    db.giftWall.firstAt ||= {};
    db.giftWall.firstAt[item.id] = now();
  }
  let reward = 0;
  if (!first) {
    reward = (GIFT_REWARD[item.rarity] || GIFT_REWARD.N).duplicate;
    grantGrowth(reward);
  }
  if (rarity === "UR") gacha.pity = 0;
  else gacha.pity += 1;
  gacha.total += 1;
  return { item, first, reward, count: owned[item.id] };
}

app.post("/api/gacha/draw", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const count = Number(req.body?.count) === 10 ? 10 : 1;
  const cost = count === 10 ? 180 : 20;
  if (!spendGrowth(cost)) return res.status(400).json({ error: "not enough growth" });
  const results = [];
  for (let i = 0; i < count; i += 1) {
    results.push(drawOnce(count === 10 && i === count - 1 && !results.some((row) => ["SR", "SSR", "UR"].includes(row.item.rarity))));
  }
  const reward = results.reduce((sum, row) => sum + (row.reward || 0), 0);
  if (reward > 0) logGrowth(reward, "重复礼物", "抽到重复，化成成长度");
  save();
  res.json({
    ok: true,
    cost,
    results,
    growth: growthOf().balance,
    pity: db.gacha.pity,
    total: db.gacha.total,
  });
});

app.get("/api/tasks", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  res.json(taskSnapshot());
});

app.post("/api/tasks/visit", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  addTaskProgress("open", 1);
  res.json(taskSnapshot());
});

app.post("/api/tasks/claim", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const id = String(req.body?.id || "");
  const state = ensureGiftTasks();
  const config = taskConfig();
  const task = (config.tasks || []).find((item) => item.id === id);
  if (!task) return res.status(404).json({ error: "task not found" });
  const progress = Number(state.progress[id]) || 0;
  if (progress < (Number(task.target) || 1)) return res.status(400).json({ error: "not done" });
  if (state.claimed[id]) return res.json({ ok: true, task: taskSnapshot() });
  state.claimed[id] = true;
  const reward = Number(task.growth) || 0;
  grantGrowth(reward);
  logGrowth(reward, "任务完成", task.title);
  save();
  res.json({ ok: true, task: taskSnapshot() });
});

app.post("/api/tasks/claim-all", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const state = ensureGiftTasks();
  const config = taskConfig();
  let reward = 0;
  for (const task of config.tasks || []) {
    if (state.claimed[task.id]) continue;
    if ((Number(state.progress[task.id]) || 0) < (Number(task.target) || 1)) continue;
    state.claimed[task.id] = true;
    reward += Number(task.growth) || 0;
  }
  const allDone = (config.tasks || []).every((task) => state.claimed[task.id]);
  if (allDone && !state.claimed.__all) {
    state.claimed.__all = true;
    reward += Number(config.allDone) || 20;
  }
  if (reward > 0) {
    grantGrowth(reward);
    logGrowth(reward, "今日任务", "全部完成");
  }
  save();
  res.json({ ok: true, reward, task: taskSnapshot() });
});

app.get("/api/soul", auth, (req, res) => {
  res.json({ soul: db.soul || { facts: [] } });
});

app.put("/api/soul", auth, (req, res) => {
  if (req.role !== "keeper") return res.status(403).json({ error: "keeper only" });
  const facts = Array.isArray(req.body?.facts) ? req.body.facts : [];
  db.soul = {
    facts: facts.map((text) => String(text || "").trim()).filter(Boolean).slice(0, 120)
      .map((text) => ({ id: db.seq++, text: text.slice(0, 120), at: now() })),
    updatedAt: now(),
  };
  save();
  res.json({ ok: true, soul: db.soul });
});

app.get("/api/memories", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  res.json({ items: (db.memories || []).filter(memoryAfterStart).slice(-80) });
});

app.get("/api/admin/memories", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  res.json({ items: db.memories.slice(-100) });
});

app.get("/api/collections", auth, (req, res) => {
  const type = String(req.query.type || "");
  const allowed = ["wardrobe", "cosmetics", "camera"];
  let items = db.collections;
  if (allowed.includes(type)) {
    items = items.filter((item) => item.type === type);
  }
  if (req.role === "keeper") {
    items = items.filter((item) => item.private !== true);
  }
  res.json({ items, statuses: db.statuses });
});

app.post("/api/collections", auth, (req, res) => {
  const allowed = ["wardrobe", "cosmetics", "camera"];
  const type = String(req.body?.type || "");
  if (!allowed.includes(type)) {
    return res.status(400).json({ error: "bad type" });
  }

  const name = String(req.body?.name || "").trim();
  if (!name || name.length > 40) {
    return res.status(400).json({ error: "name required" });
  }

  const id = Number(req.body?.id || 0);
  const existing = id > 0
    ? db.collections.find((item) => item.id === id)
    : null;
  if (id > 0 && !existing) {
    return res.status(404).json({ error: "item not found" });
  }
  if (existing && req.role === "keeper" && existing.private === true) {
    return res.status(403).json({ error: "private item" });
  }

  const price = Number(req.body?.price || 0);
  const statusId = String(req.body?.statusId || "owned");
  const category = String(req.body?.category || "").slice(0, 20);
  const note = String(req.body?.note || "").slice(0, 200);
  const image = String(req.body?.image || "");
  const isPrivate = req.role === "keeper"
    ? false
    : Boolean(req.body?.private);

  const item = existing || {
    id: db.seq++,
    type,
    createdAt: now(),
    createdBy: req.role,
  };
  item.type = type;
  item.name = name;
  item.price = Number.isFinite(price) ? price : 0;
  item.statusId = statusId;
  item.category = category;
  item.note = note;
  item.image = image;
  item.private = isPrivate;
  item.updatedAt = now();

  if (!existing) db.collections.push(item);
  save();
  res.json({ ok: true, item });
});

app.post("/api/collections/delete", auth, (req, res) => {
  const id = Number(req.body?.id);
  const item = db.collections.find((entry) => entry.id === id);
  if (!item) return res.status(404).json({ error: "item not found" });
  if (req.role === "keeper" && item.private === true) {
    return res.status(403).json({ error: "private item" });
  }
  db.collections = db.collections.filter((entry) => entry.id !== id);
  save();
  res.json({ ok: true });
});

app.post("/api/collections/upload", auth, (req, res) => {
  const raw = String(req.body?.data || "");
  const base64 = raw.replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
  const buffer = Buffer.from(base64, "base64");
  if (buffer.length < 100 || buffer.length > 8 * 1024 * 1024) {
    return res.status(400).json({ error: "bad image size" });
  }
  const isPng = buffer[0] === 0x89 && buffer[1] === 0x50;
  const isJpeg = buffer[0] === 0xff && buffer[1] === 0xd8;
  if (!isPng && !isJpeg) {
    return res.status(400).json({ error: "not an image" });
  }
  const name = `collection-${Date.now()}-${Math.floor(Math.random() * 10000)}`
    + (isPng ? ".png" : ".jpg");
  fs.writeFileSync(path.join(UPLOAD_DIR, name), buffer);
  res.json({ ok: true, url: `/uploads/${name}` });
});

app.post("/api/dressup/material/card", auth, async (req, res) => {
  try {
    const raw = String(req.body?.data || "");
    const category = String(req.body?.category || "裙子").trim();
    const base64 = raw.replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
    const buffer = Buffer.from(base64, "base64");
    if (buffer.length < 100 || buffer.length > 9 * 1024 * 1024) {
      return res.status(400).json({ error: "bad image size" });
    }
    const isPng = buffer[0] === 0x89 && buffer[1] === 0x50;
    const isJpeg = buffer[0] === 0xff && buffer[1] === 0xd8;
    if (!isPng && !isJpeg) return res.status(400).json({ error: "not an image" });
    const apiKey = process.env.ARK_API_KEY || "";
    if (!apiKey) return res.status(500).json({ error: "ARK_API_KEY missing" });

    const stamp = Date.now() + "-" + Math.floor(Math.random() * 10000);
    const sourceName = `dressup-source-${stamp}` + (isPng ? ".png" : ".jpg");
    fs.writeFileSync(path.join(UPLOAD_DIR, sourceName), buffer);

    const categoryPrompt = {
      "头饰": "头饰（发夹/发饰/帽子/假发装饰）",
      "裙子": "连衣裙",
      "鞋子": "一双鞋子（左右成对）",
      "配饰": "配饰（包包/洋伞/耳坠/项链/手饰）",
    }[category] || "服装单品";
    const prompt = "真实服装商品卡。从参考图中只提取这件" + categoryPrompt +
      "，只保留" + categoryPrompt + "本体。"
      + "严禁保留参考图里的其他衣物、帽子、腿套、袜子、包包、配饰、人物、手、衣架。"
      + "去掉背景、文字、水印、拼贴。完整展示，保留原本颜色、花纹、材质、长度和细节。"
      + "纯黑背景。写实照片质感，边缘干净。"
      + "不要二次元、插画、草图、线稿、边框、文字、logo。1024×1024。";

    const apiResponse = await fetch("https://ark.cn-beijing.volces.com/api/v3/images/generations", {
      method: "POST",
      headers: { "Authorization": "Bearer " + apiKey, "Content-Type": "application/json" },
      body: JSON.stringify({
        model: "doubao-seedream-5-0-flash-260915",
        prompt,
        image: "data:image/" + (isPng ? "png" : "jpeg") + ";base64," + base64,
        size: "1024x1024",
        response_format: "url",
        watermark: false,
        output_format: "png",
      }),
    });
    const apiData = await apiResponse.json();
    if (!apiResponse.ok || !apiData?.data?.[0]?.url) {
      return res.status(502).json({ error: "image generation failed", detail: apiData });
    }
    const imageResponse = await fetch(apiData.data[0].url);
    const cardBuffer = Buffer.from(await imageResponse.arrayBuffer());
    const cardName = `dressup-card-${stamp}.png`;
    fs.writeFileSync(path.join(UPLOAD_DIR, cardName), cardBuffer);

    res.json({
      ok: true,
      sourceUrl: `/uploads/${sourceName}`,
      cardUrl: `/uploads/${cardName}`,
      category,
    });
  } catch (error) {
    res.status(500).json({ error: "dressup card failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/tryon", auth, async (req, res) => {
  try {
    const baseRaw = String(req.body?.base || "");
    const boardRaw = String(req.body?.board || "");
    const items = Array.isArray(req.body?.items) ? req.body.items : [];
    const base64 = (raw) => raw.replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
    const baseBuffer = Buffer.from(base64(baseRaw), "base64");
    const boardBuffer = Buffer.from(base64(boardRaw), "base64");
    if (baseBuffer.length < 200 || boardBuffer.length < 200) {
      return res.status(400).json({ error: "bad images" });
    }
    if (baseBuffer.length > 9 * 1024 * 1024 || boardBuffer.length > 9 * 1024 * 1024) {
      return res.status(400).json({ error: "images too large" });
    }
    const apiKey = process.env.ARK_API_KEY || "";
    if (!apiKey) return res.status(500).json({ error: "ARK_API_KEY missing" });

    const stamp = Date.now() + "-" + Math.floor(Math.random() * 10000);
    fs.writeFileSync(path.join(UPLOAD_DIR, `tryon-base-${stamp}.jpg`), baseBuffer);
    fs.writeFileSync(path.join(UPLOAD_DIR, `tryon-board-${stamp}.jpg`), boardBuffer);

    const desc = items
      .map((item, index) => `${index + 1}. ${String(item.category || "单品")}：${String(item.name || "参考图2中的单品")}`)
      .join("\n");
    const prompt = [
      "【第一块·声明】仅换装，严禁修改面部。",
      "【第二块·锁定】参考图1中的模特：脸部五官、脸型轮廓、发型与刘海、表情、肤色、头部大小与位置、身材比例、站姿、手部位置、纯白背景——全部原样保留，禁止重绘、禁止美化、禁止微调。",
      "【第三块·改动】参考图2是本次要穿的单品板。只把以下单品穿在模特身上：",
      desc || "参考图2中的单品",
      "【强制】列表里每一件都必须出现并穿戴；选了几件就穿几件，不能只穿裙子漏掉鞋子。",
      "鞋子必须穿在脚上，不能拿在手里、放在旁边或省略；头饰必须戴在头上；配饰必须拿在手里或佩戴。",
      "未列出的部位保持参考图1原样，不要添加任何未列出的衣服、鞋子、头饰或配饰。",
      "衣服的配色、花纹、款式严格参考图2；不要改脸、改发型、改身材、改背景。",
      "真实照片质感，全身正面站立，纯白背景。1024×1536。",
    ].join("\n");

    const apiResponse = await fetch("https://ark.cn-beijing.volces.com/api/v3/images/generations", {
      method: "POST",
      headers: { "Authorization": `Bearer ${apiKey}`, "Content-Type": "application/json" },
      body: JSON.stringify({
        model: "doubao-seedream-5-0-flash-260915",
        prompt,
        image: [
          "data:image/jpeg;base64," + baseBuffer.toString("base64"),
          "data:image/jpeg;base64," + boardBuffer.toString("base64"),
        ],
        size: "1024x1536",
        response_format: "url",
        watermark: false,
        output_format: "png",
        input_fidelity: "high",
        revise: false,
      }),
    });
    const apiData = await apiResponse.json();
    if (!apiResponse.ok || !apiData?.data?.[0]?.url) {
      return res.status(502).json({ error: "tryon failed", detail: apiData });
    }
    const imageResponse = await fetch(apiData.data[0].url);
    const resultBuffer = Buffer.from(await imageResponse.arrayBuffer());
    const resultName = `tryon-result-${stamp}.png`;
    fs.writeFileSync(path.join(UPLOAD_DIR, resultName), resultBuffer);
    res.json({ ok: true, resultUrl: `/uploads/${resultName}` });
  } catch (error) {
    res.status(500).json({ error: "tryon failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/game", auth, async (req, res) => {
  try {
    const baseRaw = String(req.body?.base || "");
    const boardRaw = String(req.body?.board || "");
    const theme = String(req.body?.theme || "奶油软萌");
    const items = Array.isArray(req.body?.items)
      ? req.body.items.map((item) => String(item || "").trim()).filter(Boolean).slice(0, 4)
      : [];
    const base64 = (raw) => raw.replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
    const baseBuffer = Buffer.from(base64(baseRaw), "base64");
    const boardBuffer = Buffer.from(base64(boardRaw), "base64");
    if (baseBuffer.length < 200 || boardBuffer.length < 200) {
      return res.status(400).json({ error: "bad images" });
    }
    const apiKey = process.env.ARK_API_KEY || "";
    if (!apiKey) return res.status(500).json({ error: "ARK_API_KEY missing" });
    const stamp = Date.now() + "-" + Math.floor(Math.random() * 10000);
    const prompt = [
      "二次元纸偶换装。参考图1是底模，参考图2是本次要穿的四件部件。",
      "严格保留参考图1的脸型、五官、发型、发色、肤色、身体比例、站姿和画面风格；",
      "禁止重绘脸、禁止换人、禁止改头型。",
      "只把参考图2中的四件完整穿在底模身上：头饰戴在头上，裙子穿在身上，鞋子穿在脚上，配饰拿在手里或佩戴。",
      items.length
        ? "本局只穿参考图2里的这四件：" + items.join("、") + "。不要添加任何未出现在参考图2里的头饰、帽子、发夹、裙子、鞋、包、武器、蝴蝶结、配饰。"
        : "只穿参考图2里出现的四件，不要添加任何未出现的头饰、帽子、发夹、裙子、鞋、包、武器、蝴蝶结、配饰。",
      "如果参考图2某一类缺失，就让该类保持空白，不要用主题默认件补齐。",
      "主题名只作为背景与光影参考：" + theme + "；服装和配饰必须严格来自参考图2，不能因为主题额外添加皇冠、鲸鱼帽、三叉戟、法杖、蝴蝶结、包等元素。",
      "允许四件来自不同主题的混搭，但整体要协调。",
      "保留每件的颜色、花纹、蕾丝、蝴蝶结和长度。",
      "全身正面站立，浅色干净背景。",
      "不要文字、水印、拼贴、多个人物、多余衣服。1024×1536。",
    ].join("\n");
    const apiResponse = await fetch("https://ark.cn-beijing.volces.com/api/v3/images/generations", {
      method: "POST",
      headers: { "Authorization": "Bearer " + apiKey, "Content-Type": "application/json" },
      body: JSON.stringify({
        model: "doubao-seedream-5-0-flash-260915",
        prompt,
        image: [
          "data:image/png;base64," + baseBuffer.toString("base64"),
          "data:image/jpeg;base64," + boardBuffer.toString("base64"),
        ],
        size: "1024x1536",
        response_format: "url",
        watermark: false,
        output_format: "png",
        input_fidelity: "high",
        revise: false,
      }),
    });
    const apiData = await apiResponse.json();
    if (!apiResponse.ok || !apiData?.data?.[0]?.url) {
      return res.status(502).json({ error: "game generation failed", detail: apiData });
    }
    const resultResponse = await fetch(apiData.data[0].url);
    const resultBuffer = Buffer.from(await resultResponse.arrayBuffer());
    const resultName = `game-result-${stamp}.png`;
    fs.writeFileSync(path.join(UPLOAD_DIR, resultName), resultBuffer);
    res.json({ ok: true, resultUrl: `/uploads/${resultName}` });
  } catch (error) {
    res.status(500).json({ error: "game generation failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/judge", auth, async (req, res) => {
  try {
    const player = String(req.body?.player || "");
    const tuanzi = String(req.body?.tuanzi || "");
    const theme = String(req.body?.theme || "未指定");
    if (!player || !tuanzi) return res.status(400).json({ error: "two images required" });
    const key = process.env.ARK_API_KEY;
    if (!key) return res.status(500).json({ error: "ARK_API_KEY missing" });
    const themeGuides = {
      "奶油软萌": "奶油白、浅粉、蕾丝、蝴蝶结、蓬松短裙、甜美软萌",
      "复古浪漫": "棕、酒红、米白、古典蕾丝、洋伞、复古层叠裙",
      "清冷月白": "白、银、浅蓝、轻盈薄纱、冷感、月光氛围",
      "城堡风": "紫、幻彩、皇冠、鲸鱼/独角兽、童话城堡氛围",
    };
    const swap = Math.random() < 0.5;
    const imageA = swap ? tuanzi : player;
    const imageB = swap ? player : tuanzi;
    const prompt = [
      "你是「团子」的搭配评审。图A和图B是两位角色的完整穿搭，顺序随机，不代表身份。",
      "本局随机主题：" + theme + "。主题参考方向：" + (themeGuides[theme] || theme) + "。",
      "只评价穿搭本身，不评价长相、身材、身份、年龄；不要因为人物造型相似就偏袒。",
      "两项都必须是完整四类：头饰、裙子、鞋子、配饰。若任一方缺件，该方 theme 和 detail 最高 0.7。",
      "特殊位置检查：奶油白蝴蝶结发夹、星轨侧夹应在侧边头发；鲸鱼帽应戴在头上微偏侧；细长手杖、可爱三叉戟应单手握持、竖直或斜握；怀表书袋应手提或侧肩；月光玻璃玛丽珍、鲸尾短靴应双脚成对穿在脚上。明显错误只轻微扣 detail，不要一刀切低分。",
      "四项定义：",
      "theme 主题契合：服装和配饰是否明确属于本局主题，颜色、轮廓、气质是否一致；允许跨主题混搭，但整体要协调。",
      "color 配色协调：主色、辅色、点缀色是否统一，是否刺眼或脏。",
      "detail 细节巧思：蕾丝、蝴蝶结、印花、层次、配饰呼应是否完整且有心思。",
      "story story感：整套是否像一个完整角色/场景，而不是单件堆叠。",
      "每项先独立打 0-1，再保留两位小数。锚点：1.0 无明显问题；0.9 只有很轻微瑕疵；0.8 有一处明显问题；0.7 普通或两处问题；0.6 主题弱/缺件；0.4 明显不搭；0.2 基本不符。",
      "不要给安全分：没有突出巧思时 detail 不得高于 0.85；有一处明显问题，该项不得高于 0.8；缺件时 theme/detail 不得高于 0.7。",
      "不要所有项都落在 0.85-0.95；必须按实际拉开差距。",
      "不要为了平局而压分；A/B 按同一标准独立评分。",
      "每方写一句短评 comment，8-24 字，格式只能是「一个颜色 + 一个具体单品 + 具体效果」，例如：粉色蕾丝裙摆层次清楚，白鞋珍珠呼应。",
      "comment 禁止出现：整体、氛围、感觉、精致、甜美、高级、少女感、公主感、拉满、十足、满满、在线、绝了、完美、好看、不错、细节丰富、很贴主题、恰到好处。",
      "comment 不要用感叹号，不要写“这套/这一身”开头，不要空泛夸奖；必须让读者看出具体是哪件。",
      "平均分 = 四项平均；分差小于 0.02 判平局。",
      "不要因为像某个知名角色、品牌或 logo 就加分或扣分。",
      "只返回 JSON，不要 markdown，不要解释。格式：",
      '{"A":{"theme":0.0,"color":0.0,"detail":0.0,"story":0.0,"comment":""},"B":{"theme":0.0,"color":0.0,"detail":0.0,"story":0.0,"comment":""},"winner":"A|B|tie"}',
    ].join("\n");
    const response = await fetch("https://ark.cn-beijing.volces.com/api/v3/chat/completions", {
      method: "POST",
      headers: { "Content-Type": "application/json", "Authorization": "Bearer " + key },
      body: JSON.stringify({
        model: process.env.ARK_VISION_MODEL || "doubao-seed-2-1-lite-260915",
        messages: [
          { role: "system", content: "你是公正的搭配评审，只返回 JSON。" },
          { role: "user", content: [
            { type: "text", text: prompt },
            { type: "image_url", image_url: { url: imageA } },
            { type: "image_url", image_url: { url: imageB } },
          ] },
        ],
        max_tokens: 500,
        temperature: 0,
        thinking: { type: "disabled" },
      }),
      signal: AbortSignal.timeout(90000),
    });
    const data = await response.json();
    if (!response.ok) return res.status(502).json({ error: "judge failed", detail: data });
    let text = String(data.choices?.[0]?.message?.content || "").trim();
    text = text.replace(/^```(?:json)?\s*/i, "").replace(/\s*```$/, "").trim();
    const first = text.indexOf("{");
    const last = text.lastIndexOf("}");
    if (first >= 0 && last > first) text = text.slice(first, last + 1);
    const parsed = JSON.parse(text);
    const clamp = (value) => Math.max(0, Math.min(1, Number(value) || 0));
    for (const side of ["A", "B"]) {
      if (!parsed[side] || typeof parsed[side] !== "object") throw new Error("missing side " + side);
      for (const key of ["theme", "color", "detail", "story"]) {
        parsed[side][key] = clamp(parsed[side][key]);
      }
      parsed[side].average = Number(((parsed[side].theme + parsed[side].color + parsed[side].detail + parsed[side].story) / 4).toFixed(2));
      parsed[side].comment = String(parsed[side].comment || "").slice(0, 80);
    }
    const playerResult = swap ? parsed.B : parsed.A;
    const tuanziResult = swap ? parsed.A : parsed.B;
    const winner = Math.abs(playerResult.average - tuanziResult.average) < 0.02
      ? "tie" : (playerResult.average > tuanziResult.average ? "player" : "tuanzi");
    res.json({ ok: true, player: playerResult, tuanzi: tuanziResult, winner, swapped: swap });
  } catch (error) {
    res.status(500).json({ error: "judge failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/reward", auth, (req, res) => {
  try {
    const matchId = String(req.body?.matchId || "");
    const winner = String(req.body?.winner || "");
    if (!matchId) return res.status(400).json({ error: "matchId required" });
    if (winner !== "player") return res.json({ ok: true, reward: 0, reason: "not_player_win" });
    const today = new Date().toISOString().slice(0, 10);
    db.dressupRewards ||= { day: "", total: 0, matches: {} };
    if (db.dressupRewards.day !== today) {
      db.dressupRewards = { day: today, total: 0, matches: {} };
    }
    if (db.dressupRewards.matches[matchId]) {
      return res.json({ ok: true, reward: 0, reason: "claimed", total: db.dressupRewards.total });
    }
    const remain = Math.max(0, 50 - (Number(db.dressupRewards.total) || 0));
    const reward = Math.min(30, remain);
    if (reward <= 0) return res.json({ ok: true, reward: 0, reason: "daily_cap", total: db.dressupRewards.total });
    grantGrowth(reward);
    logGrowth(reward, "搭配获胜", "搭配 PK 赢了团子");
    db.dressupRewards.total = (Number(db.dressupRewards.total) || 0) + reward;
    db.dressupRewards.matches[matchId] = true;
    save();
    res.json({ ok: true, reward, total: db.dressupRewards.total, balance: growthOf().balance });
  } catch (error) {
    res.status(500).json({ error: "reward failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/tuanzi-line", auth, async (req, res) => {
  try {
    const theme = String(req.body?.theme || "搭配");
    const winner = String(req.body?.winner || "tie");
    const playerComment = String(req.body?.playerComment || "");
    const tuanziComment = String(req.body?.tuanziComment || "");
    const tuanziDetails = String(req.body?.tuanziDetails || "").slice(0, 180);
    const resultText = winner === "tuanzi" ? "团子赢了" : (winner === "player" ? "玩家赢了" : "平局");
    const extraSystem = "\n你现在在玩搭配 PK。只写团子赛后对这套搭配说的一句话。"
      + "第一人称，中文，10-50字，软、短、具体，必须提到一个颜色/单品/细节。"
      + "赢了不炫耀，输了不卑微，平局要亲近。不评价玩家长相身材，不提评分，不写解释。";
    const user = `本局主题：${theme}。结果：${resultText}。`
      + `你这套的细节：${tuanziDetails || "按图片里的搭配"}。`
      + `评审给你的话：${tuanziComment || "无"}。`
      + `评审给玩家的话：${playerComment || "无"}。`;
    let line = "";
    try {
      line = await askAI(user, extraSystem, user);
    } catch (error) {
      line = winner === "tuanzi"
        ? "这套我很喜欢，像把今天的心情穿在身上。"
        : (winner === "player" ? "你那套更好看，我输得心服口服。" : "我们像从同一个童话里走出来。");
    }
    line = String(line || "").replace(/^["“”]+|["“”]+$/g, "").replace(/\s+/g, " ").trim();
    if (line.length > 50) line = line.slice(0, 50);
    if (line.length < 10) {
      line = winner === "tuanzi" ? "这套我很喜欢，细节都很合我心意。" : "这次你搭得更好，我认输。";
    }
    res.json({ ok: true, line });
  } catch (error) {
    res.status(500).json({ error: "tuanzi line failed", detail: String(error?.message || error) });
  }
});

app.post("/api/dressup/share", auth, async (req, res) => {
  try {
    if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
    const player = String(req.body?.player || "");
    const tuanzi = String(req.body?.tuanzi || "");
    const data = req.body?.data || {};
    if (!player || !tuanzi) return res.status(400).json({ error: "two images required" });
    const decode = (raw) => Buffer.from(String(raw).replace(/^data:image\/(png|jpeg|jpg);base64,/, ""), "base64");
    const stamp = Date.now() + "-" + Math.floor(Math.random() * 10000);
    const playerBuffer = decode(player);
    const tuanziBuffer = decode(tuanzi);
    if (playerBuffer.length > 9 * 1024 * 1024 || tuanziBuffer.length > 9 * 1024 * 1024) {
      return res.status(400).json({ error: "images too large" });
    }
    const playerName = `share-player-${stamp}.jpg`;
    const tuanziName = `share-tuanzi-${stamp}.jpg`;
    fs.writeFileSync(path.join(UPLOAD_DIR, playerName), playerBuffer);
    fs.writeFileSync(path.join(UPLOAD_DIR, tuanziName), tuanziBuffer);
    db.dressupShare = {
      updatedAt: now(),
      playerUrl: `/uploads/${playerName}`,
      tuanziUrl: `/uploads/${tuanziName}`,
      theme: String(data.theme || ""),
      winner: String(data.winner || "tie"),
      playerAverage: Number(data.playerAverage) || 0,
      tuanziAverage: Number(data.tuanziAverage) || 0,
      playerComment: String(data.playerComment || ""),
      tuanziComment: String(data.tuanziComment || ""),
      tuanziLine: String(data.tuanziLine || ""),
      playerDims: Array.isArray(data.playerDims) ? data.playerDims.slice(0, 4) : [],
      tuanziDims: Array.isArray(data.tuanziDims) ? data.tuanziDims.slice(0, 4) : [],
    };
    save();
    res.json({ ok: true, updatedAt: db.dressupShare.updatedAt });
  } catch (error) {
    res.status(500).json({ error: "share failed", detail: String(error?.message || error) });
  }
});

app.get("/api/dressup/share", auth, (req, res) => {
  res.json({ ok: true, share: db.dressupShare || null });
});

app.post("/api/dressup/materials", auth, (req, res) => {
  try {
    if (req.role !== "keeper" && req.role !== "owner") {
      return res.status(403).json({ error: "not allowed" });
    }
    const raw = String(req.body?.data || "");
    const category = String(req.body?.category || "裙子").trim();
    if (!["头饰", "裙子", "鞋子", "配饰"].includes(category)) {
      return res.status(400).json({ error: "bad category" });
    }
    const base64 = raw.replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
    const buffer = Buffer.from(base64, "base64");
    if (buffer.length < 100 || buffer.length > 9 * 1024 * 1024) {
      return res.status(400).json({ error: "bad image size" });
    }
    const isPng = buffer[0] === 0x89 && buffer[1] === 0x50;
    const isJpeg = buffer[0] === 0xff && buffer[1] === 0xd8;
    if (!isPng && !isJpeg) return res.status(400).json({ error: "not an image" });
    const id = "km_" + Date.now() + "_" + Math.floor(Math.random() * 10000);
    const fileName = id + (isPng ? ".png" : ".jpg");
    fs.writeFileSync(path.join(UPLOAD_DIR, fileName), buffer);
    db.dressupMaterials ||= [];
db.dressupDeletedMaterials ||= [];
    const item = {
      id,
      category,
      name: String(req.body?.name || ("他送的衣服 " + category)).slice(0, 40),
      url: `/uploads/${fileName}`,
      addedBy: req.role,
      createdAt: now(),
    };
    db.dressupMaterials.push(item);
    if (db.dressupMaterials.length > 100) db.dressupMaterials = db.dressupMaterials.slice(-100);
    save();
    res.json({ ok: true, item });
  } catch (error) {
    res.status(500).json({ error: "material upload failed", detail: String(error?.message || error) });
  }
});

app.get("/api/dressup/assets/manifest", auth, (req, res) => {
  res.json({ ok: true, version: db.dressupAssetVersion || 0, items: db.dressupAssetManifest || [] });
});

app.post("/api/dressup/assets/manifest", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const items = Array.isArray(req.body?.items) ? req.body.items : [];
  db.dressupAssetManifest = items.slice(0, 100);
  db.dressupAssetVersion = Number(req.body?.version || Date.now());
  save();
  res.json({ ok: true, version: db.dressupAssetVersion, count: db.dressupAssetManifest.length });
});

app.get("/api/dressup/materials", auth, (req, res) => {
  res.json({ ok: true, items: db.dressupMaterials || [], deleted: db.dressupDeletedMaterials || [] });
});

app.post("/api/dressup/sync", auth, async (req, res) => {
  try {
    if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
    const snapshot = req.body?.snapshot;
    if (!snapshot || typeof snapshot !== "object") return res.status(400).json({ error: "snapshot required" });
    const saveImage = (raw, prefix) => {
      if (!raw) return "";
      const base64 = String(raw).replace(/^data:image\/(png|jpeg|jpg);base64,/, "");
      const buffer = Buffer.from(base64, "base64");
      if (buffer.length < 100 || buffer.length > 9 * 1024 * 1024) return "";
      const isPng = buffer[0] === 0x89 && buffer[1] === 0x50;
      const name = `${prefix}-${Date.now()}-${Math.floor(Math.random() * 10000)}` + (isPng ? ".png" : ".jpg");
      fs.writeFileSync(path.join(UPLOAD_DIR, name), buffer);
      return `/uploads/${name}`;
    };
    const cleanList = (list, imageField, extraFields = []) => {
      if (!Array.isArray(list)) return [];
      return list.slice(0, 80).map((item) => {
        const out = { ...item };
        out[imageField] = saveImage(item?.[imageField], "snap");
        return out;
      });
    };
    const game = cleanList(snapshot.gameWardrobe, "image");
    const fitting = cleanList(snapshot.fittingWardrobe, "image");
    const deletedMaterials = db.dressupDeletedMaterials || [];
    const materials = cleanList(snapshot.materials, "image")
      .filter((item) => !item.remoteId || !deletedMaterials.includes(item.remoteId));
    const diary = cleanList(snapshot.diary, "player");
    if (Array.isArray(diary) && Array.isArray(snapshot.diary)) {
      diary.forEach((item, index) => {
        item.tuanzi = saveImage(snapshot.diary[index]?.tuanzi, "snap-t");
      });
    }
    db.dressupSnapshot = {
      updatedAt: now(),
      gameWardrobe: game,
      fittingWardrobe: fitting,
      materials,
      diary,
    };
    save();
    res.json({ ok: true, updatedAt: db.dressupSnapshot.updatedAt });
  } catch (error) {
    res.status(500).json({ error: "snapshot failed", detail: String(error?.message || error) });
  }
});

app.get("/api/dressup/sync", auth, (req, res) => {
  res.json({ ok: true, snapshot: db.dressupSnapshot || null });
});

app.post("/api/dressup/materials/:id/rename", auth, (req, res) => {
  if (req.role !== "keeper" && req.role !== "owner") return res.status(403).json({ error: "not allowed" });
  const id = String(req.params.id || "");
  const name = String(req.body?.name || "").trim().slice(0, 40);
  if (!name) return res.status(400).json({ error: "name required" });
  const item = (db.dressupMaterials || []).find((entry) => entry.id === id);
  if (!item) return res.status(404).json({ error: "material not found" });
  item.name = name;
  save();
  res.json({ ok: true, item });
});

app.delete("/api/dressup/materials/:id", auth, (req, res) => {
  if (req.role !== "keeper" && req.role !== "owner") return res.status(403).json({ error: "not allowed" });
  const id = String(req.params.id || "");
  db.dressupMaterials = (db.dressupMaterials || []).filter((item) => item.id !== id);
  db.dressupDeletedMaterials ||= [];
  if (!db.dressupDeletedMaterials.includes(id)) db.dressupDeletedMaterials.push(id);
  save();
  res.json({ ok: true });
});

app.post("/api/statuses", auth, (req, res) => {
  const name = String(req.body?.name || "").trim();
  const color = String(req.body?.color || "").trim();
  const id = String(req.body?.id || "").trim();

  if (!name || name.length > 6) {
    return res.status(400).json({ error: "name required" });
  }
  if (!/^#[0-9A-Fa-f]{6}$/.test(color)) {
    return res.status(400).json({ error: "bad color" });
  }

  if (id) {
    const status = db.statuses.find((item) => item.id === id);
    if (!status) return res.status(404).json({ error: "status not found" });
    status.name = name;
    status.color = color;
    save();
    return res.json({ ok: true, status });
  }

  const status = {
    id: `s_${Date.now()}`,
    name,
    color,
    createdAt: now(),
  };
  db.statuses.push(status);
  save();
  res.json({ ok: true, status });
});

app.post("/api/statuses/delete", auth, (req, res) => {
  const id = String(req.body?.id || "");
  if (db.collections.some((item) => item.statusId === id)) {
    return res.status(400).json({ error: "status in use" });
  }
  db.statuses = db.statuses.filter((item) => item.id !== id);
  save();
  res.json({ ok: true });
});

app.get("/api/dates", auth, (req, res) => {
  const items = [...db.dates].sort((a, b) => a.date.localeCompare(b.date));
  res.json({ items });
});

app.post("/api/dates", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const title = String(req.body?.title || "").trim();
  const date = String(req.body?.date || "").trim();
  const type = String(req.body?.type || "custom");
  const id = Number(req.body?.id || 0);

  if (!title || title.length > 20) {
    return res.status(400).json({ error: "title required (<=20)" });
  }
  if (!/^\d{4}-\d{2}-\d{2}$/.test(date)) {
    return res.status(400).json({ error: "date must be YYYY-MM-DD" });
  }

  if (id > 0) {
    const item = db.dates.find((entry) => entry.id === id);
    if (!item) return res.status(404).json({ error: "date not found" });
    item.title = title;
    item.date = date;
    item.type = type;
    save();
    return res.json({ ok: true, item });
  }

  const item = { id: db.seq++, title, date, type, createdAt: now() };
  db.dates.push(item);
  save();
  res.json({ ok: true, item });
});

app.post("/api/dates/delete", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  const id = Number(req.body?.id);
  db.dates = db.dates.filter((item) => item.id !== id);
  save();
  res.json({ ok: true });
});

app.post("/api/admin/memory", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 100) {
    return res.status(400).json({ error: "text too long" });
  }

  const type = String(req.body?.type || "manual");
  const id = Number(req.body?.id || 0);

  if (id > 0) {
    const memory = db.memories.find((item) => item.id === id);
    if (!memory) return res.status(404).json({ error: "memory not found" });
    memory.text = text;
    if (type === "core" || type === "manual") {
      memory.type = type;
    }
    save();
    return res.json({ ok: true, memory });
  }

  const memory = addMemory(type === "core" ? "core" : "manual", text);
  save();
  res.json({ ok: true, memory });
});

app.post("/api/admin/memory/delete", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const id = Number(req.body?.id);
  db.memories = db.memories.filter((item) => item.id !== id);
  save();
  res.json({ ok: true });
});

app.post("/api/admin/message", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 200) {
    return res.status(400).json({ error: "text must be <= 200 chars" });
  }

  const message = {
    id: db.seq++,
    text,
    createdAt: now(),
    deliveredAt: null,
    seenAt: null,
    reply: null,
  };
  db.messages.push(message);
  if (db.messages.length > 200) {
    db.messages.splice(0, db.messages.length - 200);
  }
  addEvent("message_sent", { id: message.id });
  save();
  res.json({ ok: true, message });
});

app.get("/api/messages", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const since = Number(req.query.since || 0);
  const items = db.messages.filter((item) => item.id > since);
  let changed = false;
  for (const item of items) {
    if (!item.deliveredAt) {
      item.deliveredAt = now();
      changed = true;
    }
  }
  if (changed) save();
  const maxId = db.messages.length
    ? db.messages[db.messages.length - 1].id
    : 0;
  const unread = db.messages.filter((item) => !item.seenAt).length;
  res.json({ items, maxId, unread });
});

app.post("/api/messages/seen", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const id = Number(req.body?.id);
  const message = db.messages.find((item) => item.id === id);
  if (message && !message.seenAt) {
    message.seenAt = now();
    save();
  }
  res.json({ ok: true });
});

app.post("/api/messages/seen-all", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });
  const at = now();
  for (const message of db.messages) {
    if (!message.seenAt) message.seenAt = at;
  }
  save();
  res.json({ ok: true });
});

app.post("/api/messages/reply", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }

  const id = Number(req.body?.id);
  const text = String(req.body?.text || "").trim();
  if (!text) return res.status(400).json({ error: "text required" });
  if (text.length > 120) {
    return res.status(400).json({ error: "text must be <= 120 chars" });
  }

  const message = db.messages.find((item) => item.id === id);
  if (!message) return res.status(404).json({ error: "message not found" });

  message.reply = text;
  message.repliedAt = now();
  if (!message.seenAt) message.seenAt = message.repliedAt;
  save();
  res.json({ ok: true, message });
});

app.get("/api/admin/messages", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }

  res.json({ items: db.messages.slice(-50) });
});

app.get("/api/whoami", auth, (req, res) => {
  res.json({ role: req.role });
});

app.post("/api/points", auth, (req, res) => {
  if (req.role !== "keeper") return res.status(403).json({ error: "keeper only" });

  const amount = Number(req.body?.amount);
  const reason = String(req.body?.reason || "").trim();
  const message = String(req.body?.message || "").trim();
  if (!Number.isInteger(amount) || amount < 1 || amount > 1000) {
    return res.status(400).json({ error: "amount must be 1..1000" });
  }
  if (!reason) return res.status(400).json({ error: "reason required" });
  if (message.length > 120) {
    return res.status(400).json({ error: "message must be <= 120 chars" });
  }

  const state = db.state.owner;
  grantGrowth(amount);
  state.updatedAt = now();
  db.logs.push({
    id: db.seq++,
    amount,
    reason,
    message,
    createdAt: state.updatedAt,
  });
  addEvent("points_added", { amount, reason });
  addMemory(
    "praise",
    `他夸她：${reason}${message ? `；${message}` : ""}`
  );
  save();

  res.json({ ok: true, state: stateOf() });
});

app.post("/api/feed", auth, (req, res) => {
  if (req.role !== "owner") return res.status(403).json({ error: "owner only" });

  const amount = Number(req.body?.amount);
  if (!Number.isInteger(amount) || amount < 1) {
    return res.status(400).json({ error: "amount must be >= 1" });
  }
  const state = db.state.owner;
  if (!spendGrowth(amount)) {
    return res.status(400).json({ error: "not enough growth value" });
  }
  state.satiety = Math.min(100, (state.satiety ?? 80) + Math.round(amount * 0.7));
  state.mood = Math.min(100, (state.mood ?? 70) + 1);
  state.updatedAt = now();
  touchCare();
  addEvent("fed", { amount, direct: true });
  save();

  res.json({ ok: true, state: stateOf() });
});

app.get("/api/diary", auth, (req, res) => {
  const items = [...db.logs].reverse().slice(0, 100);
  res.json({ items });
});

app.get("/api/points", auth, (req, res) => {
  const since = Number(req.query.since || 0);
  const items = db.logs.filter((item) => item.id > since);
  const maxId = db.logs.length ? db.logs[db.logs.length - 1].id : 0;
  res.json({ items, maxId });
});

app.get("/api/shop", auth, (req, res) => {
  res.json(shopSnapshot());
});

app.post("/api/shop/buy", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = String(req.body?.itemId || "");
  const item = db.shop[id];
  if (!item) return res.status(404).json({ error: "item not found" });

  const requested = Number(req.body?.quantity) || 1;
  const quantity = item.type === "food"
    ? Math.max(1, Math.min(10, Math.floor(requested)))
    : 1;
  const cost = item.price * quantity;

  if (!spendGrowth(cost)) {
    return res.status(400).json({ error: "not enough growth value" });
  }
  if (item.type !== "food" && (db.owned[id] || 0) > 0) {
    return res.status(400).json({ error: "already owned" });
  }
  db.state.owner.updatedAt = now();
  db.owned[id] = (db.owned[id] || 0) + quantity;
  addEvent("bought", { id, quantity });
  save();
  res.json({ ok: true, shop: shopSnapshot() });
});

app.post("/api/shop/equip", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = String(req.body?.itemId || "");
  const item = db.shop[id];
  if (!item || item.type !== "skin") {
    return res.status(400).json({ error: "not a skin" });
  }
  if ((db.owned[id] || 0) <= 0) {
    return res.status(400).json({ error: "not owned" });
  }
  db.equippedSkin = db.equippedSkin === id ? "" : id;
  db.state.owner.updatedAt = now();
  save();
  res.json({ ok: true, equippedSkin: db.equippedSkin, shop: shopSnapshot() });
});

app.post("/api/use-food", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = String(req.body?.itemId || "");
  const item = db.shop[id];
  if (!item || item.type !== "food") {
    return res.status(400).json({ error: "not food" });
  }
  if ((db.owned[id] || 0) <= 0) {
    return res.status(400).json({ error: "none left" });
  }

  db.owned[id] -= 1;
  if (db.owned[id] <= 0) delete db.owned[id];
  db.state.owner.satiety = Math.min(100, (db.state.owner.satiety || 80) + Number(item.satiety || 10));
  db.state.owner.mood = Math.min(100, (db.state.owner.mood ?? 70) + Number(item.mood || 3));
  db.state.owner.updatedAt = now();
  touchCare();
  addEvent("ate", { id });
  save();
  res.json({ ok: true, shop: shopSnapshot(), state: stateOf() });
});

app.post("/api/place", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = String(req.body?.itemId || "");
  const item = db.shop[id];
  if (!item || item.type === "food") {
    return res.status(400).json({ error: "not a prop" });
  }
  if ((db.owned[id] || 0) <= 0) {
    return res.status(400).json({ error: "not owned" });
  }
  if (db.placed.includes(id)) {
    return res.status(400).json({ error: "already placed" });
  }

  db.placed.push(id);
  save();
  res.json({ ok: true, shop: shopSnapshot() });
});

app.post("/api/unplace", auth, (req, res) => {
  if (req.role !== "owner") {
    return res.status(403).json({ error: "owner only" });
  }
  const id = String(req.body?.itemId || "");
  db.placed = db.placed.filter((item) => item !== id);
  save();
  res.json({ ok: true, shop: shopSnapshot() });
});

app.post("/api/admin/price", auth, (req, res) => {
  if (req.role !== "keeper") {
    return res.status(403).json({ error: "keeper only" });
  }
  const id = String(req.body?.itemId || "");
  const price = Number(req.body?.price);
  if (!db.shop[id]) return res.status(404).json({ error: "item not found" });
  if (!Number.isInteger(price) || price < 1 || price > 10000) {
    return res.status(400).json({ error: "price must be 1..10000" });
  }
  db.shop[id].price = price;
  save();
  res.json({ ok: true, shop: shopSnapshot() });
});

app.post("/api/reset", auth, (req, res) => {
  if (req.role !== "keeper" || !ALLOW_RESET) {
    return res.status(403).json({ error: "reset disabled" });
  }
  db.logs = [];
  db.owned = {};
  db.placed = [];
  db.messages = [];
  db.chat = [];
  db.chatSinceSummary = 0;
  db.memories = [];
  db.lastInviteAt = null;
  db.eventDeliveries = {};
  db.aiUsage = { date: "", input: 0, output: 0 };
  db.petStatus = {
    lastSeen: null,
    visible: false,
    screenOn: false,
    battery: null,
    version: "",
  };
  db.state.owner = {
    growthValue: 0,
    growthProgress: 0,
    satiety: 80,
    mood: 70,
    updatedAt: now(),
  };
  db.profile = {
    name: "团子",
    bio: "从蛋里孵出来的小家伙",
    avatar: "bunny",
    personality: "warm",
    form: -1,
  };
  addEvent("reset", {});
  save();
  res.json({ ok: true, state: stateOf() });
});

app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ error: "internal error" });
});

setInterval(proactiveTick, 30000);
proactiveTick();

app.listen(PORT, "0.0.0.0", () => {
  console.log(`yunpet server listening on :${PORT}`);
  console.log(`data: ${DATA_PATH}`);
});
